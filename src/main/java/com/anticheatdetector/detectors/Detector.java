package com.anticheatdetector.detectors;

import com.anticheatdetector.analysis.DetectorType;
import com.anticheatdetector.config.Config;
import com.anticheatdetector.tracking.PlayerHistory;
import com.anticheatdetector.tracking.PlayerSample;
import java.util.UUID;

/** Contrato comum. Todos os métodos rodam na thread de análise. */
public interface Detector {
    DetectorType type();
    void initialize(Config config);
    /** Chamado a cada amostra nova. */
    void onSample(DetectionContext ctx, PlayerHistory player);
    /** Golpe atribuído a um atacante. */
    void onHit(DetectionContext ctx, PlayerHistory attacker, PlayerHistory victim, boolean critical);
    /** Bloco que surgiu sob os pés de um jogador. */
    void onPlacement(DetectionContext ctx, PlayerHistory player, int[] block);
    /** false enquanto faltam dados (INCONCLUSIVE). */
    boolean hasEnoughData(UUID player);
    void forget(UUID player);
    void clear();
}
