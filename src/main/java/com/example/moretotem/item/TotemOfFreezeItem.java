package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import java.util.List;

/**
 * Totem of Freeze - Single use totem.
 * Ketika totem pop (menyelamatkan pemain dari kematian), semua mob dalam
 * radius 5 block di sekeliling pemain (360 derajat) akan benar-benar
 * "freeze" (tidak bisa bergerak sama sekali) selama 10 detik, lengkap
 * dengan efek visual balok es yang menyelimuti seluruh tubuh mob tersebut.
 */
public class TotemOfFreezeItem extends Item {

    public TotemOfFreezeItem(Properties properties) {
        super(properties);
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
            lines.add(Component.literal(""));
            lines.add(Component.literal("Totem of Freeze")
                    .withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.BOLD));
            lines.add(Component.literal("Freezes nearby mobs (5 block radius)")
                    .withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("solid for 10 seconds")
                    .withStyle(ChatFormatting.GRAY));
        });
    }
}