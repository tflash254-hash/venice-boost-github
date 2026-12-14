from fastapi import FastAPI, UploadFile, BackgroundTasks
from pydantic import BaseModel
import hooks, preflight, scheduler, worker, db

app = FastAPI(title="Venice Boost")
db.init()


class Topic(BaseModel):
    topic: str


class Push(BaseModel):
    url: str
    topic: str = ""


@app.post("/hooks")
def make_hooks(t: Topic):
    return {"hooks": hooks.pick(t.topic)}


@app.post("/preflight")
async def gate(file: UploadFile):
    path = f"/tmp/{file.filename}"
    with open(path, "wb") as f:
        f.write(await file.read())
    return preflight.check(path)


@app.post("/boost")
def boost(t: Topic, bg: BackgroundTasks):
    """Called from the in-feed Boost button. Video already exists in the feed,
    so we pull its audio/visual signature and queue a fresh post."""
    hookset = hooks.pick(t.topic)
    band = scheduler.pick_band(db.conn())
    bg.add_task(worker.enqueue_topic, t.topic, hookset, band)
    return {"queued": True, "hooks": hookset, "hour": band}


@app.post("/push")
def push(p: Push, bg: BackgroundTasks):
    """Dashboard path. No phone-side TikTok login needed — the worker's own
    stored session does the posting."""
    hookset = hooks.pick(p.topic or p.url)
    band = scheduler.pick_band(db.conn())
    bg.add_task(worker.enqueue_url, p.url, hookset, band)
    return {"queued": True, "hooks": hookset, "hour": band}


@app.get("/queue")
def queue() -> list[str]:
    rows = db.conn().execute(
        "SELECT id, substr(target,1,60), hour, status FROM queue ORDER BY id DESC LIMIT 50"
    ).fetchall()
    return [f"#{r[0]} [{r[3]}] {r[2]}:00 — {r[1]}" for r in rows]
