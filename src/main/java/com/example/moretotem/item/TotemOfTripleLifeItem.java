package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import java.util.List;

/**
 * Totem of Triple Life - Can prevent death 3 times
 * (Variant totem baru untuk More Totem, sebelumnya bernama "Ruby Totem")
 */
public class TotemOfTripleLifeItem extends Item {
    private static final int MAX_USES = 3;

    // NBT key dibuat KHUSUS/unik untuk Triple Life, TIDAK dipakai bersama
    // dengan totem lain (mis. Quintuple Life punya key sendiri). Ini mencegah
    // data NBT saling "bocor"/tertukar antar jenis totem.
    private static final String NBT_USES_KEY = "TripleLifeRemainingUses";

    // Marker penanda "stack ini sudah pernah diinisialisasi oleh versi totem
    // saat ini". Kalau marker ini TIDAK ada, stack dianggap baru/segar ATAU
    // membawa data basi dari versi lama (mis. dulu bernama "Emerald Totem",
    // atau ID item sempat berubah), sehingga akan di-reset paksa ke MAX_USES.
    // Ini yang membuat totem yang belum pernah dipakai selalu tampil 3/3.
    private static final String NBT_INIT_KEY = "TripleLifeInitialized";

    public TotemOfTripleLifeItem(Properties properties) {
        super(properties);
    }

    /**
     * Initialize totem with max uses
     */
    public static ItemStack createTotem() {
        ItemStack stack = new ItemStack(ModItems.TOTEM_OF_TRIPLE_LIFE);
        setRemainingUses(stack, MAX_USES);
        return stack;
    }

    /**
     * Get remaining uses from NBT
     */
    public static int getRemainingUses(ItemStack stack) {
        CompoundTag nbt = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();

        // Belum pernah diinisialisasi oleh versi totem ini -> totem baru
        // (belum dipakai) ATAU data basi dari versi lama. Paksa reset ke
        // MAX_USES supaya default-nya SELALU benar (3/3), bukan angka basi.
        if (!nbt.contains(NBT_INIT_KEY)) {
            setRemainingUses(stack, MAX_USES);
            return MAX_USES;
        }

        // CompoundTag#getIntOr(String, int) mengembalikan int langsung dengan nilai fallback.
        int rawUses = nbt.getIntOr(NBT_USES_KEY, MAX_USES);

        // Clamp pengaman: jangan pernah biarkan nilai keluar dari rentang 0..MAX_USES,
        // apa pun penyebabnya (data korup, edit manual NBT, dsb).
        if (rawUses > MAX_USES) {
            return MAX_USES;
        }
        if (rawUses < 0) {
            return 0;
        }
        return rawUses;
    }

    /**
     * Set remaining uses in NBT
     */
    public static void setRemainingUses(ItemStack stack, int uses) {
        CompoundTag nbt = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        nbt.putInt(NBT_USES_KEY, uses);
        nbt.putBoolean(NBT_INIT_KEY, true);
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.of(nbt));
    }

    /**
     * Use one charge from totem
     * @return true if totem still has uses, false if depleted
     */
    public static boolean useCharge(ItemStack stack, LivingEntity entity) {
        int remaining = getRemainingUses(stack);

        if (remaining <= 0) {
            return false;
        }

        remaining--;

        if (remaining > 0) {
            setRemainingUses(stack, remaining);
            return true;
        } else {
            // Totem depleted, remove one from stack
            stack.shrink(1);

            // Reset uses for remaining items in stack
            if (!stack.isEmpty()) {
                setRemainingUses(stack, MAX_USES);
            }

            return false;
        }
    }

    /**
     * Check if this stack is a Totem of Quintuple Life
     */
    public static boolean isTotemOfTripleLife(ItemStack stack) {
        return stack.getItem() instanceof TotemOfTripleLifeItem;
    }

    /**
     * Add tooltip showing remaining uses
     */

    public static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            int uses = getRemainingUses(stack);
            if (!isTotemOfTripleLife(stack)) {
                return;
            }
            lines.add(Component.literal(""));
            lines.add(Component.literal("Totem of Triple Life")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            lines.add(Component.literal("Uses Remaining: " + uses + "/" + MAX_USES)
                    .withStyle(ChatFormatting.WHITE));
            lines.add(Component.literal(""));
            lines.add(Component.literal("Prevents death up to 3 times.")
                    .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        });
    }

    /**
     * Show durability bar
     */
    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    /**
     * Calculate durability bar progress
     */
    @Override
    public int getBarWidth(ItemStack stack) {
        int uses = getRemainingUses(stack);
        return Math.round(13.0f * uses / MAX_USES);
    }

    /**
     * Durability bar color (red/ruby)
     */
    @Override
    public int getBarColor(ItemStack stack) {
        int uses = getRemainingUses(stack);
        if (uses == 3) return 0xffe000; // Emerald green
        if (uses == 2) return 0xa15100; // Gold
        return 0xFF6B6B; // Red
    }
}