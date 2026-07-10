package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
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
    public static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (!isTotemOfRegen(stack)) {
                return;
            }
            lines.add(Text.literal(""));
            lines.add(Text.literal("Totem of Regen")
                    .formatted(Formatting.DARK_RED, Formatting.BOLD));
            lines.add(Text.literal("Grants Regeneration for 1m 30s")
                    .formatted(Formatting.GRAY));
        });
    }
}