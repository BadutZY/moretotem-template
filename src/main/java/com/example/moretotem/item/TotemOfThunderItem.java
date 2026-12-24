package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import java.util.List;

/**
 * Totem of Thunder - Single use totem.
 * Ketika totem pop (menyelamatkan pemain dari kematian), petir akan
 * menyambar mob-mob yang berada di sekitar pemain. Jika tidak ada mob
 * di sekitar, 3 petir akan menyambar secara acak di sekitar pemain.
 * DIPASTIKAN tidak mendamage pemain yang memakainya.
 */
public class TotemOfThunderItem extends Item {

    public TotemOfThunderItem(Properties properties) {
        super(properties);
    }

    /**
     * Check if this stack is a Totem of Thunder
     */
    public static boolean isTotemOfThunder(ItemStack stack) {
        return stack.getItem() instanceof TotemOfThunderItem;
    }

    /**
     * Add tooltip explaining the totem effect
     */
    public static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (!isTotemOfThunder(stack)) {
                return;
            }
            lines.add(Component.literal(""));
            lines.add(Component.literal("Totem of Thunder")
                    .withStyle(ChatFormatting.DARK_BLUE, ChatFormatting.BOLD));
            lines.add(Component.literal("Strikes nearby mobs with lightning")
                    .withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("Strikes 3 random bolts if no mobs are near")
                    .withStyle(ChatFormatting.GRAY));
        });
    }
}