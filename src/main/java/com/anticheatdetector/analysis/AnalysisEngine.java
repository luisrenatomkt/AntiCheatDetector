package com.anticheatdetector.analysis;

import com.anticheatdetector.config.Config;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;
import java.util.*;

/** Tracking, atribuição de eventos, detectores e pontuação. Confinado a uma única thread. */
public final class AnalysisEngine {
    private final Map<UUID, PlayerHistory> players = new HashMap<UUID, PlayerHistory>();
    private final SuspicionEngine suspicion = new SuspicionEngine();
    private final DetectorManager detectors;
    private final Map<UUID, PlayerReport> reports = new HashMap<UUID, PlayerReport>();

    public AnalysisEngine(Config config) { detectors = new DetectorManager(config); }

    public static final class Result {
        public final Map<UUID, PlayerReport> reports;
        public final List<Evidence> fresh;
        public Result(Map<UUID, PlayerReport> r, List<Evidence> f) { reports = r; fresh = f; }
    }

    public Result process(final TickFrame f) {
        List<Evidence> found = new ArrayList<Evidence>();
        final DetectionContext ctx = new DetectionContext(f.tick, f.config, f.networkQuality, players, found);
        final List<PlayerHistory> present = new ArrayList<PlayerHistory>();
        for (PlayerSample s : f.players) {
            PlayerHistory h = players.get(s.id);
            if (h == null) players.put(s.id, h = new PlayerHistory(s.id, f.tick));
            h.add(s);
            present.add(h);
        }
        for (UUID id : f.swings) {
            PlayerHistory h = players.get(id);
            if (h != null) h.swings.add(f.tick);
        }
        for (UUID id : f.hurts) {
            PlayerHistory h = players.get(id);
            if (h != null) h.lastHurt = f.tick;
        }
        // Durante interrupções de rede nada é analisado.
        if (!f.stalled) {
            for (final PlayerHistory h : present) {
                if (h.id.equals(f.localId)) continue;
                detectors.each(f.config, new DetectorManager.Call() {
                    public void on(Detector d) { d.onSample(ctx, h); }
                });
            }
            for (UUID id : f.hurts) resolveHit(ctx, f, present, id);
            for (int[] b : f.placements) resolvePlacement(ctx, f, present, b);
        } else {
            for (PlayerHistory h : present) h.lastReset = f.tick;
        }

        List<Evidence> fresh = new ArrayList<Evidence>();
        for (Evidence e : found) if (suspicion.add(e)) fresh.add(e);

        for (Iterator<PlayerHistory> it = players.values().iterator(); it.hasNext();) {
            PlayerHistory h = it.next();
            if (f.tick - h.lastSeen > 600) {
                detectors.forget(h.id);
                suspicion.forget(h.id);
                reports.remove(h.id);
                it.remove();
            }
        }
        for (PlayerHistory h : present)
            if (!h.id.equals(f.localId) && (f.tick % 10 == 0 || !reports.containsKey(h.id)))
                reports.put(h.id, report(h, f));
        for (Evidence e : fresh) {
            PlayerHistory h = players.get(e.player);
            if (h != null) reports.put(e.player, report(h, f));
        }
        return new Result(Collections.unmodifiableMap(new HashMap<UUID, PlayerReport>(reports)), fresh);
    }

    /** Só atribui o golpe quando há exatamente um candidato plausível. */
    private void resolveHit(final DetectionContext ctx, TickFrame f, List<PlayerHistory> present, UUID victimId) {
        final PlayerHistory victim = players.get(victimId);
        if (victim == null || victim.latest() == null) return;
        PlayerHistory only = null;
        for (PlayerHistory h : present) {
            if (h == victim || !h.swungWithin(f.tick, 2) || Geometry.reach(h.latest(), victim.latest()) > 6) continue;
            if (only != null) return;
            only = h;
        }
        if (only == null || only.id.equals(f.localId)) return;
        final PlayerHistory attacker = only;
        final boolean critical = f.crits.contains(victimId);
        detectors.each(f.config, new DetectorManager.Call() {
            public void on(Detector d) { d.onHit(ctx, attacker, victim, critical); }
        });
    }

    private void resolvePlacement(final DetectionContext ctx, TickFrame f, List<PlayerHistory> present, final int[] b) {
        PlayerHistory only = null;
        boolean under = false;
        for (PlayerHistory h : present) {
            PlayerSample s = h.latest();
            double dx = s.x - (b[0] + 0.5), dz = s.z - (b[2] + 0.5), dy = s.y - (b[1] + 1);
            if (dx * dx + dy * dy + dz * dz > 25) continue;
            boolean below = Math.abs(dx) < 1.3 && Math.abs(dz) < 1.3 && dy > -0.3 && dy < 1.4;
            if (below) {
                if (under) return;
                under = true;
                only = h;
            }
        }
        if (only == null || only.id.equals(f.localId)) return;
        final PlayerHistory builder = only;
        detectors.each(f.config, new DetectorManager.Call() {
            public void on(Detector d) { d.onPlacement(ctx, builder, b); }
        });
    }

    private PlayerReport report(PlayerHistory h, TickFrame f) {
        Config.General g = f.config.general;
        int score = suspicion.score(h.id, f.tick, g.halfLifeSeconds);
        int seconds = h.observedTicks / 20;
        List<Map.Entry<DetectorType, Double>> parts = new ArrayList<Map.Entry<DetectorType, Double>>(
                suspicion.perDetector(h.id, f.tick, g.halfLifeSeconds).entrySet());
        Collections.sort(parts, new Comparator<Map.Entry<DetectorType, Double>>() {
            public int compare(Map.Entry<DetectorType, Double> a, Map.Entry<DetectorType, Double> b) {
                return Double.compare(b.getValue(), a.getValue());
            }
        });
        Map<DetectorType, Integer> breakdown = new LinkedHashMap<DetectorType, Integer>();
        for (Map.Entry<DetectorType, Double> e : parts)
            if (e.getValue() >= 1) breakdown.put(e.getKey(), (int) Math.round(e.getValue()));
        Level level = score >= g.veryHighScore ? Level.VERY_HIGH : score >= g.highScore ? Level.HIGH
                : score >= g.suspectScore ? Level.SUSPECT
                : seconds < g.minObservationSeconds ? Level.INCONCLUSIVE : Level.LEGIT;
        PlayerSample s = h.latest();
        double confidence = Math.min(1, seconds / 60.0) * f.networkQuality;
        return new PlayerReport(h.id, s.name, score, confidence, level,
                Collections.unmodifiableMap(breakdown),
                Collections.unmodifiableList(new ArrayList<Evidence>(suspicion.history(h.id))),
                detectors.inconclusive(f.config, h.id), s.pingEstimate, seconds);
    }

    public void reset() {
        players.clear();
        reports.clear();
        suspicion.clear();
        detectors.clear();
    }
}
