import math
import sqlite3


def pick_band(conn: sqlite3.Connection) -> int:
    rows = conn.execute(
        "SELECT hour, pulls, total_reward FROM band_stats ORDER BY hour ASC"
    ).fetchall()
    if not rows:
        return 18

    for hour, pulls, _ in rows:
        if pulls == 0:
            return int(hour)

    total_pulls = sum(r[1] for r in rows)
    best_hour = 0
    best_ucb = -1.0
    for hour, pulls, total_reward in rows:
        mean = total_reward / pulls
        bonus = math.sqrt(2.0 * math.log(total_pulls) / pulls)
        ucb = mean + bonus
        if ucb > best_ucb:
            best_ucb = ucb
            best_hour = int(hour)
    return best_hour


def record_reward(conn: sqlite3.Connection, hour: int, reward: float) -> None:
    conn.execute(
        "UPDATE band_stats SET pulls = pulls + 1, total_reward = total_reward + ? WHERE hour = ?",
        (reward, hour % 24),
    )
    conn.commit()
