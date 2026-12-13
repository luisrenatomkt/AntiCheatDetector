package com.anticheatdetector.detectors.movement;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Movimento por dentro de blocos sólidos. */
public final class PhaseDetector extends AbstractDetector {
    public PhaseDetector() { super(DetectorType.PHASE); }

    @Override public void onSample(DetectionContext ctx, PlayerHistory p) {
        State st = state(p.id);
        st.observations++;
        PlayerSample s = p.latest(), old = p.samples.get(10);
        boolean in = old != null && s.insideSolid && !p.movementExempt(ctx.tick)
                && Math.hypot(s.x - old.x, s.z - old.z) > 0.5;
        st.streak = in ? st.streak + 1 : 0;
        if (st.streak >= 10 && cooldown(p.id, ctx.tick, 80))
            ctx.emit(p, type(), 0.8, 0.65, "move:" + p.id + ':' + (ctx.tick / 40),
                    "Movimento dentro de bloco sólido", "mais de 500 ms");
    }
}
