package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Totem of Resistance - Single use totem.
 * Ketika totem pop (menyelamatkan pemain dari kematian), pemain
 * mendapatkan efek Resistance selama 30 detik.
 */
public class TotemOfResistanceItem extends Item {

    public TotemOfResistanceItem(Settings settings) {
        super(settings);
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
            lines.add(Text.literal(""));
            lines.add(Text.literal("Totem of Resistance")
                    .formatted(Formatting.DARK_GRAY, Formatting.BOLD));
            lines.add(Text.literal("Grants Resistance for 1m 30s")
                    .formatted(Formatting.GRAY));
        });
    }
}