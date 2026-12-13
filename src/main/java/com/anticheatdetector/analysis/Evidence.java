package com.anticheatdetector.analysis;

import java.util.UUID;

public final class Evidence {
    public final UUID player;
    public final DetectorType type;
    /** Ambos de 0 a 1. */
    public final double intensity, confidence;
    public final long tick, timeMillis;
    /** Identifica o evento de origem; evidências com a mesma chave não se somam. */
    public final String eventKey, description, data, context, legitimate;

    public Evidence(UUID player, DetectorType type, double intensity, double confidence, long tick,
            String eventKey, String description, String data, String context) {
        this.player = player; this.type = type;
        this.intensity = clamp(intensity); this.confidence = clamp(confidence);
        this.tick = tick; this.timeMillis = System.currentTimeMillis();
        this.eventKey = eventKey; this.description = description; this.data = data;
        this.context = context; this.legitimate = type.limitation;
    }

    private static double clamp(double v) { return v < 0 ? 0 : v > 1 ? 1 : v; }

    public String strength() {
        double s = intensity * confidence;
        return s >= 0.5 ? "forte" : s >= 0.25 ? "moderada" : "fraca";
    }
}
