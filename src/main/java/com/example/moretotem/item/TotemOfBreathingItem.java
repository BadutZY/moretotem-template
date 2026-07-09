package com.example.moretotem.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Totem of Breathing - Single use totem.
 * Ketika totem pop (menyelamatkan pemain dari kematian), pemain
 * mendapatkan efek Water Breathing selama 1 menit 30 detik.
 */
public class TotemOfBreathingItem extends Item {

    public TotemOfBreathingItem(Settings settings) {
        super(settings);
    }

    /**
     * Check if this stack is a Totem of Breathing
     */
    public static boolean isTotemOfBreathing(ItemStack stack) {
        return stack.getItem() instanceof TotemOfBreathingItem;
    }

    /**
     * Add tooltip explaining the totem effect
     */
    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, net.minecraft.item.tooltip.TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);

        tooltip.add(Text.literal(""));
        tooltip.add(Text.literal("Totem of Breathing")
                .formatted(Formatting.AQUA, Formatting.BOLD));
        tooltip.add(Text.literal("Grants Water Breathing for 1m 30s")
                .formatted(Formatting.GRAY));
    }
}