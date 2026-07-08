package com.example.moretotem;

import com.example.moretotem.event.TotemDeathHandler;
import com.example.moretotem.item.ModItemGroups;
import com.example.moretotem.item.ModItems;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MoreTotem implements ModInitializer {
    public static final String MOD_ID = "moretotem";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("========================================");
        LOGGER.info("Initializing More Totem Mod");
        LOGGER.info("========================================");

        // Items (Totem of Triple Life, Totem of Quintuple Life, dst)
        ModItems.registerModItems();
        LOGGER.info("Registered Items");

        // Item Groups (More Totem creative tab)
        ModItemGroups.registerItemGroups();
        LOGGER.info("Registered Item Groups");

        // Totem death handler (logika anti-kematian totem)
        TotemDeathHandler.register();
        LOGGER.info("Registered Totem Death Handler");

        LOGGER.info("========================================");
        LOGGER.info("More Totem Mod Initialized!");
        LOGGER.info("========================================");
    }
}