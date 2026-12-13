package com.anticheatdetector.tracking;

import java.util.UUID;

/** Snapshot de um jogador em um tick. Depois de entregue à thread de análise não é mais alterado. */
public final class PlayerSample {
    public UUID id;
    public String name;
    public int entityId, pingEstimate = -1;
    public long tick;
    /** Última posição enviada pelo servidor (pés), não a posição interpolada. */
    public double x, y, z;
    public float yaw, pitch;
    /** Flag onGround declarada nos pacotes de movimento. */
    public boolean onGround;
    public boolean groundBelow, liquidBelow, inLiquid, onLadder, inWeb, iceBelow, bouncyBelow,
            wallAdjacent, insideSolid, potion, sneaking, riding, exempt, usingBowOrFood, moved;

    public double eyeY() { return y + (sneaking ? 1.54 : 1.62); }
}
