package com.autoblockhit;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;

@Mod(modid = AutoBlockHitMod.MODID, name = AutoBlockHitMod.NAME, version = AutoBlockHitMod.VERSION, clientSideOnly = true)
public class AutoBlockHitMod {
    public static final String MODID = "autoblockhit";
    public static final String NAME = "AutoBlockHit";
    public static final String VERSION = "1.0.0";

    public static final Logger LOGGER = LogManager.getLogger(MODID);

    @Mod.Instance(MODID)
    public static AutoBlockHitMod instance;

    private AutoBlockHitConfig config;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        File configDir = new File(event.getModConfigurationDirectory(), MODID);
        if (!configDir.exists()) {
            configDir.mkdirs();
        }
        config = new AutoBlockHitConfig(configDir);
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(AutoBlockHitHandler.INSTANCE);
        LOGGER.info("AutoBlockHit loaded");
    }

    public AutoBlockHitConfig getConfig() {
        return config;
    }
}
