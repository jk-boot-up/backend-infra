"""Voice a story step by step, and write docs/animation.html.

Every sentence is voiced on its own, so the page knows the moment it begins and the picture
moves with the words. Clips go to docs/audio/; the page also works without them,
because the timing is stored in the page itself.
"""

import hashlib
import json
import re
import tempfile
from pathlib import Path

import numpy as np
import soundfile as sf

from videokit import audio, config, narrate, tts

from .story import StoryError, parse

REPO = Path(__file__).resolve().parents[3]
TEMPLATE = Path(__file__).with_name("template.html")
MOVE = 1.5            # seconds something needs to travel
LEAD, TAIL = 0.3, 0.9  # quiet before the first word and after the last
# How names are said. The page keeps the written form.
SAID = {"HAProxy": "H A Proxy", "Nginx": "Engine X", "Traefik": "Traffic", "Ehcache": "E H cache", "Memcached": "Mem cash D",
        "Valkey": "Val key", "etcd": "et C D", "ZooKeeper": "Zoo keeper", "ClickHouse": "Click house", "CockroachDB": "Cockroach D B",
        "DynamoDB": "Dynamo D B", "InfluxDB": "Influx D B", "MariaDB": "Maria D B", "MongoDB": "Mongo D B", "MySQL": "My S Q L",
        "PostgreSQL": "Postgres", "TimescaleDB": "Timescale D B", "Neo4j": "Neo four J", "SQL": "S Q L", "RabbitMQ": "Rabbit M Q",
        "SQS": "S Q S", "SNS": "S N S", "S3": "S three", "NATS": "Nats", "Jaeger": "Yayger", "Loki": "Lowkey", "Solr": "Solar",
        "Keycloak": "Key cloak", "MinIO": "Min I O", "Qdrant": "Quadrant", "pgvector": "P G vector", "OpenTelemetry": "Open Telemetry"}
SAID_RE = re.compile(r"\b(%s)\b" % "|".join(sorted(SAID, key=len, reverse=True)))
_engine = None


def said(text):
    return SAID_RE.sub(lambda m: SAID[m.group(1)], text)


def voice_step(step, settings, dst):
    """Write one clip; return the start of every chunk and the whole length, in seconds."""
    global _engine
    _engine = _engine or tts.from_settings(settings)
    sr = _engine.sample_rate
    quiet = lambda s: np.zeros(int(s * sr), dtype=np.float32)
    parts, starts, clock = [quiet(LEAD)], [], LEAD
    for c in step["chunks"]:
        samples, _ = narrate.speak(_engine, said(c["text"]), settings.sentence_gap, settings.pause_scale)
        starts.append(round(clock, 2))
        parts += [samples, quiet(settings.sentence_gap)]
        clock += len(samples) / sr + settings.sentence_gap
    parts.append(quiet(TAIL))
    with tempfile.TemporaryDirectory() as tmp:
        wav = Path(tmp) / "s.wav"
        sf.write(wav, np.concatenate(parts), sr)
        audio.encode(wav, dst, audio.loudnorm_filter(wav, settings.loudness, settings.true_peak), "64k")
    return starts, round(clock + TAIL, 2)


def schedule(step, starts, length):
    """Give every action its moment: it begins with its sentence, one after another."""
    actions, out_at = [], starts[-1]
    for i, c in enumerate(step["chunks"]):
        end = starts[i + 1] if i + 1 < len(starts) else length
        moves = sum(a["k"] in ">x" for a in c["do"])
        pace = max(0.7, min(MOVE, (end - starts[i]) / moves)) if moves else MOVE
        clock = before = starts[i]
        for a in c["do"]:
            if a["k"] == "$":
                out_at = clock
                continue
            if a["k"] in ">x":
                before, clock = clock, clock + pace
                at = before
            else:
                at = before if a["k"] == "+" else clock
            actions.append(dict(a, t=round(at, 2), d=round(pace, 2)))
    return actions, round(out_at, 2)


def run(target, voice=True):
    project = (REPO / target).resolve()
    docs = project / "docs"
    source = docs / "animation.story"
    if not source.exists():
        raise StoryError("no docs/animation.story")
    story = parse(source.read_text(), (docs / "expected-output.txt").read_text())
    words = sum(len(c["text"].split()) for s in story["steps"] for c in s["chunks"])
    if not voice:
        return "%d steps, %d words" % (len(story["steps"]), words)

    settings = config.load()
    clips = docs / "audio"
    clips.mkdir(exist_ok=True)
    index = clips / ".cache.json"
    cache = json.loads(index.read_text()) if index.exists() else {}
    steps, voiced = [], 0
    for n, s in enumerate(story["steps"], 1):
        name = "step-%d.m4a" % n
        texts = [c["text"] for c in s["chunks"]]
        key = hashlib.sha1(json.dumps([settings.voice_id(), LEAD, TAIL, [said(x) for x in texts]]).encode()).hexdigest()[:16]
        hit = cache.get(name)
        if not hit or hit["key"] != key or not (clips / name).exists():
            starts, length = voice_step(s, settings, clips / name)
            hit = cache[name] = {"key": key, "starts": starts, "length": length}
            voiced += 1
        actions, out_at = schedule(s, hit["starts"], hit["length"])
        steps.append({"title": s["title"], "say": texts, "at": hit["starts"], "len": hit["length"],
                      "do": actions, "out": s["out"], "outAt": out_at})
    for old in clips.glob("step-*.m4a"):
        if int(old.stem.split("-")[1]) > len(steps):
            old.unlink()
            cache.pop(old.name, None)
    index.write_text(json.dumps(cache, indent=1))

    data = json.dumps({"nodes": story["nodes"], "steps": steps}, ensure_ascii=False, separators=(",", ":"))
    html = TEMPLATE.read_text()
    for mark, value in (("__TITLE__", story["title"]), ("__SUB__", story["sub"]),
                        ("__STORY__", data.replace("</", "<\\/"))):
        html = html.replace(mark, value)
    (docs / "animation.html").write_text(html)
    seconds = sum(s["len"] for s in steps)
    return "%d steps, %d words, %d:%02d, %d voiced" % (len(steps), words, seconds // 60, seconds % 60, voiced)
