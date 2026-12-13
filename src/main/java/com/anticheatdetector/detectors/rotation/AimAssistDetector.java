package com.anticheatdetector.detectors.rotation;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Erro de mira quase constante enquanto o ângulo até o alvo muda bastante. Experimental. */
public final class AimAssistDetector extends AbstractDetector {
    private static final int N = 8;
    private final java.util.Map<java.util.UUID, double[][]> data = new java.util.HashMap<java.util.UUID, double[][]>();
    public AimAssistDetector() { super(DetectorType.AIMASSIST); }
    @Override protected int minObservations() { return 8; }

    @Override public void onHit(DetectionContext ctx, PlayerHistory a, PlayerHistory v, boolean critical) {
        double[][] d = data.get(a.id);
        if (d == null) data.put(a.id, d = new double[2][N]);
        State s = state(a.id);
        float error = Geometry.yawError(a.latest(), v.latest());
        d[0][s.streak] = error;
        d[1][s.streak] = Geometry.wrap(error + a.latest().yaw);
        s.observations++;
        if (++s.streak < N) return;
        s.streak = 0;
        double spread = Stats.stdDev(d[0], N), motion = Stats.stdDev(d[1], N);
        if (spread < 1.6 && motion > 25)
            ctx.emit(a, type(), 0.6, 0.5, "aim:" + a.id + ':' + ctx.tick,
                    "Mira acompanha o alvo com precisão muito regular",
                    String.format("desvio %.1f para variação de %.0f graus", spread, motion));
    }

    @Override public void forget(java.util.UUID id) { super.forget(id); data.remove(id); }
    @Override public void clear() { super.clear(); data.clear(); }
}
