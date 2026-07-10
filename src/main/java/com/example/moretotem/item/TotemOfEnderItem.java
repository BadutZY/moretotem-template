package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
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

    public static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (!isTotemOfEnder(stack)) {
                return;
            }
            lines.add(Text.literal(""));
            lines.add(Text.literal("Totem of Ender")
                    .formatted(Formatting.DARK_PURPLE, Formatting.BOLD));
            lines.add(Text.literal("Calms nearby angry Endermen on pop")
                    .formatted(Formatting.GRAY));
        });
    }
}