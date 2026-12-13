package com.anticheatdetector.analysis;

import java.util.*;

/**
 * Pontuação 0..100. Regras: evidências do mesmo evento não se acumulam; cada detector satura;
 * há decaimento exponencial; um único registro nunca passa de 45, um único detector de 65 e
 * VERY HIGH exige duas categorias independentes.
 */
public final class SuspicionEngine {
    private static final int MAX_HISTORY = 64;
    private final Map<UUID, LinkedList<Evidence>> store = new HashMap<UUID, LinkedList<Evidence>>();

    /** @return false se a evidência era duplicata mais fraca. */
    public boolean add(Evidence e) {
        LinkedList<Evidence> list = store.get(e.player);
        if (list == null) store.put(e.player, list = new LinkedList<Evidence>());
        for (Iterator<Evidence> it = list.iterator(); it.hasNext();) {
            Evidence old = it.next();
            if (old.eventKey.equals(e.eventKey)) {
                if (old.intensity * old.confidence * old.type.weight
                        >= e.intensity * e.confidence * e.type.weight) return false;
                it.remove();
            }
        }
        list.addFirst(e);
        if (list.size() > MAX_HISTORY) list.removeLast();
        return true;
    }

    private static double decay(Evidence e, long tick, double halfLifeSeconds) {
        return Math.pow(0.5, Math.max(0, tick - e.tick) / (halfLifeSeconds * 20));
    }

    public Map<DetectorType, Double> perDetector(UUID id, long tick, double halfLife) {
        Map<DetectorType, Double> miss = new EnumMap<DetectorType, Double>(DetectorType.class);
        for (Evidence e : history(id)) {
            double p = 0.45 * e.intensity * e.confidence * e.type.weight * decay(e, tick, halfLife);
            Double m = miss.get(e.type);
            miss.put(e.type, (m == null ? 1 : m) * (1 - p));
        }
        for (Map.Entry<DetectorType, Double> en : miss.entrySet())
            en.setValue(65 * (1 - en.getValue()));
        return miss;
    }

    public int score(UUID id, long tick, double halfLife) {
        Map<DetectorType.Category, Double> groups = new EnumMap<DetectorType.Category, Double>(DetectorType.Category.class);
        Map<DetectorType, Double> detectors = perDetector(id, tick, halfLife);
        for (Map.Entry<DetectorType, Double> en : detectors.entrySet()) {
            Double g = groups.get(en.getKey().category);
            double prev = g == null ? 0 : g, v = en.getValue();
            // Detectores da mesma categoria são correlacionados: o segundo vale menos.
            groups.put(en.getKey().category, Math.max(prev, v) + 0.35 * Math.min(prev, v));
        }
        double keep = 1;
        int significant = 0;
        for (double g : groups.values()) {
            keep *= 1 - Math.min(75, g) / 100;
            if (g >= 20) significant++;
        }
        double score = 100 * (1 - keep);
        if (history(id).size() <= 1) score = Math.min(score, 45);
        if (detectors.size() <= 1) score = Math.min(score, 65);
        if (significant < 2) score = Math.min(score, 79);
        return (int) Math.round(score);
    }

    public List<Evidence> history(UUID id) {
        List<Evidence> l = store.get(id);
        return l == null ? Collections.<Evidence>emptyList() : l;
    }

    public void forget(UUID id) { store.remove(id); }

    public void clear() { store.clear(); }
}
