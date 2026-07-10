package com.example.moretotem.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Totem of Explosion - Single use totem.
 * Ketika totem pop (menyelamatkan pemain dari kematian), sebuah ledakan
 * seperti TNT/Creeper terjadi di sekitar posisi pemain berdiri.
 * Ledakan ini menghancurkan block & mendamage entity lain di sekitar,
 * namun DIPASTIKAN tidak mendamage atau mendorong pemain yang memakainya.
 */
public class TotemOfExplosionItem extends Item {

    public TotemOfExplosionItem(Settings settings) {
        super(settings);
    }

    /**
     * Check if this stack is a Totem of Explosion
     */
    public static boolean isTotemOfExplosion(ItemStack stack) {
        return stack.getItem() instanceof TotemOfExplosionItem;
    }

    /**
     * Add tooltip explaining the totem effect
     */
    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, net.minecraft.item.tooltip.TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);

        tooltip.add(Text.literal(""));
        tooltip.add(Text.literal("Totem of Explosion")
                .formatted(Formatting.DARK_RED, Formatting.BOLD));
        tooltip.add(Text.literal("Triggers a TNT-like explosion around you")
                .formatted(Formatting.GRAY));
    }
}