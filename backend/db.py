import os
import sqlite3
from pathlib import Path

DB_PATH = Path(os.getenv("VENICE_DB_PATH", "venice.db"))
_CONN: sqlite3.Connection | None = None


def conn() -> sqlite3.Connection:
    global _CONN
    if _CONN is None:
        _CONN = sqlite3.connect(DB_PATH, check_same_thread=False)
    return _CONN


def init() -> None:
    c = conn()
    c.execute(
        """
        CREATE TABLE IF NOT EXISTS queue (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            target TEXT NOT NULL,
            hour INTEGER NOT NULL,
            status TEXT NOT NULL DEFAULT 'pending',
            created_at DATETIME DEFAULT CURRENT_TIMESTAMP
        )
        """
    )
    c.execute(
        """
        CREATE TABLE IF NOT EXISTS band_stats (
            hour INTEGER PRIMARY KEY,
            pulls INTEGER NOT NULL DEFAULT 0,
            total_reward REAL NOT NULL DEFAULT 0.0
        )
        """
    )
    for h in range(24):
        c.execute(
            "INSERT OR IGNORE INTO band_stats(hour, pulls, total_reward) VALUES(?, 0, 0.0)",
            (h,),
        )
    c.commit()
