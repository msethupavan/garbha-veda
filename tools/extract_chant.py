"""Turn a video or audio file you have permission to use into a chant MP3 for the app.

    python tools/extract_chant.py academy_video.mp4 gayatri.mp3 --start 0:12 --end 0:34

--start and --end keep only the chant and leave out any talking. Needs ffmpeg.
"""
import argparse
import pathlib
import subprocess
import sys


def seconds(text: str) -> float:
    total = 0.0
    for part in text.split(":"):
        total = total * 60 + float(part)
    return total


def main() -> None:
    parser = argparse.ArgumentParser(description="Extract a chant from a local video or audio file.")
    parser.add_argument("source", type=pathlib.Path)
    parser.add_argument("output", type=pathlib.Path)
    parser.add_argument("--start", type=seconds, default=0.0, help="for example 0:12")
    parser.add_argument("--end", type=seconds, help="for example 0:34")
    args = parser.parse_args()

    if not args.source.is_file():
        sys.exit(f"File not found: {args.source}")
    if args.output.exists():
        sys.exit(f"{args.output} already exists. Choose another name.")
    if args.end is not None and args.end <= args.start:
        sys.exit("--end must be later than --start.")

    command = ["ffmpeg", "-hide_banner", "-loglevel", "error", "-n", "-ss", str(args.start)]
    if args.end is not None:
        command += ["-t", str(args.end - args.start)]
    # -24 LUFS matches the level the app plays its other chants at
    command += ["-i", str(args.source), "-vn", "-af", "loudnorm=I=-24:TP=-2:LRA=11",
                "-ac", "1", "-ar", "44100", "-b:a", "128k", str(args.output)]
    try:
        result = subprocess.run(command)
    except FileNotFoundError:
        sys.exit("ffmpeg is not installed or not on PATH.")
    if result.returncode != 0:
        sys.exit("Could not extract the audio.")
    print(f"Saved {args.output}")


if __name__ == "__main__":
    main()
