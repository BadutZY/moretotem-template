package com.example.moretotem.item;

import com.example.moretotem.MoreTotem;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ModItemGroups {

    // ============================================
    // MORE TOTEM GROUP (semua variant totem)
    // Icon: Totem of Triple Life
    // ============================================
    public static final ItemGroup MORE_TOTEM_GROUP = Registry.register(Registries.ITEM_GROUP,
            Identifier.of(MoreTotem.MOD_ID, "more_totem_group"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(Items.TOTEM_OF_UNDYING))
                    .displayName(Text.translatable("itemgroup.moretotem.more_totem_group"))
                    .entries((displayContext, entries) -> {
                        entries.add(Items.TOTEM_OF_UNDYING);
                        entries.add(ModItems.TOTEM_OF_TRIPLE_LIFE);
                        entries.add(ModItems.TOTEM_OF_QUINTUPLE_LIFE);
                        entries.add(ModItems.TOTEM_OF_FIRE);
                        entries.add(ModItems.TOTEM_OF_RESISTANCE);
                        entries.add(ModItems.TOTEM_OF_REGEN);
                        entries.add(ModItems.TOTEM_OF_BREATHING);
                        entries.add(ModItems.TOTEM_OF_EXPLOSION);
                        entries.add(ModItems.TOTEM_OF_THUNDER);
                        entries.add(ModItems.TOTEM_OF_SHOCKWAVE);
                        entries.add(ModItems.TOTEM_OF_HOMECOMING);
                        entries.add(ModItems.TOTEM_OF_VOID);
                        entries.add(ModItems.TOTEM_OF_KEEP);
                        entries.add(ModItems.TOTEM_OF_FREEZE);
                        entries.add(ModItems.TOTEM_OF_IMMUNITY);
                        entries.add(ModItems.TOTEM_OF_ENDER);
                    })
                    .build());

    public static void registerItemGroups() {
        MoreTotem.LOGGER.info("Registering Item Groups for " + MoreTotem.MOD_ID);
        MoreTotem.LOGGER.info("✓ Registered More Totem Group (icon: Totem of Triple Life)");
    }
}