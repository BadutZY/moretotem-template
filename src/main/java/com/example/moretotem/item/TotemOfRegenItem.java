package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import java.util.List;

/**
 * Totem of Regen - Single use totem.
 * Ketika totem pop (menyelamatkan pemain dari kematian), pemain
 * mendapatkan efek Regeneration selama 1 menit 30 detik.
 */
public class TotemOfRegenItem extends Item {

    public TotemOfRegenItem(Properties properties) {
        super(properties);
    }

    /**
     * Check if this stack is a Totem of Regen
     */
    public static boolean isTotemOfRegen(ItemStack stack) {
        return stack.getItem() instanceof TotemOfRegenItem;
    }

    /**
     * Add tooltip explaining the totem effect
     */
    public static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (!isTotemOfRegen(stack)) {
                return;
            }
            lines.add(Component.literal(""));
            lines.add(Component.literal("Totem of Regen")
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
            lines.add(Component.literal("Grants Regeneration for 1m 30s")
                    .withStyle(ChatFormatting.GRAY));
        });
    }
}