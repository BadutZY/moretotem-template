package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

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

    public TotemOfVoidItem(Properties properties) {
        super(properties);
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
            lines.add(Component.literal(""));
            lines.add(Component.literal("Totem of the Void")
                    .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD));
            lines.add(Component.literal("If it falls into a void,")
                    .withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("it will teleport to the last block you stepped on")
                    .withStyle(ChatFormatting.GRAY));
        });
    }
}