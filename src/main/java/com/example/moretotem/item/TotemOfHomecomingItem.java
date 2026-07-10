package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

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

    public TotemOfHomecomingItem(Settings settings) {
        super(settings);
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
            lines.add(Text.literal(""));
            lines.add(Text.literal("Totem of Homecoming")
                    .formatted(Formatting.AQUA, Formatting.BOLD));
            lines.add(Text.literal("Teleport to the last spawn point")
                    .formatted(Formatting.GRAY));
        });
    }
}