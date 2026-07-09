package com.example.moretotem.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Totem of Ender - Single use totem.
 * Ketika totem pop (menyelamatkan pemain dari kematian), semua Enderman
 * yang sedang marah/menyerang di sekitar pemain langsung menjadi netral
 * lagi (berhenti menyerang, seolah belum pernah diprovokasi). Namun jika
 * Enderman tersebut diserang lagi atau ditatap matanya (perilaku vanilla),
 * ia akan marah kembali seperti biasa.
 */
public class TotemOfEnderItem extends Item {

    public TotemOfEnderItem(Settings settings) {
        super(settings);
    }

    /**
     * Check if this stack is a Totem of Ender
     */
    public static boolean isTotemOfEnder(ItemStack stack) {
        return stack.getItem() instanceof TotemOfEnderItem;
    }

    /**
     * Add tooltip explaining the totem effect
     */
    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, net.minecraft.item.tooltip.TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);

        tooltip.add(Text.literal(""));
        tooltip.add(Text.literal("Totem of Ender")
                .formatted(Formatting.DARK_PURPLE, Formatting.BOLD));
        tooltip.add(Text.literal("Calms nearby angry Endermen on pop")
                .formatted(Formatting.GRAY));
    }
}