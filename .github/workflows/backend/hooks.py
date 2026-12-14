import hashlib

TEMPLATES = [
    "Nobody talks about this {topic} trick until it's too late",
    "Stop scrolling if you care about {topic} — watch the end",
    "3 seconds into {topic} and everything changed",
    "The {topic} setup everyone is quietly switching to",
    "Why your {topic} results stall (and the 10-second fix)",
]


def _score(hook: str, topic: str) -> float:
    score = 1.0
    if len(hook) <= 68:
        score += 0.35
    if any(ch.isdigit() for ch in hook):
        score += 0.2
    digest = int(hashlib.sha256(f"{topic}:{hook}".encode()).hexdigest()[:8], 16)
    score += (digest % 100) / 1000.0
    return score


def pick(topic: str, limit: int = 3) -> list[str]:
    clean = (topic or "this").strip()
    if clean.startswith("http"):
        clean = "this trend"
    candidates = [t.format(topic=clean) for t in TEMPLATES]
    ranked = sorted(candidates, key=lambda h: _score(h, clean), reverse=True)
    return ranked[:limit]
