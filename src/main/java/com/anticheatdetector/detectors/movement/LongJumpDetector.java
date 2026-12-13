package com.anticheatdetector.detectors.movement;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Distância horizontal entre a decolagem e o pouso na mesma altura. */
public final class LongJumpDetector extends AbstractDetector {
    private final java.util.Map<java.util.UUID, PlayerSample> takeoff = new java.util.HashMap<java.util.UUID, PlayerSample>();
    public LongJumpDetector() { super(DetectorType.LONGJUMP); }

    @Override public void onSample(DetectionContext ctx, PlayerHistory p) {
        state(p.id).observations++;
        PlayerSample s = p.latest();
        if (p.movementExempt(ctx.tick) || s.potion || s.iceBelow || s.bouncyBelow || s.inLiquid) {
            takeoff.remove(p.id);
            return;
        }
        PlayerSample from = takeoff.get(p.id);
        if (s.groundBelow) {
            takeoff.put(p.id, s);
            if (from == null || s.tick - from.tick < 6) return;
            double dist = Math.hypot(s.x - from.x, s.z - from.z);
            if (dist > 6.5 && Math.abs(s.y - from.y) < 0.6 && tally(p.id, true, 3, 2))
                ctx.emit(p, type(), 0.7, 0.6, "move:" + p.id + ':' + (ctx.tick / 40),
                        "Saltos longos demais", String.format("%.1f blocos", dist));
        }
    }

    @Override public void forget(java.util.UUID id) { super.forget(id); takeoff.remove(id); }
    @Override public void clear() { super.clear(); takeoff.clear(); }
}
