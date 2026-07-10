package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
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

    public static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (!isTotemOfExplosion(stack)) {
                return;
            }
            lines.add(Text.literal(""));
            lines.add(Text.literal("Totem of Explosion")
                    .formatted(Formatting.DARK_RED, Formatting.BOLD));
            lines.add(Text.literal("Triggers a TNT-like explosion around you")
                    .formatted(Formatting.GRAY));
        });
    }
}