package com.anticheatdetector.tracking;

import java.util.UUID;

/** Perfil de um jogador; pertence exclusivamente à thread de análise. */
public final class PlayerHistory {
    public static final long NEVER = -100000;
    public final UUID id;
    public final RingBuffer<PlayerSample> samples = new RingBuffer<PlayerSample>(100);
    public final RingBuffer<Long> swings = new RingBuffer<Long>(16);
    public long firstSeen, lastSeen, lastHurt = NEVER, lastReset = NEVER;
    public int observedTicks;

    public PlayerHistory(UUID id, long tick) {
        this.id = id;
        firstSeen = lastSeen = tick;
    }

    public PlayerSample latest() { return samples.get(0); }

    public void add(PlayerSample s) {
        PlayerSample last = latest();
        if (last != null) {
            double dx = s.x - last.x, dy = s.y - last.y, dz = s.z - last.z;
            // Teleporte, respawn ou lacuna de observação: não comparar posições antigas.
            if (s.tick - last.tick > 5 || dx * dx + dz * dz > 36 || Math.abs(dy) > 8) {
                samples.clear();
                swings.clear();
                lastReset = s.tick;
            }
        }
        samples.add(s);
        lastSeen = s.tick;
        observedTicks++;
    }

    public boolean swungWithin(long tick, int before) {
        for (int i = 0; i < swings.size(); i++) {
            long t = swings.get(i);
            if (t <= tick && tick - t <= before) return true;
        }
        return false;
    }

    /** Situações em que a física normal não se aplica. */
    public boolean movementExempt(long tick) {
        PlayerSample s = latest();
        return s == null || s.exempt || s.riding || tick - lastHurt < 40 || tick - lastReset < 40;
    }
}
