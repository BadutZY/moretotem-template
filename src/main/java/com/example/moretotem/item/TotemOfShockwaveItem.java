package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import java.util.List;

/**
 * Totem of Shockwave - Single use totem.
 * Ketika totem pop (menyelamatkan pemain dari kematian), sebuah gelombang
 * kejut (shockwave) langsung muncul di 360 derajat sekeliling pemain,
 * mendorong semua entity di sekitarnya beberapa block.
 * Berlaku selalu, tidak peduli ada mob di sekitar atau tidak.
 * DIPASTIKAN tidak mendorong/mendamage pemain yang memakainya.
 */
public class TotemOfShockwaveItem extends Item {

    public TotemOfShockwaveItem(Properties properties) {
        super(properties);
    }

    /**
     * Check if this stack is a Totem of Shockwave
     */
    public static boolean isTotemOfShockwave(ItemStack stack) {
        return stack.getItem() instanceof TotemOfShockwaveItem;
    }

    /**
     * Add tooltip explaining the totem effect
     */
    public static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (!isTotemOfShockwave(stack)) {
                return;
            }
            lines.add(Component.literal(""));
            lines.add(Component.literal("Totem of Shockwave")
                    .withStyle(ChatFormatting.BLUE, ChatFormatting.BOLD));
            lines.add(Component.literal("Sends out a 360° shockwave around player")
                    .withStyle(ChatFormatting.GRAY));
        });
    }
}