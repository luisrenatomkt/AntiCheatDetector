package com.anticheatdetector.detectors.rotation;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Giro brusco no momento do ataque seguido de retorno à direção original. */
public final class SnapDetector extends AbstractDetector {
    public SnapDetector() { super(DetectorType.ROTATION_SNAP); }

    @Override public void onSample(DetectionContext ctx, PlayerHistory p) {
        state(p.id).observations++;
        PlayerSample old = p.samples.get(8);
        if (old == null) return;
        float peak = 0;
        boolean swung = false;
        for (int i = 1; i < 8; i++) {
            PlayerSample s = p.samples.get(i);
            float d = Math.abs(Geometry.wrap(s.yaw - old.yaw));
            if (d > peak) { peak = d; swung = p.swungWithin(s.tick + 1, 2); }
        }
        float back = Math.abs(Geometry.wrap(p.latest().yaw - old.yaw));
        if (swung && peak > 100 && back < 8 && cooldown(p.id, ctx.tick, 9) && tally(p.id, true, 3, 2))
            ctx.emit(p, type(), peak / 180.0, 0.65, "snap:" + p.id + ':' + ctx.tick,
                    "Snaps de mira com retorno durante ataques", Math.round(peak) + " graus em menos de 400 ms");
    }
}
