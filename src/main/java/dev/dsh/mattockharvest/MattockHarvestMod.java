package dev.dsh.mattockharvest;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(MattockHarvestMod.MOD_ID)
public class MattockHarvestMod {
    public static final String MOD_ID = "mattock_harvest";
    public static final Logger LOGGER = LogManager.getLogger("MattockHarvest");

    public MattockHarvestMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, MattockHarvestConfig.SPEC, "mattock_harvest-common.toml");
        MinecraftForge.EVENT_BUS.register(new HarvestDropMagnet());
        LOGGER.info("[MattockHarvest] Loaded Tinkers' Construct Mattock tiered Quark hoe-harvesting & drop magnet integration.");
    }
}
