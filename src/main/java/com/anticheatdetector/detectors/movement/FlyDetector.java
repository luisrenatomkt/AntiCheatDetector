package com.anticheatdetector.detectors.movement;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** No ar, sem apoio, sem cair. */
public final class FlyDetector extends AbstractDetector {
    public FlyDetector() { super(DetectorType.FLY); }

    @Override public void onSample(DetectionContext ctx, PlayerHistory p) {
        State st = state(p.id);
        st.observations++;
        PlayerSample s = p.latest(), old = p.samples.get(10);
        boolean air = !s.groundBelow && !s.inLiquid && !s.liquidBelow && !s.onLadder && !s.inWeb;
        if (!air || old == null || p.movementExempt(ctx.tick)) { st.streak = 0; return; }
        st.streak = s.y - old.y > -0.25 ? st.streak + 1 : 0;
        if (st.streak >= 24 && cooldown(p.id, ctx.tick, 60))
            ctx.emit(p, type(), 0.85, 0.8, "move:" + p.id + ':' + (ctx.tick / 40),
                    "Permanece no ar sem cair", String.format("variação de altura %.2f em 500 ms", s.y - old.y));
    }
}
