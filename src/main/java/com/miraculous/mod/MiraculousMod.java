package com.miraculous.mod;

import com.miraculous.mod.item.ModItemGroups;
import com.miraculous.mod.item.ModItems;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MiraculousMod implements ModInitializer {
    public static final String MOD_ID = "miraculous";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModItems.registerModItems();
        ModItemGroups.registerItemGroups();
        LOGGER.info("Miraculous: Ladybug & Cat Noir v3.0 (1.21.11) initialized!");
    }
}
