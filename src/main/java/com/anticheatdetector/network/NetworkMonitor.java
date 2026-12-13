package com.anticheatdetector.network;

/** Estimativa de qualidade a partir do que o cliente recebe. Escrita pela thread de rede, lida pela principal. */
public final class NetworkMonitor {
    private volatile long lastPacket, lastTime, lastCorrection;
    private volatile double tps = 20, jitter;

    public void onPacket(long now) { lastPacket = now; }

    /** S03TimeUpdate chega a cada 20 ticks do servidor. */
    public void onTimeUpdate(long now) {
        if (lastTime > 0) {
            double interval = Math.max(1, now - lastTime);
            tps = tps * 0.7 + Math.min(20, 20000 / interval) * 0.3;
            jitter = jitter * 0.7 + Math.abs(interval - 1000) * 0.3;
        }
        lastTime = now;
    }

    public void onCorrection(long now) { lastCorrection = now; }

    public boolean stalled(long now) { return lastPacket > 0 && now - lastPacket > 500; }

    public double quality(long now) {
        double q = 1;
        q *= Math.max(0.3, Math.min(1, (tps - 8) / 11));
        q *= Math.max(0.4, 1 - Math.max(0, jitter - 60) / 600);
        if (now - lastCorrection < 3000) q *= 0.6;
        return stalled(now) ? 0.1 : q;
    }

    public double tps() { return tps; }

    public void reset() {
        lastPacket = lastTime = lastCorrection = 0;
        tps = 20;
        jitter = 0;
    }
}
