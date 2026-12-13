package com.anticheatdetector.detectors;

import com.anticheatdetector.analysis.DetectorType;
import com.anticheatdetector.config.Config;
import com.anticheatdetector.tracking.PlayerHistory;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Estado por jogador, contagem em janela e intervalo mínimo entre evidências. */
public abstract class AbstractDetector implements Detector {
    protected static final class State {
        public long window, lastReport = PlayerHistory.NEVER, mark = PlayerHistory.NEVER;
        public int observations, streak;
        public double value;
    }

    private final DetectorType type;
    private final Map<UUID, State> states = new HashMap<UUID, State>();

    protected AbstractDetector(DetectorType type) { this.type = type; }

    public final DetectorType type() { return type; }

    protected State state(UUID id) {
        State s = states.get(id);
        if (s == null) states.put(id, s = new State());
        return s;
    }

    /**
     * Registra uma observação numa janela das últimas {@code size} e devolve true quando ao menos
     * {@code needed} foram positivas. A janela é zerada ao disparar.
     */
    protected boolean tally(UUID id, boolean positive, int size, int needed) {
        State s = state(id);
        s.observations++;
        s.window = ((s.window << 1) | (positive ? 1 : 0)) & ((1L << size) - 1);
        if (positive && Long.bitCount(s.window) >= needed) {
            s.window = 0;
            return true;
        }
        return false;
    }

    protected boolean cooldown(UUID id, long tick, int ticks) {
        State s = state(id);
        if (tick - s.lastReport < ticks) return false;
        s.lastReport = tick;
        return true;
    }

    public boolean hasEnoughData(UUID id) {
        State s = states.get(id);
        return s != null && s.observations >= minObservations();
    }

    protected int minObservations() { return 40; }
    public void initialize(Config config) {}
    public void onSample(DetectionContext ctx, PlayerHistory p) {}
    public void onHit(DetectionContext ctx, PlayerHistory a, PlayerHistory v, boolean critical) {}
    public void onPlacement(DetectionContext ctx, PlayerHistory p, int[] block) {}
    public void forget(UUID id) { states.remove(id); }
    public void clear() { states.clear(); }
}
