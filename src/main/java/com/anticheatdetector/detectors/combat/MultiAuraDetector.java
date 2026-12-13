package com.anticheatdetector.detectors.combat;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Mesmo atacante ferindo vítimas diferentes quase no mesmo instante, em direções distintas. */
public final class MultiAuraDetector extends AbstractDetector {
    private final java.util.Map<java.util.UUID, PlayerSample> last = new java.util.HashMap<java.util.UUID, PlayerSample>();
    public MultiAuraDetector() { super(DetectorType.MULTIAURA); }
    @Override protected int minObservations() { return 5; }

    @Override public void onHit(DetectionContext ctx, PlayerHistory a, PlayerHistory v, boolean critical) {
        PlayerSample prev = last.put(a.id, v.latest());
        boolean multi = prev != null && !prev.id.equals(v.id) && v.latest().tick - prev.tick <= 2
                && Math.abs(Geometry.wrap(Geometry.yawError(a.latest(), v.latest())
                        - Geometry.yawError(a.latest(), prev))) > 60;
        if (tally(a.id, multi, 16, 3))
            ctx.emit(a, type(), 0.8, 0.65, "multi:" + a.id + ':' + ctx.tick,
                    "Vários alvos em direções distintas em até 100 ms", "3 ocorrências");
    }

    @Override public void forget(java.util.UUID id) { super.forget(id); last.remove(id); }
    @Override public void clear() { super.clear(); last.clear(); }
}
