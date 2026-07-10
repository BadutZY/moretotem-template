package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Totem of Keep - Saat totem ini pop, ia mencegah kematian seperti totem biasa,
 * DAN sekaligus mengaktifkan status "Inventory Keep" untuk pemain tersebut.
 * Status ini hanya berlaku SATU KALI kematian berikutnya: jika pemain mati lagi
 * setelah totem ini pop, inventory-nya TIDAK akan drop (seperti gamerule
 * keepInventory, tapi khusus pemain itu saja dan cuma sekali). Setelah dipakai
 * sekali (baik kematian itu dicegah totem lain maupun tidak), status Inventory
 * Keep langsung habis. Untuk mengaktifkannya lagi, pemain harus mem-pop Totem
 * of Keep yang lain.
 *
 * Maksimal stack hanya 1 (sekali pakai per totem, tidak bisa ditumpuk).
 */
public class TotemOfKeepItem extends Item {

    public TotemOfKeepItem(Settings settings) {
        super(settings);
    }

    /**
     * Check if this stack is a Totem of Keep
     */
    public static boolean isTotemOfKeep(ItemStack stack) {
        return stack.getItem() instanceof TotemOfKeepItem;
    }

    /**
     * Tooltip penjelasan cara kerja Totem of Keep
     */
    public static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (!isTotemOfKeep(stack)) {
                return;
            }
            lines.add(Text.literal(""));
            lines.add(Text.literal("Totem of Keep")
                    .formatted(Formatting.GOLD, Formatting.BOLD));
            lines.add(Text.literal("When the Totem pop,")
                    .formatted(Formatting.GRAY));
            lines.add(Text.literal("it activates Keep Inventory for the next death,")
                    .formatted(Formatting.GRAY));
            lines.add(Text.literal("after that, it returns to normal.")
                    .formatted(Formatting.GRAY));
        });
    }
}