package com.example.moretotem.item;

import com.example.moretotem.MoreTotem;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ModItemGroups {

    // ============================================
    // MORE TOTEM GROUP (semua variant totem)
    // Icon: Totem of Triple Life
    // ============================================
    public static final CreativeModeTab MORE_TOTEM_GROUP = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(MoreTotem.MOD_ID, "more_totem_group"),
            FabricCreativeModeTab.builder()
                    .icon(() -> new ItemStack(Items.TOTEM_OF_UNDYING))
                    .title(Component.translatable("itemgroup.moretotem.more_totem_group"))
                    .displayItems((parameters, entries) -> {
                        entries.accept(Items.TOTEM_OF_UNDYING);
                        entries.accept(ModItems.TOTEM_OF_TRIPLE_LIFE);
                        entries.accept(ModItems.TOTEM_OF_QUINTUPLE_LIFE);
                        entries.accept(ModItems.TOTEM_OF_FIRE);
                        entries.accept(ModItems.TOTEM_OF_RESISTANCE);
                        entries.accept(ModItems.TOTEM_OF_REGEN);
                        entries.accept(ModItems.TOTEM_OF_BREATHING);
                        entries.accept(ModItems.TOTEM_OF_EXPLOSION);
                        entries.accept(ModItems.TOTEM_OF_THUNDER);
                        entries.accept(ModItems.TOTEM_OF_SHOCKWAVE);
                        entries.accept(ModItems.TOTEM_OF_HOMECOMING);
                        entries.accept(ModItems.TOTEM_OF_VOID);
                        entries.accept(ModItems.TOTEM_OF_KEEP);
                        entries.accept(ModItems.TOTEM_OF_FREEZE);
                        entries.accept(ModItems.TOTEM_OF_IMMUNITY);
                        entries.accept(ModItems.TOTEM_OF_ENDER);
                    })
                    .build());

    public static void registerItemGroups() {
        MoreTotem.LOGGER.info("Registering Item Groups for " + MoreTotem.MOD_ID);
        MoreTotem.LOGGER.info("✓ Registered More Totem Group (icon: Totem of Triple Life)");
    }
}