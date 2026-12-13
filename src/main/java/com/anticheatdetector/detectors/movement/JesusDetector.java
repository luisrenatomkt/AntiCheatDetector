package com.anticheatdetector.detectors.movement;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Caminhar sobre a superfície de líquidos. */
public final class JesusDetector extends AbstractDetector {
    public JesusDetector() { super(DetectorType.JESUS); }

    @Override public void onSample(DetectionContext ctx, PlayerHistory p) {
        State st = state(p.id);
        st.observations++;
        PlayerSample s = p.latest(), old = p.samples.get(5);
        boolean on = old != null && s.liquidBelow && !s.groundBelow && !p.movementExempt(ctx.tick)
                && Math.abs(s.y - old.y) < 0.15 && Math.hypot(s.x - old.x, s.z - old.z) > 0.4;
        st.streak = on ? st.streak + 1 : 0;
        if (st.streak >= 25 && cooldown(p.id, ctx.tick, 60))
            ctx.emit(p, type(), 0.8, 0.75, "move:" + p.id + ':' + (ctx.tick / 40),
                    "Caminha sobre líquido", "mais de 1,2 s na superfície");
    }
}
