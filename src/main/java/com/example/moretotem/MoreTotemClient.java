package com.example.moretotem;

import com.example.moretotem.item.TotemOfBreathingItem;
import com.example.moretotem.item.TotemOfEnderItem;
import com.example.moretotem.item.TotemOfExplosionItem;
import com.example.moretotem.item.TotemOfFireItem;
import com.example.moretotem.item.TotemOfFreezeItem;
import com.example.moretotem.item.TotemOfHomecomingItem;
import com.example.moretotem.item.TotemOfImmunityItem;
import com.example.moretotem.item.TotemOfKeepItem;
import com.example.moretotem.item.TotemOfQuintupleLifeItem;
import com.example.moretotem.item.TotemOfRegenItem;
import com.example.moretotem.item.TotemOfResistanceItem;
import com.example.moretotem.item.TotemOfShockwaveItem;
import com.example.moretotem.item.TotemOfThunderItem;
import com.example.moretotem.item.TotemOfTripleLifeItem;
import com.example.moretotem.item.TotemOfVoidItem;
import net.fabricmc.api.ClientModInitializer;

/**
 * Client-side initializer untuk More Totem.
 *
 * PENTING: ItemTooltipCallback (dipakai di setiap *Item.registerTooltip())
 * adalah kelas CLIENT-ONLY dari Fabric API. Sebelumnya, method registerTooltip()
 * di setiap kelas item sudah ada tapi TIDAK PERNAH dipanggil dari mana pun,
 * sehingga tooltip custom (nama totem + deskripsi efek) tidak pernah muncul
 * di game meskipun kodenya sudah benar.
 *
 * Kelas ini memanggil semua registerTooltip() tersebut, dan didaftarkan
 * sebagai entrypoint "client" di fabric.mod.json (lihat file yang sudah
 * diperbarui) agar benar-benar dijalankan oleh Fabric Loader.
 */
public class MoreTotemClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        MoreTotem.LOGGER.info("========================================");
        MoreTotem.LOGGER.info("Initializing More Totem Client (Tooltips)");
        MoreTotem.LOGGER.info("========================================");

        TotemOfBreathingItem.registerTooltip();
        TotemOfEnderItem.registerTooltip();
        TotemOfExplosionItem.registerTooltip();
        TotemOfFireItem.registerTooltip();
        TotemOfFreezeItem.registerTooltip();
        TotemOfHomecomingItem.registerTooltip();
        TotemOfImmunityItem.registerTooltip();
        TotemOfKeepItem.registerTooltip();
        TotemOfQuintupleLifeItem.registerTooltip();
        TotemOfRegenItem.registerTooltip();
        TotemOfResistanceItem.registerTooltip();
        TotemOfShockwaveItem.registerTooltip();
        TotemOfThunderItem.registerTooltip();
        TotemOfTripleLifeItem.registerTooltip();
        TotemOfVoidItem.registerTooltip();

        MoreTotem.LOGGER.info("Registered {} Totem Tooltips", 15);
        MoreTotem.LOGGER.info("========================================");
    }
}