package com.anticheatdetector.core;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.config.Config;
import com.anticheatdetector.tracking.TickFrame;
import java.util.*;
import java.util.concurrent.*;

/** Executa o motor em uma thread própria, com fila limitada. */
public final class AsyncAnalyzer {
    private final AnalysisEngine engine;
    private final ThreadPoolExecutor worker;
    private final ConcurrentLinkedQueue<Evidence> fresh = new ConcurrentLinkedQueue<Evidence>();
    private volatile Map<UUID, PlayerReport> reports = Collections.emptyMap();
    private volatile int generation;

    public AsyncAnalyzer(Config config) {
        engine = new AnalysisEngine(config);
        worker = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new ArrayBlockingQueue<Runnable>(40),
                new ThreadFactory() {
                    public Thread newThread(Runnable r) {
                        Thread t = new Thread(r, "ACD-analysis");
                        t.setDaemon(true);
                        t.setPriority(Thread.NORM_PRIORITY - 1);
                        return t;
                    }
                }, new ThreadPoolExecutor.DiscardOldestPolicy());
    }

    public void submit(final TickFrame frame) {
        final int gen = generation;
        worker.execute(new Runnable() {
            public void run() {
                if (gen != generation) return;
                try {
                    AnalysisEngine.Result r = engine.process(frame);
                    if (gen != generation) return;
                    reports = r.reports;
                    fresh.addAll(r.fresh);
                } catch (RuntimeException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public Map<UUID, PlayerReport> reports() { return reports; }

    public Evidence pollEvidence() { return fresh.poll(); }

    public void reset() {
        generation++;
        worker.getQueue().clear();
        reports = Collections.emptyMap();
        fresh.clear();
        worker.execute(new Runnable() {
            public void run() {
                engine.reset();
                reports = Collections.emptyMap();
                fresh.clear();
            }
        });
    }
}
