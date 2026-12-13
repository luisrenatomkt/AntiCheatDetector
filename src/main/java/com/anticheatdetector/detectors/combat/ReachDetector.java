package com.anticheatdetector.detectors.combat;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Alcance estimado: usa a MENOR distância entre posições recentes, para absorver latência. */
public final class ReachDetector extends AbstractDetector {
    public ReachDetector() { super(DetectorType.REACH); }
    @Override protected int minObservations() { return 5; }

    @Override public void onHit(DetectionContext ctx, PlayerHistory a, PlayerHistory v, boolean critical) {
        double best = Double.MAX_VALUE;
        for (int i = 0; i < 8 && i < a.samples.size(); i++)
            for (int j = 0; j < 10 && j < v.samples.size(); j++)
                best = Math.min(best, Geometry.reach(a.samples.get(i), v.samples.get(j)));
        if (best == Double.MAX_VALUE || a.latest().exempt) return;
        if (tally(a.id, best > 3.35, 10, 3))
            ctx.emit(a, type(), (best - 3.2) / 1.0, 0.75, "reach:" + a.id + ':' + ctx.tick,
                    "Golpes repetidos além do alcance vanilla", String.format("%.2f blocos", best));
    }
}
