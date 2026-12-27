# Redis — Teaching Video

A narrated, slide-based video built by `./build_video.sh` with the shared videokit library.

| File | What it is |
| --- | --- |
| `redis-explained.mp4` | the video, 3840×2160 (4K) |
| `redis-explained.m4a` | audio only |
| `redis-explained.srt` | subtitles |
| `poster.png` | the opening frame |

**Narration:** Piper `en_US-amy-medium`, speed 0.8, longer pauses (the amy-slow voice). Scenes are generated from `../concept.toml` into `scenes.py`.

Suggested description:

> Redis explained from zero, through one real-world story: a busy sale day at a small online shop. No experience needed. We start with a slow product page and a notepad by the till, and follow the day as each fix leads to the next problem: prices that go out of date, baskets and best sellers, the last lamp sold twice, a flash sale with a hundred shoppers, orders for the packing room, a rush on the database, full memory, a power cut, a dead server, and a shop that outgrows one machine. Along the way you meet caching, expiry, hashes, lists, sets, sorted sets, atomic counters, Lua scripts, pipelines, publish and subscribe, streams, locks, eviction, persistence, replication, Sentinel and sharding with Redis Cluster. Every number shown was printed by a real program talking to real Redis servers.
