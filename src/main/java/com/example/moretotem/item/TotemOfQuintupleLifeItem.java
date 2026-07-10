package com.example.moretotem.item;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Totem of Quintuple Life - Can prevent death 5 times
 * (Variant totem baru untuk More Totem, sebelumnya bernama "Ruby Totem")
 */
public class TotemOfQuintupleLifeItem extends Item {
    private static final int MAX_USES = 5;

    // NBT key dibuat KHUSUS/unik untuk Quintuple Life, TIDAK dipakai bersama
    // dengan totem lain (mis. Triple Life punya key sendiri: "TripleLifeRemainingUses").
    // Sebelumnya kedua totem memakai key yang sama ("RemainingUses"), yang membuka
    // celah data saling tertukar/bocor kalau ada data lama (mis. dari versi
    // sebelumnya saat totem ini masih bernama "Ruby Totem"). Sekarang benar-benar
    // terpisah, masing-masing punya datanya sendiri.
    private static final String NBT_USES_KEY = "QuintupleLifeRemainingUses";

    // Marker penanda "stack ini sudah pernah diinisialisasi oleh versi totem
    // saat ini". Kalau marker ini TIDAK ada, stack dianggap baru/segar ATAU
    // membawa data basi dari versi lama/ID lama (mis. dulu bernama "Ruby Totem",
    // atau pernah berbagi key NBT dengan Triple Life), sehingga akan di-reset
    // paksa ke MAX_USES. Ini yang membuat totem yang belum pernah dipakai
    // SELALU tampil 5/5, bukan angka basi seperti 3/5.
    private static final String NBT_INIT_KEY = "QuintupleLifeInitialized";

    public TotemOfQuintupleLifeItem(Settings settings) {
        super(settings);
    }

    /**
     * Initialize totem with max uses
     */
    public static ItemStack createTotem() {
        ItemStack stack = new ItemStack(ModItems.TOTEM_OF_QUINTUPLE_LIFE);
        setRemainingUses(stack, MAX_USES);
        return stack;
    }

    /**
     * Get remaining uses from NBT
     */
    public static int getRemainingUses(ItemStack stack) {
        NbtCompound nbt = stack.getOrDefault(net.minecraft.component.DataComponentTypes.CUSTOM_DATA,
                net.minecraft.component.type.NbtComponent.DEFAULT).copyNbt();

        // Belum pernah diinisialisasi oleh versi totem ini -> totem baru
        // (belum dipakai) ATAU data basi dari versi/ID lama. Paksa reset ke
        // MAX_USES supaya default-nya SELALU benar (5/5), bukan angka basi.
        if (!nbt.contains(NBT_INIT_KEY)) {
            setRemainingUses(stack, MAX_USES);
            return MAX_USES;
        }

        // Sejak 1.21.5, NbtCompound#getInt(String) mengembalikan Optional<Integer>.
        // Pakai overload getInt(String, int fallback) supaya tetap dapat int langsung.
        int rawUses = nbt.getInt(NBT_USES_KEY, MAX_USES);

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
        NbtCompound nbt = stack.getOrDefault(net.minecraft.component.DataComponentTypes.CUSTOM_DATA,
                net.minecraft.component.type.NbtComponent.DEFAULT).copyNbt();
        nbt.putInt(NBT_USES_KEY, uses);
        nbt.putBoolean(NBT_INIT_KEY, true);
        stack.set(net.minecraft.component.DataComponentTypes.CUSTOM_DATA,
                net.minecraft.component.type.NbtComponent.of(nbt));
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
            stack.decrement(1);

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
    public static boolean isTotemOfQuintupleLife(ItemStack stack) {
        return stack.getItem() instanceof TotemOfQuintupleLifeItem;
    }

    /**
     * Add tooltip showing remaining uses
     */

    public static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            int uses = getRemainingUses(stack);
            if (!isTotemOfQuintupleLife(stack)) {
                return;
            }
            lines.add(Text.literal(""));
            lines.add(Text.literal("Totem of Quintuple Life")
                    .formatted(Formatting.GOLD, Formatting.BOLD));
            lines.add(Text.literal("Uses Remaining: " + uses + "/" + MAX_USES)
                    .formatted(Formatting.WHITE));
            lines.add(Text.literal(""));
            lines.add(Text.literal("Prevents death up to 5 times.")
                    .formatted(Formatting.GRAY, Formatting.ITALIC));
        });
    }

    /**
     * Show durability bar
     */
    @Override
    public boolean isItemBarVisible(ItemStack stack) {
        return true;
    }

    /**
     * Calculate durability bar progress
     */
    @Override
    public int getItemBarStep(ItemStack stack) {
        int uses = getRemainingUses(stack);
        return Math.round(13.0f * uses / MAX_USES);
    }

    /**
     * Durability bar color (red/ruby)
     */
    @Override
    public int getItemBarColor(ItemStack stack) {
        int uses = getRemainingUses(stack);
        if (uses == 5) return 0xffe000; // Ruby red
        if (uses >= 4) return 0xb9a300; // Bright red
        if (uses >= 3) return 0x7e6f00; // Light red
        if (uses >= 2) return 0xa15100; // Orange
        return 0xFF0000; // Pure red (warning)
    }
}