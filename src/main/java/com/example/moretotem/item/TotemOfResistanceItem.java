package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import java.util.List;

/**
 * Totem of Resistance - Single use totem.
 * Ketika totem pop (menyelamatkan pemain dari kematian), pemain
 * mendapatkan efek Resistance selama 30 detik.
 */
public class TotemOfResistanceItem extends Item {

    public TotemOfResistanceItem(Properties properties) {
        super(properties);
    }

    /**
     * Check if this stack is a Totem of Resistance
     */
    public static boolean isTotemOfResistance(ItemStack stack) {
        return stack.getItem() instanceof TotemOfResistanceItem;
    }

    /**
     * Add tooltip explaining the totem effect
     */
    public static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (!isTotemOfResistance(stack)) {
                return;
            }
            lines.add(Component.literal(""));
            lines.add(Component.literal("Totem of Resistance")
                    .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.BOLD));
            lines.add(Component.literal("Grants Resistance for 1m 30s")
                    .withStyle(ChatFormatting.GRAY));
        });
    }
}