package com.example.moretotem.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Totem of Fire - Single use totem.
 * Ketika totem pop (menyelamatkan pemain dari kematian), pemain
 * mendapatkan efek Fire Resistance selama 30 detik.
 */
public class TotemOfFireItem extends Item {

    public TotemOfFireItem(Settings settings) {
        super(settings);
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
    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, net.minecraft.item.tooltip.TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);

        tooltip.add(Text.literal(""));
        tooltip.add(Text.literal("Totem of Fire")
                .formatted(Formatting.RED, Formatting.BOLD));
        tooltip.add(Text.literal("Grants Fire Resistance for 1m 30s")
                .formatted(Formatting.GRAY));
    }
}