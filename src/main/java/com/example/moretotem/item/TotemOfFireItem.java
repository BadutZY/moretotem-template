package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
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
    public static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (!isTotemOfFire(stack)) {
                return;
            }
            lines.add(Text.literal(""));
            lines.add(Text.literal("Totem of Fire")
                    .formatted(Formatting.RED, Formatting.BOLD));
            lines.add(Text.literal("Grants Fire Resistance for 1m 30s")
                    .formatted(Formatting.GRAY));
        });
    }
}