package com.example.moretotem.item;

import com.example.moretotem.MoreTotem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public class ModItems {

    private static ResourceKey<Item> createRegistryKey(String name) {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MoreTotem.MOD_ID, name));
    }

    private static <T extends Item> T registerItem(String name, T item) {
        return Registry.register(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(MoreTotem.MOD_ID, name), item);
    }

    // ============================================
    // TOTEMS OF UNDYING (MORE TOTEM VARIANTS)
    // ============================================

    /**
     * Totem of Triple Life (dahulu bernama "Emerald Totem") - 3 nyawa
     */
    public static final Item TOTEM_OF_TRIPLE_LIFE = registerItem("totem_of_triple_life",
            new TotemOfTripleLifeItem(new Item.Properties()
                    .setId(createRegistryKey("totem_of_triple_life"))
                    .stacksTo(1)
                    .fireResistant()));

    /**
     * Totem of Quintuple Life (dahulu bernama "Ruby Totem") - 5 nyawa
     */
    public static final Item TOTEM_OF_QUINTUPLE_LIFE = registerItem("totem_of_quintuple_life",
            new TotemOfQuintupleLifeItem(new Item.Properties()
                    .setId(createRegistryKey("totem_of_quintuple_life"))
                    .stacksTo(1)
                    .fireResistant()));

    /**
     * Totem of Fire - Memberi efek Fire Resistance 30 detik saat pop
     */
    public static final Item TOTEM_OF_FIRE = registerItem("totem_of_fire",
            new TotemOfFireItem(new Item.Properties()
                    .setId(createRegistryKey("totem_of_fire"))
                    .stacksTo(1)
                    .fireResistant()));

    /**
     * Totem of Resistance - Memberi efek Resistance 30 detik saat pop
     */
    public static final Item TOTEM_OF_RESISTANCE = registerItem("totem_of_resistance",
            new TotemOfResistanceItem(new Item.Properties()
                    .setId(createRegistryKey("totem_of_resistance"))
                    .stacksTo(1)
                    .fireResistant()));

    /**
     * Totem of Explosion - Memicu ledakan seperti TNT saat pop, tanpa mendamage pemain
     */
    public static final Item TOTEM_OF_EXPLOSION = registerItem("totem_of_explosion",
            new TotemOfExplosionItem(new Item.Properties()
                    .setId(createRegistryKey("totem_of_explosion"))
                    .stacksTo(1)
                    .fireResistant()));

    /**
     * Totem of Thunder - Menyambar mob di sekitar pemain dengan petir saat pop, tanpa mendamage pemain
     */
    public static final Item TOTEM_OF_THUNDER = registerItem("totem_of_thunder",
            new TotemOfThunderItem(new Item.Properties()
                    .setId(createRegistryKey("totem_of_thunder"))
                    .stacksTo(1)
                    .fireResistant()));

    /**
     * Totem of Shockwave - Mendorong semua entity 360 derajat di sekitar pemain saat pop
     */
    public static final Item TOTEM_OF_SHOCKWAVE = registerItem("totem_of_shockwave",
            new TotemOfShockwaveItem(new Item.Properties()
                    .setId(createRegistryKey("totem_of_shockwave"))
                    .stacksTo(1)
                    .fireResistant()));

    /**
     * Totem of Homecoming - Saat pop, pemain langsung diteleportasikan ke titik
     * respawn/tidur terakhirnya. Maks stack 1 (sekali pakai per totem).
     */
    public static final Item TOTEM_OF_HOMECOMING = registerItem("totem_of_homecoming",
            new TotemOfHomecomingItem(new Item.Properties()
                    .setId(createRegistryKey("totem_of_homecoming"))
                    .stacksTo(1)
                    .fireResistant()));

    /**
     * Totem of the Void - Jika mati karena jatuh ke Void, teleport ke pijakan
     * terakhir sebelum jatuh. Jika sebab lain, bekerja seperti totem biasa.
     */
    public static final Item TOTEM_OF_VOID = registerItem("totem_of_void",
            new TotemOfVoidItem(new Item.Properties()
                    .setId(createRegistryKey("totem_of_void"))
                    .stacksTo(1)
                    .fireResistant()));

    /**
     * Totem of Keep - Saat pop, mengaktifkan status "Inventory Keep" satu kali
     * untuk kematian berikutnya (inventory tidak akan drop sekali saja).
     */
    public static final Item TOTEM_OF_KEEP = registerItem("totem_of_keep",
            new TotemOfKeepItem(new Item.Properties()
                    .setId(createRegistryKey("totem_of_keep"))
                    .stacksTo(1)
                    .fireResistant()));

    /**
     * Totem of Regen - Memberi efek Regeneration selama 1 menit 30 detik saat pop
     */
    public static final Item TOTEM_OF_REGEN = registerItem("totem_of_regen",
            new TotemOfRegenItem(new Item.Properties()
                    .setId(createRegistryKey("totem_of_regen"))
                    .stacksTo(1)
                    .fireResistant()));

    /**
     * Totem of Breathing - Memberi efek Water Breathing selama 1 menit 30 detik saat pop
     */
    public static final Item TOTEM_OF_BREATHING = registerItem("totem_of_breathing",
            new TotemOfBreathingItem(new Item.Properties()
                    .setId(createRegistryKey("totem_of_breathing"))
                    .stacksTo(1)
                    .fireResistant()));

    /**
     * Totem of Freeze - Saat pop, membekukan semua mob dalam radius 5 block
     * di sekeliling pemain (360 derajat) selama 10 detik, lengkap dengan
     * balok es yang menyelimuti seluruh tubuh mob tersebut.
     */
    public static final Item TOTEM_OF_FREEZE = registerItem("totem_of_freeze",
            new TotemOfFreezeItem(new Item.Properties()
                    .setId(createRegistryKey("totem_of_freeze"))
                    .stacksTo(1)
                    .fireResistant()));

    /**
     * Totem of Immunity - Saat pop, semua status effect negative (harmful)
     * yang sedang menempel pada pemain langsung dihilangkan seluruhnya.
     * Status effect positive/beneficial tidak ikut terhapus. Jika pemain
     * tidak punya effect negative sama sekali, totem tetap pop seperti biasa.
     */
    public static final Item TOTEM_OF_IMMUNITY = registerItem("totem_of_immunity",
            new TotemOfImmunityItem(new Item.Properties()
                    .setId(createRegistryKey("totem_of_immunity"))
                    .stacksTo(1)
                    .fireResistant()));

    /**
     * Totem of Ender - Saat pop, semua Enderman yang sedang marah/menyerang
     * di sekitar pemain langsung menjadi netral kembali. Enderman akan marah
     * lagi seperti biasa jika diserang atau ditatap matanya.
     */
    public static final Item TOTEM_OF_ENDER = registerItem("totem_of_ender",
            new TotemOfEnderItem(new Item.Properties()
                    .setId(createRegistryKey("totem_of_ender"))
                    .stacksTo(1)
                    .fireResistant()));

    public static void registerModItems() {
        MoreTotem.LOGGER.info("Registering Mod Items for " + MoreTotem.MOD_ID);

        MoreTotem.LOGGER.info("✓ Successfully registered Totem of Triple Life (3 uses)");
        MoreTotem.LOGGER.info("✓ Successfully registered Totem of Quintuple Life (5 uses)");
        MoreTotem.LOGGER.info("✓ Successfully registered Totem of Fire (Fire Resistance 30s)");
        MoreTotem.LOGGER.info("✓ Successfully registered Totem of Resistance (Resistance 30s)");
        MoreTotem.LOGGER.info("✓ Successfully registered Totem of Explosion (TNT-like explosion)");
        MoreTotem.LOGGER.info("✓ Successfully registered Totem of Thunder (Lightning strikes)");
        MoreTotem.LOGGER.info("✓ Successfully registered Totem of Shockwave (360° knockback)");
        MoreTotem.LOGGER.info("✓ Successfully registered Totem of Homecoming (teleport to last respawn point)");
        MoreTotem.LOGGER.info("✓ Successfully registered Totem of the Void (Void fall-back teleport)");
        MoreTotem.LOGGER.info("✓ Successfully registered Totem of Keep (one-time Inventory Keep)");
        MoreTotem.LOGGER.info("✓ Successfully registered Totem of Regen (Regeneration 1m 30s)");
        MoreTotem.LOGGER.info("✓ Successfully registered Totem of Breathing (Water Breathing 1m 30s)");
        MoreTotem.LOGGER.info("✓ Successfully registered Totem of Freeze (Freeze nearby mobs 5-block radius, 10s)");
        MoreTotem.LOGGER.info("✓ Successfully registered Totem of Immunity (Cure all negative effects on pop)");
        MoreTotem.LOGGER.info("✓ Successfully registered Totem of Ender (Calms nearby angry Endermen on pop)");
    }
}