package com.anticheatdetector.config;

import com.anticheatdetector.analysis.DetectorType;
import com.anticheatdetector.core.ClientController;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import java.util.Locale;

/** /acd: comando apenas do cliente. */
public final class AcdCommand extends CommandBase {
    private final ConfigManager configs;
    private final ClientController controller;

    public AcdCommand(ConfigManager configs, ClientController controller) {
        this.configs = configs;
        this.controller = controller;
    }

    @Override public String getCommandName() { return "acd"; }
    @Override public String getCommandUsage(ICommandSender s) {
        return "/acd set <secao.opcao> <valor> | toggle <detector> | limits | reload | reset";
    }
    @Override public int getRequiredPermissionLevel() { return 0; }
    @Override public boolean canCommandSenderUseCommand(ICommandSender s) { return true; }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        String action = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
        try {
            if (action.equals("set") && args.length == 3) {
                configs.set(args[1], args[2]);
                say(sender, args[1] + " = " + args[2]);
            } else if (action.equals("toggle") && args.length == 2) {
                DetectorType t = DetectorType.valueOf(args[1].toUpperCase(Locale.ROOT));
                java.util.Set<DetectorType> off = java.util.EnumSet.noneOf(DetectorType.class);
                off.addAll(configs.get().disabledDetectors);
                boolean enable = off.remove(t);
                if (!enable) off.add(t);
                StringBuilder json = new StringBuilder("[");
                for (DetectorType d : off) json.append(json.length() > 1 ? "," : "").append('"').append(d.name()).append('"');
                configs.set("disabledDetectors", json.append(']').toString());
                say(sender, t.display + (enable ? " ativado" : " desativado"));
            } else if (action.equals("limits")) {
                for (DetectorType t : DetectorType.values())
                    say(sender, t.display + (t.observable ? ": " : " [NOT_OBSERVABLE]: ") + t.limitation);
            } else if (action.equals("reload")) {
                configs.load();
                say(sender, "Configuração recarregada.");
            } else if (action.equals("reset")) {
                controller.reset();
                say(sender, "Histórico apagado.");
            } else {
                say(sender, getCommandUsage(sender));
            }
        } catch (RuntimeException e) {
            say(sender, "Erro: " + e.getMessage());
        }
    }

    private void say(ICommandSender s, String text) {
        s.addChatMessage(new ChatComponentText("[ACD] " + text));
    }
}
