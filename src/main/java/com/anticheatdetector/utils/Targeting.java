package com.anticheatdetector.utils;

import com.anticheatdetector.analysis.PlayerReport;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import java.util.Map;
import java.util.UUID;

public final class Targeting {
    private Targeting() {}

    /** Jogador analisado mais próximo sob a mira. */
    public static PlayerReport lookedAt(Minecraft mc, Map<UUID, PlayerReport> reports, double range) {
        Vec3 eye = mc.thePlayer.getPositionEyes(1f), look = mc.thePlayer.getLook(1f);
        Vec3 end = eye.addVector(look.xCoord * range, look.yCoord * range, look.zCoord * range);
        PlayerReport best = null;
        double bestDistance = Double.MAX_VALUE;
        for (EntityPlayer p : mc.theWorld.playerEntities) {
            PlayerReport r = reports.get(p.getUniqueID());
            if (p == mc.thePlayer || r == null) continue;
            MovingObjectPosition hit = p.getEntityBoundingBox().expand(0.3, 0.3, 0.3).calculateIntercept(eye, end);
            if (hit != null && eye.distanceTo(hit.hitVec) < bestDistance) {
                bestDistance = eye.distanceTo(hit.hitVec);
                best = r;
            }
        }
        return best;
    }
}
