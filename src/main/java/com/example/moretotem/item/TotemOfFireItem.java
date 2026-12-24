package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import java.util.List;

/**
 * Totem of Fire - Single use totem.
 * Ketika totem pop (menyelamatkan pemain dari kematian), pemain
 * mendapatkan efek Fire Resistance selama 30 detik.
 */
public class TotemOfFireItem extends Item {

    public TotemOfFireItem(Properties properties) {
        super(properties);
    }

    /**
     * Check if this stack is a Totem of Fire
     */
    public static boolean isTotemOfFire(ItemStack stack) {
        return stack.getItem() instanceof TotemOfFireItem;
    }

    /**
     * Add tooltip explaining the totem effect
     */
    public static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (!isTotemOfFire(stack)) {
                return;
            }
            lines.add(Component.literal(""));
            lines.add(Component.literal("Totem of Fire")
                    .withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
            lines.add(Component.literal("Grants Fire Resistance for 1m 30s")
                    .withStyle(ChatFormatting.GRAY));
        });
    }
}