package com.anticheatdetector.detectors.combat;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Ataques fora do campo de visão ou enquanto usa arco/comida. */
public final class KillAuraDetector extends AbstractDetector {
    public KillAuraDetector() { super(DetectorType.KILLAURA); }
    @Override protected int minObservations() { return 5; }

    @Override public void onHit(DetectionContext ctx, PlayerHistory a, PlayerHistory v, boolean critical) {
        float best = 180;
        for (int i = 0; i < 4 && i < a.samples.size(); i++)
            best = Math.min(best, Math.abs(Geometry.yawError(a.samples.get(i), v.latest())));
        PlayerSample s = a.latest(), before = a.samples.get(4);
        boolean close = Math.hypot(s.x - v.latest().x, s.z - v.latest().z) < 1.2;
        boolean busy = s.usingBowOrFood && before != null && before.usingBowOrFood;
        boolean odd = busy || (!close && best > 70);
        if (tally(a.id, odd, 10, 3))
            ctx.emit(a, type(), busy ? 0.8 : best / 150.0, 0.7, "hit:" + a.id + ':' + ctx.tick,
                    busy ? "Ataques enquanto usava item" : "Ataques repetidos fora do campo de visão",
                    "erro de mira " + Math.round(best) + " graus");
    }
}
