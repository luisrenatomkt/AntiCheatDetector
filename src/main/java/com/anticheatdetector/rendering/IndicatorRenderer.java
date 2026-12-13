package com.anticheatdetector.rendering;

import com.anticheatdetector.analysis.DetectorType;
import com.anticheatdetector.analysis.Level;
import com.anticheatdetector.analysis.PlayerReport;
import com.anticheatdetector.config.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Texto em billboard acima da cabeça. */
public final class IndicatorRenderer {
    private final List<String> lines = new ArrayList<String>(4);

    public void render(Minecraft mc, Map<UUID, PlayerReport> reports, Config.Rendering cfg, float pt) {
        RenderManager rm = mc.getRenderManager();
        double max = cfg.maxDistance;
        for (EntityPlayer p : mc.theWorld.playerEntities) {
            PlayerReport r = reports.get(p.getUniqueID());
            if (r == null || p == mc.thePlayer || p.isDead || p.isInvisible()
                    || mc.thePlayer.getDistanceSqToEntity(p) > max * max) continue;
            if (!cfg.showLegit && (r.level == Level.LEGIT || r.level == Level.INCONCLUSIVE)) continue;

            lines.clear();
            lines.add("[" + r.level.label + "] " + r.name);
            int n = 0;
            for (Map.Entry<DetectorType, Integer> e : r.breakdown.entrySet()) {
                if (n++ == 2) break;
                String word = e.getValue() >= 40 ? "elevada" : e.getValue() >= 20 ? "moderada" : "baixa";
                lines.add(e.getKey().display + ": suspeita " + word);
            }
            if (r.level != Level.INCONCLUSIVE) lines.add("Score: " + r.score + "/100");

            double x = p.lastTickPosX + (p.posX - p.lastTickPosX) * pt - rm.viewerPosX;
            double y = p.lastTickPosY + (p.posY - p.lastTickPosY) * pt - rm.viewerPosY + p.height + 0.75;
            double z = p.lastTickPosZ + (p.posZ - p.lastTickPosZ) * pt - rm.viewerPosZ;
            draw(mc, rm, x, y, z, cfg, r.level.color);
        }
    }

    private void draw(Minecraft mc, RenderManager rm, double x, double y, double z, Config.Rendering cfg, int color) {
        float scale = 0.025f * cfg.scale;
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y, (float) z);
        GlStateManager.rotate(-rm.playerViewY, 0, 1, 0);
        GlStateManager.rotate(mc.gameSettings.thirdPersonView == 2 ? -rm.playerViewX : rm.playerViewX, 1, 0, 0);
        GlStateManager.scale(-scale, -scale, scale);
        GlStateManager.disableLighting();
        GlStateManager.depthMask(false);
        if (cfg.throughWalls) GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);

        int line = mc.fontRendererObj.FONT_HEIGHT + 1;
        int top = -line * lines.size();
        for (int i = 0; i < lines.size(); i++) {
            String text = lines.get(i);
            int half = mc.fontRendererObj.getStringWidth(text) / 2;
            Gui.drawRect(-half - 2, top + i * line - 1, half + 2, top + (i + 1) * line - 1, 0x60000000);
            GlStateManager.enableBlend();
            mc.fontRendererObj.drawString(text, -half, top + i * line, 0xFF000000 | color);
        }

        if (cfg.throughWalls) GlStateManager.enableDepth();
        GlStateManager.depthMask(true);
        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.popMatrix();
    }
}
