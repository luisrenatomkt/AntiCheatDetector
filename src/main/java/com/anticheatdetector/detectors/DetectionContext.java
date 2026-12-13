package com.anticheatdetector.detectors;

import com.anticheatdetector.analysis.DetectorType;
import com.anticheatdetector.analysis.Evidence;
import com.anticheatdetector.config.Config;
import com.anticheatdetector.tracking.PlayerHistory;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class DetectionContext {
    public final long tick;
    public final Config config;
    public final double networkQuality;
    public final Map<UUID, PlayerHistory> players;
    private final List<Evidence> sink;

    public DetectionContext(long tick, Config config, double quality,
            Map<UUID, PlayerHistory> players, List<Evidence> sink) {
        this.tick = tick; this.config = config; this.networkQuality = quality;
        this.players = players; this.sink = sink;
    }

    public void emit(PlayerHistory p, DetectorType type, double intensity, double confidence,
            String eventKey, String description, String data) {
        double c = confidence * networkQuality * config.group(type.category).sensitivity;
        int ping = p.latest() == null ? -1 : p.latest().pingEstimate;
        if (ping > 250) c *= 0.6;
        sink.add(new Evidence(p.id, type, intensity, Math.min(0.95, c), tick, eventKey, description, data,
                "qualidade de rede " + Math.round(networkQuality * 100) + "%, ping estimado " + ping + " ms"));
    }
}
