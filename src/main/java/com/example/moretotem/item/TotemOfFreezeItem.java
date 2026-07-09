package com.example.moretotem.item;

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
    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, net.minecraft.item.tooltip.TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);

        tooltip.add(Text.literal(""));
        tooltip.add(Text.literal("Totem of Freeze")
                .formatted(Formatting.DARK_AQUA, Formatting.BOLD));
        tooltip.add(Text.literal("Freezes nearby mobs (5 block radius)")
                .formatted(Formatting.GRAY));
        tooltip.add(Text.literal("solid for 10 seconds")
                .formatted(Formatting.GRAY));
    }
}