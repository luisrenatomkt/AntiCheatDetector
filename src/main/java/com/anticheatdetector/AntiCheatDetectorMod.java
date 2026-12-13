package com.anticheatdetector;

import com.anticheatdetector.config.AcdCommand;
import com.anticheatdetector.config.ConfigManager;
import com.anticheatdetector.core.ClientController;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import org.lwjgl.input.Keyboard;
import java.io.File;

@Mod(modid = "anticheatdetector", name = "AntiCheat Detector", version = "1.0",
        clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]", acceptableRemoteVersions = "*")
public class AntiCheatDetectorMod {
    private File configFile;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        configFile = new File(event.getModConfigurationDirectory(), "anticheatdetector.json");
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ConfigManager configs = new ConfigManager(configFile);
        KeyBinding inspect = new KeyBinding("key.anticheatdetector.inspect", Keyboard.KEY_I, "AntiCheat Detector");
        ClientRegistry.registerKeyBinding(inspect);
        ClientController controller = new ClientController(configs, inspect);
        MinecraftForge.EVENT_BUS.register(controller);
        ClientCommandHandler.instance.registerCommand(new AcdCommand(configs, controller));
    }
}
