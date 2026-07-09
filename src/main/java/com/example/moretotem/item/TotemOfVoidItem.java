package com.example.moretotem.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Totem of the Void - Single use.
 * Jika pemain mati karena jatuh ke Void (di Overworld maupun The End),
 * totem ini akan mencegah kematian dan men-teleport pemain kembali ke
 * block terakhir yang ia injak sebelum jatuh ke Void.
 * Jika totem ini pop karena sebab lain (bukan Void), maka totem
 * bekerja seperti totem biasa (revive di tempat, tanpa teleport khusus).
 */
public class TotemOfVoidItem extends Item {

    public TotemOfVoidItem(Settings settings) {
        super(settings);
    }

    /**
     * Check if this stack is a Totem of the Void
     */
    public static boolean isTotemOfVoid(ItemStack stack) {
        return stack.getItem() instanceof TotemOfVoidItem;
    }

    /**
     * Tooltip penjelasan cara kerja Totem of the Void
     */
    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, net.minecraft.item.tooltip.TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);

        tooltip.add(Text.literal(""));
        tooltip.add(Text.literal("Totem of the Void")
                .formatted(Formatting.DARK_PURPLE, Formatting.BOLD));
        tooltip.add(Text.literal("If it falls into a void,")
                .formatted(Formatting.GRAY));
        tooltip.add(Text.literal("it will teleport to the last block you stepped on")
                .formatted(Formatting.GRAY));
    }
}