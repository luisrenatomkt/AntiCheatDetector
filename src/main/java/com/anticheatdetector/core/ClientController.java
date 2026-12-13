package com.anticheatdetector.core;

import com.anticheatdetector.analysis.Evidence;
import com.anticheatdetector.analysis.PlayerReport;
import com.anticheatdetector.config.Config;
import com.anticheatdetector.config.ConfigManager;
import com.anticheatdetector.gui.InspectorScreen;
import com.anticheatdetector.network.NetworkMonitor;
import com.anticheatdetector.network.PacketListener;
import com.anticheatdetector.notifications.NotificationManager;
import com.anticheatdetector.rendering.HudRenderer;
import com.anticheatdetector.rendering.IndicatorRenderer;
import com.anticheatdetector.tracking.TickFrame;
import com.anticheatdetector.utils.Targeting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;

/** Liga os eventos do Forge aos módulos. */
public final class ClientController {
    private final Minecraft mc = Minecraft.getMinecraft();
    private final ConfigManager configs;
    private final KeyBinding inspectKey;
    private final AsyncAnalyzer analyzer;
    private final GameCollector collector = new GameCollector();
    private final NetworkMonitor network = new NetworkMonitor();
    private final NotificationManager notifications = new NotificationManager();
    private final IndicatorRenderer indicators = new IndicatorRenderer();
    private final HudRenderer hud = new HudRenderer();
    private volatile PacketListener listener;
    private volatile boolean resetRequested;
    private int ticks;
    private TickFrame pending;

    public ClientController(ConfigManager configs, KeyBinding inspectKey) {
        this.configs = configs;
        this.inspectKey = inspectKey;
        this.analyzer = new AsyncAnalyzer(configs.get());
    }

    @SubscribeEvent
    public void onConnect(FMLNetworkEvent.ClientConnectedToServerEvent event) {
        network.reset();
        PacketListener l = new PacketListener(network);
        try {
            event.manager.channel().pipeline().addBefore("packet_handler", "acd_listener", l);
            listener = l;
        } catch (RuntimeException e) {
            listener = null;
            System.err.println("[AntiCheatDetector] sem acesso aos pacotes: " + e);
        }
        resetRequested = true;
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event.world.isRemote) resetRequested = true;
    }

    public void reset() { resetRequested = true; }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (resetRequested) {
            resetRequested = false;
            analyzer.reset();
            collector.reset();
            notifications.clear();
            pending = null;
        }
        Config c = configs.get();
        if (mc.theWorld == null || mc.thePlayer == null || mc.getNetHandler() == null || mc.isGamePaused()) return;
        if (!c.general.enabled) {
            if (listener != null) listener.queue.clear();
            return;
        }
        try {
            // Coleta a cada tick (os eventos são instantâneos); a análise recebe todos os quadros.
            pending = collector.collect(listener, network, c);
            if (listener == null) pending.stalled = true;
            if (++ticks % c.general.analysisIntervalTicks == 0 || !pending.hurts.isEmpty()
                    || !pending.swings.isEmpty() || !pending.placements.isEmpty()) analyzer.submit(pending);
            Evidence e;
            while ((e = analyzer.pollEvidence()) != null)
                notifications.offer(e, analyzer.reports().get(e.player), c);
        } catch (RuntimeException ex) {
            System.err.println("[AntiCheatDetector] erro na coleta: " + ex);
            ex.printStackTrace();
        }
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (!inspectKey.isPressed() || !configs.get().general.inspector || mc.thePlayer == null) return;
        PlayerReport r = Targeting.lookedAt(mc, analyzer.reports(), configs.get().general.observationDistance);
        if (r == null) mc.thePlayer.addChatMessage(new ChatComponentText("[ACD] Mire em um jogador analisado."));
        else mc.displayGuiScreen(new InspectorScreen(r.id, analyzer, network));
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        Config c = configs.get();
        if (c.general.enabled && c.rendering.indicators && mc.theWorld != null && !mc.gameSettings.hideGUI)
            indicators.render(mc, analyzer.reports(), c.rendering, event.partialTicks);
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.TEXT || mc.theWorld == null) return;
        Config c = configs.get();
        if (!c.general.enabled) return;
        if (c.hud.enabled && !mc.gameSettings.showDebugInfo)
            hud.render(mc, analyzer.reports().values(), c.hud, network, listener != null);
        notifications.render(mc, event.resolution);
    }
}
