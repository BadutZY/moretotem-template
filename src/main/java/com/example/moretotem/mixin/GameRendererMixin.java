package com.example.moretotem.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.example.moretotem.item.ModItems;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @ModifyVariable(
            method = "displayItemActivation",
            at = @At("HEAD"),
            argsOnly = true
    )
    private ItemStack replaceTotemPopItem(ItemStack originalStack) {

        // Safety check
        if (!originalStack.is(Items.TOTEM_OF_UNDYING)) {
            return originalStack;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return originalStack;
        }

        LocalPlayer player = client.player;

        // Cek item yang SEBENARNYA dipakai player
        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();

        if (mainHand.is(ModItems.TOTEM_OF_TRIPLE_LIFE)) {
            return mainHand.copy();
        }

        if (mainHand.is(ModItems.TOTEM_OF_QUINTUPLE_LIFE)) {
            return mainHand.copy();
        }

        if (mainHand.is(ModItems.TOTEM_OF_FIRE)) {
            return mainHand.copy();
        }

        if (mainHand.is(ModItems.TOTEM_OF_RESISTANCE)) {
            return mainHand.copy();
        }

        if (mainHand.is(ModItems.TOTEM_OF_REGEN)) {
            return mainHand.copy();
        }

        if (mainHand.is(ModItems.TOTEM_OF_BREATHING)) {
            return mainHand.copy();
        }

        if (mainHand.is(ModItems.TOTEM_OF_FREEZE)) {
            return mainHand.copy();
        }

        if (mainHand.is(ModItems.TOTEM_OF_EXPLOSION)) {
            return mainHand.copy();
        }

        if (mainHand.is(ModItems.TOTEM_OF_THUNDER)) {
            return mainHand.copy();
        }

        if (mainHand.is(ModItems.TOTEM_OF_SHOCKWAVE)) {
            return mainHand.copy();
        }

        if (mainHand.is(ModItems.TOTEM_OF_HOMECOMING)) {
            return mainHand.copy();
        }

        if (mainHand.is(ModItems.TOTEM_OF_VOID)) {
            return mainHand.copy();
        }

        if (mainHand.is(ModItems.TOTEM_OF_KEEP)) {
            return mainHand.copy();
        }

        if (mainHand.is(ModItems.TOTEM_OF_IMMUNITY)) {
            return mainHand.copy();
        }

        if (mainHand.is(ModItems.TOTEM_OF_ENDER)) {
            return mainHand.copy();
        }

        //off hand

        if (offHand.is(ModItems.TOTEM_OF_TRIPLE_LIFE)) {
            return offHand.copy();
        }

        if (offHand.is(ModItems.TOTEM_OF_QUINTUPLE_LIFE)) {
            return offHand.copy();
        }

        if (offHand.is(ModItems.TOTEM_OF_FIRE)) {
            return offHand.copy();
        }

        if (offHand.is(ModItems.TOTEM_OF_RESISTANCE)) {
            return offHand.copy();
        }

        if (offHand.is(ModItems.TOTEM_OF_REGEN)) {
            return offHand.copy();
        }

        if (offHand.is(ModItems.TOTEM_OF_BREATHING)) {
            return offHand.copy();
        }

        if (offHand.is(ModItems.TOTEM_OF_FREEZE)) {
            return offHand.copy();
        }

        if (offHand.is(ModItems.TOTEM_OF_EXPLOSION)) {
            return offHand.copy();
        }

        if (offHand.is(ModItems.TOTEM_OF_THUNDER)) {
            return offHand.copy();
        }

        if (offHand.is(ModItems.TOTEM_OF_SHOCKWAVE)) {
            return offHand.copy();
        }

        if (offHand.is(ModItems.TOTEM_OF_HOMECOMING)) {
            return offHand.copy();
        }

        if (offHand.is(ModItems.TOTEM_OF_VOID)) {
            return offHand.copy();
        }

        if (offHand.is(ModItems.TOTEM_OF_KEEP)) {
            return offHand.copy();
        }

        if (offHand.is(ModItems.TOTEM_OF_IMMUNITY)) {
            return offHand.copy();
        }

        if (offHand.is(ModItems.TOTEM_OF_ENDER)) {
            return offHand.copy();
        }

        // Default: vanilla totem
        return originalStack;
    }
}