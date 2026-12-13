package com.anticheatdetector.detectors.combat;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Vítima que praticamente não se desloca depois de receber golpes corpo a corpo. */
public final class VelocityDetector extends AbstractDetector {
    private final java.util.Map<java.util.UUID, PlayerSample> pending = new java.util.HashMap<java.util.UUID, PlayerSample>();
    public VelocityDetector() { super(DetectorType.VELOCITY); }
    @Override protected int minObservations() { return 5; }

    @Override public void onHit(DetectionContext ctx, PlayerHistory a, PlayerHistory v, boolean critical) {
        PlayerSample s = v.latest();
        if (!s.wallAdjacent && !s.inWeb && !s.inLiquid && !s.sneaking && !s.riding && !s.exempt)
            pending.put(v.id, s);
    }

    @Override public void onSample(DetectionContext ctx, PlayerHistory p) {
        PlayerSample from = pending.get(p.id), now = p.latest();
        if (from == null || now.tick - from.tick < 8) return;
        pending.remove(p.id);
        if (p.lastReset > from.tick || now.wallAdjacent) return;
        double moved = Math.hypot(now.x - from.x, now.z - from.z);
        if (tally(p.id, moved < 0.12 && Math.abs(now.y - from.y) < 0.12, 6, 5))
            ctx.emit(p, type(), 0.7, 0.55, "kb:" + p.id + ':' + ctx.tick,
                    "Quase sem knockback em vários golpes", String.format("deslocamento %.2f", moved));
    }

    @Override public void forget(java.util.UUID id) { super.forget(id); pending.remove(id); }
    @Override public void clear() { super.clear(); pending.clear(); }
}
