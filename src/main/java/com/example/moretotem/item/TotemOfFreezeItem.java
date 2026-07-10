package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Totem of Freeze - Single use totem.
 * Ketika totem pop (menyelamatkan pemain dari kematian), semua mob dalam
 * radius 5 block di sekeliling pemain (360 derajat) akan benar-benar
 * "freeze" (tidak bisa bergerak sama sekali) selama 10 detik, lengkap
 * dengan efek visual balok es yang menyelimuti seluruh tubuh mob tersebut.
 */
public class TotemOfFreezeItem extends Item {

    public TotemOfFreezeItem(Settings settings) {
        super(settings);
    }

    /**
     * Check if this stack is a Totem of Freeze
     */
    public static boolean isTotemOfFreeze(ItemStack stack) {
        return stack.getItem() instanceof TotemOfFreezeItem;
    }

    /**
     * Add tooltip explaining the totem effect
     */
    public static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (!isTotemOfFreeze(stack)) {
                return;
            }
            lines.add(Text.literal(""));
            lines.add(Text.literal("Totem of Freeze")
                    .formatted(Formatting.DARK_AQUA, Formatting.BOLD));
            lines.add(Text.literal("Freezes nearby mobs (5 block radius)")
                    .formatted(Formatting.GRAY));
            lines.add(Text.literal("solid for 10 seconds")
                    .formatted(Formatting.GRAY));
        });
    }
}