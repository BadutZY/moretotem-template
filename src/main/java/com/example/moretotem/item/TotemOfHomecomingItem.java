package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import java.util.List;

/**
 * Totem of Homecoming - Totem yang menteleportasikan pemain pulang.
 * Saat totem ini pop (mencegah kematian), pemain akan langsung diteleportasikan
 * ke titik spawn/respawn terakhirnya (tempat tidur/respawn anchor terakhir yang
 * dipakai). Jika pemain belum pernah mengatur titik respawn (atau titik itu
 * sudah tidak valid lagi, misalnya bed/anchor-nya sudah hancur), pemain akan
 * diteleportasikan ke world spawn sebagai fallback.
 *
 * Maksimal stack hanya 1 (sekali pakai per totem, tidak bisa ditumpuk).
 */
public class TotemOfHomecomingItem extends Item {

    public TotemOfHomecomingItem(Properties properties) {
        super(properties);
    }

    /**
     * Check if this stack is a Totem of Homecoming
     */
    public static boolean isTotemOfHomecoming(ItemStack stack) {
        return stack.getItem() instanceof TotemOfHomecomingItem;
    }

    /**
     * Tooltip penjelasan cara kerja Totem of Homecoming
     */
    public static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (!isTotemOfHomecoming(stack)) {
                return;
            }
            lines.add(Component.literal(""));
            lines.add(Component.literal("Totem of Homecoming")
                    .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
            lines.add(Component.literal("Teleport to the last spawn point")
                    .withStyle(ChatFormatting.GRAY));
        });
    }
}