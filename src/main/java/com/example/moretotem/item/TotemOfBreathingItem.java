package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * Totem of Breathing - Single use totem.
 * Ketika totem pop (menyelamatkan pemain dari kematian), pemain
 * mendapatkan efek Water Breathing selama 1 menit 30 detik.
 *
 * Catatan (1.21.5+): Item#appendTooltip sudah dihapus dari kelas Item,
 * jadi tooltip didaftarkan lewat ItemTooltipCallback (Fabric API, package
 * net.fabricmc.fabric.api.client.item.v1) di method registerTooltip() di bawah.
 *
 * PENTING: ItemTooltipCallback adalah class CLIENT-ONLY. Panggil
 * TotemOfBreathingItem.registerTooltip() dari kelas yang implements
 * ClientModInitializer, BUKAN dari ModInitializer biasa, contoh:
 *
 * public class MoreTotemClient implements ClientModInitializer {
 *     @Override
 *     public void onInitializeClient() {
 *         TotemOfBreathingItem.registerTooltip();
 *     }
 * }
 */
public class TotemOfBreathingItem extends Item {

    public TotemOfBreathingItem(Settings settings) {
        super(settings);
    }

    /**
     * Check if this stack is a Totem of Breathing
     */
    public static boolean isTotemOfBreathing(ItemStack stack) {
        return stack.getItem() instanceof TotemOfBreathingItem;
    }

    /**
     * Daftarkan tooltip custom untuk totem ini.
     * Panggil sekali saja di onInitializeClient() dari ClientModInitializer.
     */
    public static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (!isTotemOfBreathing(stack)) {
                return;
            }
            lines.add(Text.literal(""));
            lines.add(Text.literal("Totem of Breathing")
                    .formatted(Formatting.AQUA, Formatting.BOLD));
            lines.add(Text.literal("Grants Water Breathing for 1m 30s")
                    .formatted(Formatting.GRAY));
        });
    }
}