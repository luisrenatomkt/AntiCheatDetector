package com.anticheatdetector.detectors;

import com.anticheatdetector.analysis.DetectorType;
import com.anticheatdetector.config.Config;
import com.anticheatdetector.detectors.building.*;
import com.anticheatdetector.detectors.clicking.AutoClickerUnobservable;
import com.anticheatdetector.detectors.combat.*;
import com.anticheatdetector.detectors.miscellaneous.MiscUnobservable;
import com.anticheatdetector.detectors.movement.*;
import com.anticheatdetector.detectors.network.BlinkDetector;
import com.anticheatdetector.detectors.rotation.*;
import com.anticheatdetector.detectors.visual.VisualUnobservable;
import java.util.*;

/** Registro central. Uma falha em um detector não derruba os outros. */
public final class DetectorManager {
    private final List<Detector> all = new ArrayList<Detector>();
    private final Set<DetectorType> failed = EnumSet.noneOf(DetectorType.class);

    public DetectorManager(Config config) {
        Detector[] real = { new ReachDetector(), new KillAuraDetector(), new MultiAuraDetector(),
                new CriticalsDetector(), new VelocityDetector(), new HitboxDetector(),
                new AimAssistDetector(), new SnapDetector(), new InvalidRotationDetector(), new SpinDetector(),
                new SpeedDetector(), new FlyDetector(), new NoFallDetector(), new JesusDetector(),
                new SpiderDetector(), new StepDetector(), new AirJumpDetector(), new LongJumpDetector(),
                new PhaseDetector(), new ScaffoldDetector(), new FastPlaceDetector(), new TowerDetector(),
                new BlinkDetector() };
        for (Detector d : real) all.add(d);
        for (DetectorType t : DetectorType.values()) {
            if (t.observable) continue;
            if (t == DetectorType.AUTOCLICKER) all.add(new AutoClickerUnobservable(t));
            else if (t.category == DetectorType.Category.VISUAL) all.add(new VisualUnobservable(t));
            else all.add(new MiscUnobservable(t));
        }
        for (Detector d : all) d.initialize(config);
    }

    public interface Call { void on(Detector d); }

    public void each(Config config, Call call) {
        for (Detector d : all) {
            if (!d.type().observable || !config.isEnabled(d.type()) || failed.contains(d.type())) continue;
            try {
                call.on(d);
            } catch (RuntimeException e) {
                failed.add(d.type());
                System.err.println("[AntiCheatDetector] detector desativado: " + d.type() + " " + e);
                e.printStackTrace();
            }
        }
    }

    public List<DetectorType> inconclusive(Config config, UUID id) {
        List<DetectorType> out = new ArrayList<DetectorType>();
        for (Detector d : all)
            if (d.type().observable && config.isEnabled(d.type()) && !d.hasEnoughData(id)) out.add(d.type());
        return out;
    }

    public void forget(UUID id) { for (Detector d : all) d.forget(id); }

    public void clear() { for (Detector d : all) d.clear(); failed.clear(); }
}
