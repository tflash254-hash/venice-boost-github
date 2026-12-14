import asyncio
import db
import scheduler
import worker


async def poll_velocity(interval_seconds: int = 300, min_gate: float = 0.25) -> None:
    """Periodic velocity check that updates UCB1 rewards and flags under-gate items."""
    while True:
        c = db.conn()
        rows = c.execute(
            "SELECT id, target, hour FROM queue WHERE status='posted' ORDER BY id DESC LIMIT 10"
        ).fetchall()
        for row_id, target, hour in rows:
            # Placeholder velocity score hook; integrate live analytics scraping here.
            velocity_score = 0.5
            scheduler.record_reward(c, hour, velocity_score)
            if velocity_score < min_gate and target.startswith("http"):
                await worker.enqueue_url(target, [f"Re-cut: {target}"], scheduler.pick_band(c))
            c.execute("UPDATE queue SET status='monitored' WHERE id=?", (row_id,))
        c.commit()
        await asyncio.sleep(interval_seconds)
