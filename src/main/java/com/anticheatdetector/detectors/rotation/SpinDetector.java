package com.anticheatdetector.detectors.rotation;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Mesmo delta grande de yaw repetido muitas vezes (spinbot). */
public final class SpinDetector extends AbstractDetector {
    public SpinDetector() { super(DetectorType.SPIN); }

    @Override public void onSample(DetectionContext ctx, PlayerHistory p) {
        State s = state(p.id);
        s.observations++;
        PlayerSample now = p.latest(), prev = p.samples.get(2);
        if (prev == null || now.tick % 2 != 0) return;
        float delta = Geometry.wrap(now.yaw - prev.yaw);
        s.streak = Math.abs(delta) > 30 && Math.abs(delta - s.value) < 1.5 ? s.streak + 1 : 0;
        s.value = delta;
        if (s.streak >= 20 && cooldown(p.id, ctx.tick, 200))
            ctx.emit(p, type(), 0.7, 0.7, "spin:" + p.id + ':' + ctx.tick,
                    "Rotação mecânica contínua", Math.round(delta) + " graus a cada 100 ms");
    }
}
