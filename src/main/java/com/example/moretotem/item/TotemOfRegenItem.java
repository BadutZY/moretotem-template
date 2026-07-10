package com.example.moretotem.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Totem of Regen - Single use totem.
 * Ketika totem pop (menyelamatkan pemain dari kematian), pemain
 * mendapatkan efek Regeneration selama 1 menit 30 detik.
 */
public class TotemOfRegenItem extends Item {

    public TotemOfRegenItem(Settings settings) {
        super(settings);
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
    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, net.minecraft.item.tooltip.TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);

        tooltip.add(Text.literal(""));
        tooltip.add(Text.literal("Totem of Regen")
                .formatted(Formatting.DARK_RED, Formatting.BOLD));
        tooltip.add(Text.literal("Grants Regeneration for 1m 30s")
                .formatted(Formatting.GRAY));
    }
}