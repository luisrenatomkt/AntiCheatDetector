package com.anticheatdetector.rendering;

import com.anticheatdetector.analysis.Level;
import com.anticheatdetector.analysis.PlayerReport;
import com.anticheatdetector.config.Config;
import com.anticheatdetector.network.NetworkMonitor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import java.util.Collection;

public final class HudRenderer {
    public void render(Minecraft mc, Collection<PlayerReport> reports, Config.Hud cfg,
            NetworkMonitor network, boolean packets) {
        int[] count = new int[Level.values().length];
        PlayerReport top = null;
        for (PlayerReport r : reports) {
            count[r.level.ordinal()]++;
            if (r.score > 0 && (top == null || r.score > top.score)) top = r;
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate(cfg.x, cfg.y, 0);
        GlStateManager.scale(cfg.scale, cfg.scale, 1);
        int y = line(mc, "AntiCheat Detector: " + reports.size() + " analisados", 0xFFFFFF, 0);
        if (cfg.counts)
            for (Level l : Level.values()) y = line(mc, l.label + ": " + count[l.ordinal()], l.color, y);
        if (cfg.topSuspect && top != null) {
            y = line(mc, "Mais suspeito: " + top.name + " (" + top.score + ")", top.level.color, y);
            if (top.top() != null) y = line(mc, "Categoria: " + top.top().display, top.level.color, y);
        }
        if (cfg.status) {
            String status = !packets ? "sem pacotes (reconecte)" : network.stalled(System.currentTimeMillis())
                    ? "rede interrompida" : String.format("TPS estimado %.1f", network.tps());
            line(mc, "Sistema: " + status, 0xAAAAAA, y);
        }
        GlStateManager.popMatrix();
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    private int line(Minecraft mc, String text, int color, int y) {
        mc.fontRendererObj.drawStringWithShadow(text, 0, y, color);
        return y + 10;
    }
}
