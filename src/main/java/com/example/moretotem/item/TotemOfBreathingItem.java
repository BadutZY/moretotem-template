package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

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

    public TotemOfBreathingItem(Properties properties) {
        super(properties);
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
            lines.add(Component.literal(""));
            lines.add(Component.literal("Totem of Breathing")
                    .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
            lines.add(Component.literal("Grants Water Breathing for 1m 30s")
                    .withStyle(ChatFormatting.GRAY));
        });
    }
}