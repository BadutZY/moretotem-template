package com.example.moretotem.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Totem of Thunder - Single use totem.
 * Ketika totem pop (menyelamatkan pemain dari kematian), petir akan
 * menyambar mob-mob yang berada di sekitar pemain. Jika tidak ada mob
 * di sekitar, 3 petir akan menyambar secara acak di sekitar pemain.
 * DIPASTIKAN tidak mendamage pemain yang memakainya.
 */
public class TotemOfThunderItem extends Item {

    public TotemOfThunderItem(Settings settings) {
        super(settings);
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
    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, net.minecraft.item.tooltip.TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);

        tooltip.add(Text.literal(""));
        tooltip.add(Text.literal("Totem of Thunder")
                .formatted(Formatting.DARK_BLUE, Formatting.BOLD));
        tooltip.add(Text.literal("Strikes nearby mobs with lightning")
                .formatted(Formatting.GRAY));
        tooltip.add(Text.literal("Strikes 3 random bolts if no mobs are near")
                .formatted(Formatting.GRAY));
    }
}