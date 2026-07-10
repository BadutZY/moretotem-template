package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Totem of Immunity - Single use totem.
 * Ketika totem pop (menyelamatkan pemain dari kematian), SEMUA status
 * effect negative (harmful) yang sedang menempel pada pemain langsung
 * dihilangkan seluruhnya (poison, wither, weakness, slowness, blindness,
 * nausea, hunger, mining fatigue, dll - semua effect negative bawaan
 * Minecraft). Status effect yang positive/beneficial (misalnya speed,
 * strength, night vision, dll) TIDAK ikut dihapus.
 *
 * Jika pemain tidak sedang terkena effect negative apapun saat totem
 * pop, totem tetap pop seperti biasa (revive) tanpa ada tambahan apapun.
 */
public class TotemOfImmunityItem extends Item {

    public TotemOfImmunityItem(Settings settings) {
        super(settings);
    }

    /**
     * Check if this stack is a Totem of Immunity
     */
    public static boolean isTotemOfImmunity(ItemStack stack) {
        return stack.getItem() instanceof TotemOfImmunityItem;
    }

    /**
     * Add tooltip explaining the totem effect
     */
    public static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (!isTotemOfImmunity(stack)) {
                return;
            }
            lines.add(Text.literal(""));
            lines.add(Text.literal("Totem of Immunity")
                    .formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD));
            lines.add(Text.literal("Removes all negative effects")
                    .formatted(Formatting.GRAY));
        });
    }
}