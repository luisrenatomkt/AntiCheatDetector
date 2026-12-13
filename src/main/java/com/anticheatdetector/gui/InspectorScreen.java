package com.anticheatdetector.gui;

import com.anticheatdetector.analysis.DetectorType;
import com.anticheatdetector.analysis.Evidence;
import com.anticheatdetector.analysis.PlayerReport;
import com.anticheatdetector.core.AsyncAnalyzer;
import com.anticheatdetector.network.NetworkMonitor;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Mouse;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

/** Painel rolável de detalhes. ESC fecha (comportamento padrão de GuiScreen). */
public final class InspectorScreen extends GuiScreen {
    private final UUID id;
    private final AsyncAnalyzer analyzer;
    private final NetworkMonitor network;
    private final List<String> lines = new ArrayList<String>();
    private int scroll;
    private PlayerReport shown;

    public InspectorScreen(UUID id, AsyncAnalyzer analyzer, NetworkMonitor network) {
        this.id = id; this.analyzer = analyzer; this.network = network;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        int w = Math.min(360, width - 20), left = (width - w) / 2, top = 15, bottom = height - 15;
        drawRect(left, top, left + w, bottom, 0xD0101010);
        PlayerReport r = analyzer.reports().get(id);
        if (r != null && r != shown) rebuild(shown = r, w - 16);
        int visible = Math.max(1, (bottom - top - 12) / 10);
        scroll = Math.max(0, Math.min(scroll, lines.size() - visible));
        for (int i = 0; i < visible && scroll + i < lines.size(); i++)
            fontRendererObj.drawStringWithShadow(lines.get(scroll + i), left + 8, top + 6 + i * 10, 0xE0E0E0);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @SuppressWarnings("unchecked")
    private void rebuild(PlayerReport r, int w) {
        lines.clear();
        add("§l" + r.name, w);
        add("UUID: " + r.id, w);
        add("Pontuação: " + r.score + "/100  -  " + r.level.label, w);
        add("Confiança da análise: " + Math.round(r.confidence * 100) + "%", w);
        add("Tempo de observação: " + r.observedSeconds + " s", w);
        add("Ping estimado: " + r.pingEstimate + " ms | TPS estimado: " + String.format("%.1f", network.tps()), w);
        add("Suspeita indica padrão anormal, não prova de cheat.", w);
        add("", w);
        add("§eDetectores com anomalias", w);
        for (Map.Entry<DetectorType, Integer> e : r.breakdown.entrySet())
            add(e.getKey().display + ": " + e.getValue(), w);
        add("", w);
        add("§eEvidências recentes", w);
        SimpleDateFormat time = new SimpleDateFormat("HH:mm:ss");
        for (Evidence e : r.history) {
            add("[" + time.format(new Date(e.timeMillis)) + "] " + e.type.display + " (" + e.strength() + ", conf. "
                    + Math.round(e.confidence * 100) + "%)", w);
            add("  " + e.description + ": " + e.data, w);
            add("  §7" + e.context, w);
            add("  §7Possível explicação: " + e.legitimate, w);
        }
        add("", w);
        add("§eINCONCLUSIVE (poucos dados)", w);
        StringBuilder sb = new StringBuilder();
        for (DetectorType t : r.inconclusive) sb.append(t.display).append(", ");
        add(sb.toString(), w);
        add("", w);
        add("§eNOT_OBSERVABLE pelo cliente", w);
        for (DetectorType t : DetectorType.values())
            if (!t.observable) add(t.display + ": §7" + t.limitation, w);
    }

    @SuppressWarnings("unchecked")
    private void add(String text, int w) {
        if (text.isEmpty()) lines.add("");
        else lines.addAll(fontRendererObj.listFormattedStringToWidth(text, w));
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) scroll -= Integer.signum(wheel) * 3;
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
