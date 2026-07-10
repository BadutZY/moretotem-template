package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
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
    public static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (!isTotemOfVoid(stack)) {
                return;
            }
            lines.add(Text.literal(""));
            lines.add(Text.literal("Totem of the Void")
                    .formatted(Formatting.DARK_PURPLE, Formatting.BOLD));
            lines.add(Text.literal("If it falls into a void,")
                    .formatted(Formatting.GRAY));
            lines.add(Text.literal("it will teleport to the last block you stepped on")
                    .formatted(Formatting.GRAY));
        });
    }
}