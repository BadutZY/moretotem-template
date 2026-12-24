package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import java.util.List;

/**
 * Totem of Explosion - Single use totem.
 * Ketika totem pop (menyelamatkan pemain dari kematian), sebuah ledakan
 * seperti TNT/Creeper terjadi di sekitar posisi pemain berdiri.
 * Ledakan ini menghancurkan block & mendamage entity lain di sekitar,
 * namun DIPASTIKAN tidak mendamage atau mendorong pemain yang memakainya.
 */
public class TotemOfExplosionItem extends Item {

    public TotemOfExplosionItem(Properties properties) {
        super(properties);
    }

    /**
     * Check if this stack is a Totem of Explosion
     */
    public static boolean isTotemOfExplosion(ItemStack stack) {
        return stack.getItem() instanceof TotemOfExplosionItem;
    }

    /**
     * Add tooltip explaining the totem effect
     */

    public static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (!isTotemOfExplosion(stack)) {
                return;
            }
            lines.add(Component.literal(""));
            lines.add(Component.literal("Totem of Explosion")
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
            lines.add(Component.literal("Triggers a TNT-like explosion around you")
                    .withStyle(ChatFormatting.GRAY));
        });
    }
}