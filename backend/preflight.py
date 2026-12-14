import json
import subprocess
from pathlib import Path


def check(path: str) -> dict:
    p = Path(path)
    if not p.exists():
        return {"ok": False, "error": "file_not_found"}

    cmd = [
        "ffprobe",
        "-v",
        "quiet",
        "-print_format",
        "json",
        "-show_format",
        "-show_streams",
        str(p),
    ]
    try:
        res = subprocess.run(cmd, capture_output=True, text=True, check=True)
        info = json.loads(res.stdout)
    except Exception as exc:
        return {"ok": False, "error": str(exc)}

    streams = info.get("streams", [])
    video = next((s for s in streams if s.get("codec_type") == "video"), None)
    audio = next((s for s in streams if s.get("codec_type") == "audio"), None)
    duration = float(info.get("format", {}).get("duration") or 0.0)

    issues = []
    if not video:
        issues.append("missing_video_stream")
    if not audio:
        issues.append("missing_audio_stream")
    if duration < 3.0:
        issues.append("duration_under_3s")
    if duration > 180.0:
        issues.append("duration_over_180s")

    return {
        "ok": len(issues) == 0,
        "issues": issues,
        "duration": round(duration, 2),
        "width": video.get("width") if video else None,
        "height": video.get("height") if video else None,
        "codec": video.get("codec_name") if video else None,
    }
