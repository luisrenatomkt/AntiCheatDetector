package com.anticheatdetector.notifications;

import com.anticheatdetector.analysis.Evidence;
import com.anticheatdetector.analysis.PlayerReport;
import com.anticheatdetector.config.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import java.util.*;

public final class NotificationManager {
    private static final class Toast {
        String title, detail;
        int color;
        long expires;
    }

    private final LinkedList<Toast> toasts = new LinkedList<Toast>();
    private final Map<UUID, Long> perPlayer = new HashMap<UUID, Long>();
    private long last;

    public void offer(Evidence e, PlayerReport r, Config c) {
        Config.Notifications n = c.notifications;
        long now = System.currentTimeMillis();
        if (!n.enabled || r == null || r.score < n.minScore || !n.categories.contains(e.type.category)) return;
        Long previous = perPlayer.get(e.player);
        if (now - last < 3000 || (previous != null && now - previous < n.cooldownSeconds * 1000L)) return;
        last = now;
        perPlayer.put(e.player, now);
        Toast t = new Toast();
        t.title = r.name + " - " + e.type.display + " (" + r.score + ", conf. " + Math.round(e.confidence * 100) + "%)";
        t.detail = e.description;
        t.color = r.level.color;
        t.expires = now + 5000;
        toasts.add(t);
        if (toasts.size() > 3) toasts.removeFirst();
        if (n.sound) Minecraft.getMinecraft().thePlayer.playSound("random.orb", 0.4f, 0.8f);
    }

    public void render(Minecraft mc, ScaledResolution res) {
        long now = System.currentTimeMillis();
        int y = 6;
        for (Iterator<Toast> it = toasts.iterator(); it.hasNext();) {
            Toast t = it.next();
            if (t.expires < now) {
                it.remove();
                continue;
            }
            int w = Math.max(mc.fontRendererObj.getStringWidth(t.title), mc.fontRendererObj.getStringWidth(t.detail)) + 10;
            int x = res.getScaledWidth() - w - 4;
            Gui.drawRect(x, y, x + w, y + 24, 0xC0000000);
            mc.fontRendererObj.drawStringWithShadow(t.title, x + 5, y + 3, t.color);
            mc.fontRendererObj.drawStringWithShadow(t.detail, x + 5, y + 14, 0xCCCCCC);
            y += 28;
        }
    }

    public void clear() {
        toasts.clear();
        perPlayer.clear();
    }
}
