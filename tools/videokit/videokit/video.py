"""Video steps: slide clips, joining, muxing, and an integrity check."""

import os
import shutil

from . import ffmpeg

# Slides are drawn and encoded at 3840x2160: YouTube gives 4K uploads its
# high-bitrate encodes, which keep slide text sharp even when watched at 1080p.
OUTPUT_SIZE = (3840, 2160)


def slide_clip(png, frames, fps, dst, crf=18):
    """A still slide held for exactly `frames` frames, video only.

    BT.709 is written into the file, so every player turns it back into the
    slide's exact colours instead of guessing.
    -bf 0: B-frames save nothing on a still image and push the first video
    timestamp past the audio's, which shows black at 0:00.
    """
    ffmpeg.run("-loop", 1, "-i", png, "-frames:v", frames,
               "-vf", "scale=%d:%d:flags=lanczos:out_color_matrix=bt709:out_range=tv" % OUTPUT_SIZE,
               "-colorspace", "bt709", "-color_primaries", "bt709", "-color_trc", "bt709",
               "-color_range", "tv", "-c:v", "libx264",
               "-x264-params", "colorprim=bt709:transfer=bt709:colormatrix=bt709",
               "-preset", "slow", "-crf", crf, "-tune", "stillimage", "-pix_fmt", "yuv420p", "-r", fps,
               "-bf", 0, "-an", dst)


GROUP = 240          # frames in one closed group of pictures: 8 seconds at 30 fps


def slide_clip_fast(png, frames, fps, dst, crf=18):
    """The same clip as slide_clip, but a long still is encoded once and repeated.

    Every group starts with a key frame and depends on nothing outside itself, so
    repeating it by stream copy gives the same picture for a fraction of the work.
    """
    whole, rest = divmod(frames, GROUP)
    if whole < 2:
        return slide_clip(png, frames, fps, dst, crf)
    one, tail = str(dst) + ".group.mp4", str(dst) + ".rest.mp4"
    slide_clip(png, GROUP, fps, one, crf)
    parts = [os.path.basename(one)] * whole
    if rest:
        slide_clip(png, rest, fps, tail, crf)
        parts.append(os.path.basename(tail))
    concat(parts, dst, str(dst) + ".txt")
    for f in (one, tail, str(dst) + ".txt"):
        if os.path.exists(f):
            os.remove(f)


def concat(paths, dst, list_file):
    """Join clips that share one encoding, without re-encoding."""
    with open(list_file, "w") as fh:
        fh.writelines("file '%s'\n" % p for p in paths)
    ffmpeg.run("-f", "concat", "-safe", "0", "-i", list_file, "-c", "copy", dst)


def mux(video, narration_wav, dst, audio_filter, bitrate="192k"):
    """Attach the narration, encoded to AAC exactly once, to the video.

    The result is written via an intermediate and finished with:
      -ignore_editlist  drops the AAC priming edit list, which otherwise
                        starts the video 21 ms late and shows black at 0:00;
      +faststart        puts the index first so players can start at once.
    """
    tmp = str(dst) + ".muxing.mp4"
    ffmpeg.run("-i", video, "-i", narration_wav, "-map", "0:v", "-map", "1:a",
               "-c:v", "copy", "-af", audio_filter, "-c:a", "aac", "-b:a", bitrate,
               "-ar", 48000, "-ac", 2, tmp)
    ffmpeg.run("-ignore_editlist", 1, "-i", tmp, "-c", "copy", "-movflags", "+faststart", dst)
    os.remove(tmp)


def extract_audio(mp4, dst):
    """The audio-only edition, copied out of the finished video."""
    ffmpeg.run("-i", mp4, "-vn", "-c:a", "copy", "-movflags", "+faststart", dst)


def audio_gaps(mp4, packet=1024 / 48000):
    """Any holes in the audio timeline, as (time, gap) pairs. Should be none."""
    pts = ffmpeg.packet_times(mp4, "a")
    return [(pts[i - 1], pts[i] - pts[i - 1]) for i in range(1, len(pts))
            if pts[i] - pts[i - 1] > packet * 1.5]


def copy_poster(first_slide, dst):
    """The poster image, kept at 1920x1080 (slides themselves are drawn at 4K)."""
    from PIL import Image
    with Image.open(first_slide) as img:
        img.resize((1920, 1080), Image.LANCZOS).save(dst)
