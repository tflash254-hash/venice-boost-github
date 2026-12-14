import asyncio
import subprocess
import uuid
from pathlib import Path
from playwright.async_api import async_playwright
import db


async def _post(session_file: str, video: str, caption: str) -> None:
    Path(session_file).parent.mkdir(parents=True, exist_ok=True)
    async with async_playwright() as p:
        b = await p.chromium.launch(
            args=["--disable-blink-features=AutomationControlled"]
        )
        ctx = await b.new_context(
            storage_state=session_file,
            viewport={"width": 412, "height": 915},
            user_agent=(
                "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 "
                "(KHTML, like Gecko) Chrome/120 Mobile Safari/537.36"
            ),
            is_mobile=True,
            has_touch=True,
        )
        pg = await ctx.new_page()
        await pg.goto("https://www.tiktok.com/tiktokstudio/upload", wait_until="networkidle")
        await pg.set_input_files("input[type=file]", video)
        await pg.wait_for_selector("div[contenteditable='true']", timeout=120_000)
        await pg.click("div[contenteditable='true']")
        await pg.type("div[contenteditable='true']", caption, delay=60)
        await pg.click("button:has-text('Post')")
        await pg.wait_for_timeout(15_000)
        await ctx.storage_state(path=session_file)
        await b.close()


def _requeue(url: str, hooks: list[str]) -> str:
    """New hash so TikTok doesn't dedupe the repost."""
    out = f"/tmp/{uuid.uuid4().hex}.mp4"
    subprocess.run(
        [
            "ffmpeg",
            "-y",
            "-v",
            "quiet",
            "-i",
            url,
            "-c:v",
            "libx264",
            "-crf",
            "20",
            "-pix_fmt",
            "yuv420p",
            "-metadata",
            f"comment={uuid.uuid4().hex}",
            out,
        ],
        check=True,
    )
    return out


async def enqueue_url(url: str, hooks: list[str], hour: int) -> None:
    c = db.conn()
    cur = c.execute(
        "INSERT INTO queue(target, hour, status) VALUES(?, ?, 'pending')",
        (url, hour),
    )
    row_id = cur.lastrowid
    c.commit()
    try:
        vid = _requeue(url, hooks)
        await _post("sessions/primary.json", vid, hooks[0])
        c.execute("UPDATE queue SET status='posted' WHERE id=?", (row_id,))
    except Exception:
        c.execute("UPDATE queue SET status='failed' WHERE id=?", (row_id,))
    c.commit()


async def enqueue_topic(topic: str, hooks: list[str], hour: int) -> None:
    c = db.conn()
    cur = c.execute(
        "INSERT INTO queue(target, hour, status) VALUES(?, ?, 'queued_topic')",
        (topic, hour),
    )
    c.commit()
    await asyncio.sleep(0)
