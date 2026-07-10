package com.example.moretotem.mixin;

import com.example.moretotem.event.TotemDeathHandler;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin ini membatalkan proses dropInventory() (item dijatuhkan ke dunia saat
 * pemain mati) kalau status "Inventory Keep" dari Totem of Keep sedang aktif
 * untuk pemain tersebut. Status ini hanya DICEK (peek) di sini, belum
 * dikonsumsi/dihapus - konsumsi sebenarnya terjadi di
 * ServerPlayerEvents.COPY_FROM (lihat TotemDeathHandler), karena di situlah
 * proses "keep" benar-benar selesai (saat inventory dipindahkan ke pemain
 * yang baru setelah respawn).
 */
@Mixin(PlayerEntity.class)
public class PlayerEntityMixin {

    @Inject(method = "dropInventory", at = @At("HEAD"), cancellable = true)
    private void moretotem$cancelDropInventoryIfKeepArmed(CallbackInfo ci) {
        PlayerEntity self = (PlayerEntity) (Object) this;

        if (TotemDeathHandler.isKeepInventoryArmed(self.getUuid())) {
            ci.cancel();
        }
    }
}