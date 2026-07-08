package com.example.moretotem.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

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

    public TotemOfShockwaveItem(Settings settings) {
        super(settings);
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
    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, net.minecraft.item.tooltip.TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);

        tooltip.add(Text.literal(""));
        tooltip.add(Text.literal("Totem of Shockwave")
                .formatted(Formatting.BLUE, Formatting.BOLD));
        tooltip.add(Text.literal("Sends out a 360° shockwave around player")
                .formatted(Formatting.GRAY));
    }
}