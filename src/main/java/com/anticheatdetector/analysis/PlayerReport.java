package com.anticheatdetector.analysis;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Resultado imutável publicado para a thread principal. */
public final class PlayerReport {
    public final UUID id;
    public final String name;
    public final int score, pingEstimate, observedSeconds;
    public final double confidence;
    public final Level level;
    /** Pontos por detector, do maior para o menor. */
    public final Map<DetectorType, Integer> breakdown;
    /** Mais recentes primeiro. */
    public final List<Evidence> history;
    public final List<DetectorType> inconclusive;

    public PlayerReport(UUID id, String name, int score, double confidence, Level level,
            Map<DetectorType, Integer> breakdown, List<Evidence> history,
            List<DetectorType> inconclusive, int pingEstimate, int observedSeconds) {
        this.id = id; this.name = name; this.score = score; this.confidence = confidence;
        this.level = level; this.breakdown = breakdown; this.history = history;
        this.inconclusive = inconclusive; this.pingEstimate = pingEstimate;
        this.observedSeconds = observedSeconds;
    }

    public DetectorType top() {
        return breakdown.isEmpty() ? null : breakdown.keySet().iterator().next();
    }
}
