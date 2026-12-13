import com.anticheatdetector.analysis.*;
import com.anticheatdetector.config.Config;
import com.anticheatdetector.tracking.*;
import java.util.UUID;

/** Testes do núcleo sem Minecraft: java -cp out CoreTests */
public class CoreTests {
    static final UUID A = new UUID(0, 1), B = new UUID(0, 2);
    static int failures;

    static void check(boolean ok, String what) {
        System.out.println((ok ? "ok   " : "FAIL ") + what);
        if (!ok) failures++;
    }

    static PlayerSample sample(UUID id, long t, double x, double y, double z) {
        PlayerSample s = new PlayerSample();
        s.id = id; s.name = id.toString(); s.tick = t; s.x = x; s.y = y; s.z = z;
        s.onGround = s.groundBelow = s.moved = true;
        return s;
    }

    interface Scenario { void fill(TickFrame f, int t); }

    static PlayerReport run(Scenario sc, int ticks) {
        Config c = new Config().sanitize();
        AnalysisEngine engine = new AnalysisEngine(c);
        AnalysisEngine.Result r = null;
        for (int t = 1; t <= ticks; t++) {
            TickFrame f = new TickFrame();
            f.tick = t; f.config = c;
            sc.fill(f, t);
            r = engine.process(f);
        }
        return r.reports.get(A);
    }

    static Evidence ev(DetectorType type, long tick, String key) {
        return new Evidence(A, type, 1, 0.95, tick, key, "d", "", "");
    }

    public static void main(String[] args) {
        RingBuffer<Integer> rb = new RingBuffer<Integer>(3);
        for (int i = 1; i <= 5; i++) rb.add(i);
        check(rb.size() == 3 && rb.get(0) == 5 && rb.get(2) == 3 && rb.get(3) == null, "buffer circular");

        SuspicionEngine s = new SuspicionEngine();
        s.add(ev(DetectorType.FLY, 0, "a"));
        int one = s.score(A, 0, 90);
        check(one > 0 && one < 50, "uma evidência não passa de SUSPECT: " + one);
        check(!s.add(ev(DetectorType.SPEED, 0, "a")), "mesmo evento não duplica");
        for (int i = 0; i < 40; i++) s.add(ev(DetectorType.FLY, 0, "f" + i));
        check(s.score(A, 0, 90) <= 65, "um só detector limitado a 65");
        for (int i = 0; i < 20; i++) {
            s.add(ev(DetectorType.REACH, 0, "r" + i));
            s.add(ev(DetectorType.INVALID_ROTATION, 0, "p" + i));
        }
        int many = s.score(A, 0, 90);
        check(many >= 80 && many <= 100, "categorias independentes chegam a VERY HIGH: " + many);
        check(s.score(A, 20 * 900, 90) < 20, "decaimento temporal");

        PlayerReport walk = run(new Scenario() {
            public void fill(TickFrame f, int t) { f.players.add(sample(A, t, t * 0.28, 64, 0)); }
        }, 400);
        check(walk.score == 0 && walk.level == Level.LEGIT, "sprint normal é LEGIT");

        PlayerReport young = run(new Scenario() {
            public void fill(TickFrame f, int t) { f.players.add(sample(A, t, 0, 64, 0)); }
        }, 40);
        check(young.level == Level.INCONCLUSIVE, "pouco tempo é INCONCLUSIVE");

        PlayerReport speed = run(new Scenario() {
            public void fill(TickFrame f, int t) { f.players.add(sample(A, t, t * 0.8, 64, 0)); }
        }, 200);
        check(speed.breakdown.containsKey(DetectorType.SPEED), "detecta Speed");

        PlayerReport fly = run(new Scenario() {
            public void fill(TickFrame f, int t) {
                PlayerSample p = sample(A, t, t * 0.2, 80, 0);
                p.onGround = p.groundBelow = false;
                f.players.add(p);
            }
        }, 200);
        check(fly.breakdown.containsKey(DetectorType.FLY), "detecta Fly");

        Scenario reach = new Scenario() {
            public void fill(TickFrame f, int t) {
                PlayerSample a = sample(A, t, 0, 64, 0);
                f.players.add(a);
                f.players.add(sample(B, t, 0, 64, 4.8));
                if (t % 12 == 0) { f.swings.add(A); f.hurts.add(B); }
            }
        };
        check(run(reach, 200).breakdown.containsKey(DetectorType.REACH), "detecta Reach");

        PlayerReport fair = run(new Scenario() {
            public void fill(TickFrame f, int t) {
                f.players.add(sample(A, t, 0, 64, 0));
                f.players.add(sample(B, t, 0, 64, 2.8));
                if (t % 12 == 0) { f.swings.add(A); f.hurts.add(B); }
            }
        }, 400);
        check(fair.score == 0, "combate legítimo não pontua: " + fair.breakdown);

        PlayerReport lag = run(new Scenario() {
            public void fill(TickFrame f, int t) {
                f.stalled = true;
                f.players.add(sample(A, t, t * 0.8, 64, 0));
            }
        }, 200);
        check(lag.score == 0, "rede interrompida não acusa");

        System.out.println(failures == 0 ? "TODOS PASSARAM" : failures + " FALHA(S)");
        System.exit(failures == 0 ? 0 : 1);
    }
}
