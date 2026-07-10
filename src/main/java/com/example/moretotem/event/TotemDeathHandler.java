package com.example.moretotem.event;

import com.example.moretotem.MoreTotem;
import com.example.moretotem.item.TotemOfBreathingItem;
import com.example.moretotem.item.TotemOfHomecomingItem;
import com.example.moretotem.item.TotemOfExplosionItem;
import com.example.moretotem.item.TotemOfImmunityItem;
import com.example.moretotem.item.TotemOfEnderItem;
import com.example.moretotem.item.TotemOfFireItem;
import com.example.moretotem.item.TotemOfFreezeItem;
import com.example.moretotem.item.TotemOfKeepItem;
import com.example.moretotem.item.TotemOfQuintupleLifeItem;
import com.example.moretotem.item.TotemOfRegenItem;
import com.example.moretotem.item.TotemOfResistanceItem;
import com.example.moretotem.item.TotemOfShockwaveItem;
import com.example.moretotem.item.TotemOfThunderItem;
import com.example.moretotem.item.TotemOfTripleLifeItem;
import com.example.moretotem.item.TotemOfVoidItem;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.TeleportTarget;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handler untuk semua variant totem di More Totem
 * Mencegah kematian dengan multi-pop system (Triple/Quintuple Life)
 * atau single-pop dengan efek spesial (Fire, Resistance, Explosion, Thunder, Shockwave)
 */
public class TotemDeathHandler {

    // Radius pencarian mob di sekitar pemain untuk Totem of Thunder
    private static final double THUNDER_SEARCH_RADIUS = 10.0;
    // Jumlah petir acak jika tidak ada mob di sekitar
    private static final int THUNDER_RANDOM_BOLTS = 3;
    private static final double THUNDER_RANDOM_MIN_DISTANCE = 3.0;
    private static final double THUNDER_RANDOM_MAX_DISTANCE = 10.0;
    // Berapa lama (tick) pemain kebal terhadap damage petir dari Totem of Thunder
    private static final int THUNDER_IMMUNITY_DURATION_TICKS = 10;

    // Radius & kekuatan dorongan untuk Totem of Shockwave
    private static final double SHOCKWAVE_RADIUS = 5.0;
    private static final double SHOCKWAVE_KNOCKBACK_STRENGTH = 3.5;

    // Radius pencarian mob untuk Totem of Freeze (5 block, 360 derajat dari pemain)
    private static final double FREEZE_RADIUS = 5.0;
    // Berapa lama (tick) mob benar-benar tidak bisa bergerak. 10 detik = 200 tick
    private static final int FREEZE_DURATION_TICKS = 200;
    // Blok yang dipakai untuk "menyelimuti" tubuh mob yang sedang freeze.
    // Pakai Ice (bukan kaca) supaya efek freeze-nya lebih terasa secara visual.
    private static final net.minecraft.block.BlockState FREEZE_BLOCK_STATE = Blocks.ICE.getDefaultState();

    // Radius pencarian Enderman di sekitar pemain untuk Totem of Ender
    private static final double ENDER_PACIFY_RADIUS = 32.0;

    // Menyimpan mob mana saja yang sedang di-freeze oleh Totem of Freeze, beserta
    // sisa tick, dimensi tempat mob berada, dan balok-balok es (display entity)
    // yang menempel & mengikuti tubuh mob tersebut.
    private static final Map<UUID, FrozenMobData> frozenMobs = new ConcurrentHashMap<>();

    /**
     * Data pelacakan satu mob yang sedang freeze akibat Totem of Freeze.
     */
    private static final class FrozenMobData {
        final RegistryKey<World> dimension;
        final List<FrozenDisplay> displays;
        int ticksLeft;

        FrozenMobData(RegistryKey<World> dimension, List<FrozenDisplay> displays, int ticksLeft) {
            this.dimension = dimension;
            this.displays = displays;
            this.ticksLeft = ticksLeft;
        }
    }

    /**
     * Satu balok es (display entity) beserta offset relatifnya (dalam block)
     * terhadap sudut kotak es yang menyelimuti mob. Offset ini dipakai supaya
     * posisi tiap balok bisa terus disinkronkan mengikuti pergerakan mob tanpa
     * perlu menghitung ulang susunan gridnya dari awal setiap tick.
     */
    private static final class FrozenDisplay {
        final UUID entityUuid;
        final int offsetX;
        final int offsetY;
        final int offsetZ;

        FrozenDisplay(UUID entityUuid, int offsetX, int offsetY, int offsetZ) {
            this.entityUuid = entityUuid;
            this.offsetX = offsetX;
            this.offsetY = offsetY;
            this.offsetZ = offsetZ;
        }
    }

    // Menyimpan pemain mana saja yang sedang kebal dari damage petir totem, beserta sisa tick-nya
    private static final Map<UUID, Integer> thunderImmuneTicks = new ConcurrentHashMap<>();

    // Menyimpan posisi pijakan (ground) terakhir tiap pemain, dipakai oleh Totem of the Void
    private static final Map<UUID, GroundPosition> lastGroundPositions = new ConcurrentHashMap<>();

    // Menyimpan pemain mana saja yang statusnya "Inventory Keep" sedang aktif (berlaku
    // untuk SATU KALI kematian berikutnya saja), diaktifkan oleh Totem of Keep. Dibaca
    // dan langsung dikonsumsi (dihapus) oleh PlayerEntityMixin saat inventory akan di-drop.
    private static final Set<UUID> keepInventoryArmed = ConcurrentHashMap.newKeySet();

    /**
     * Dipanggil oleh PlayerEntityMixin untuk MENGECEK saja (tanpa mengonsumsi/menghapus)
     * apakah status Inventory Keep sedang aktif untuk pemain ini. Dipakai di titik
     * dropInventory() supaya proses drop bisa dibatalkan tanpa langsung menghabiskan
     * status-nya (konsumsi sebenarnya terjadi belakangan, di titik copyFrom() saat
     * respawn, karena di situlah proses "keep" benar-benar selesai/berhasil).
     */
    public static boolean isKeepInventoryArmed(UUID playerUuid) {
        return keepInventoryArmed.contains(playerUuid);
    }

    /**
     * Dipanggil oleh PlayerEntityMixin saat inventory pemain akan di-drop karena mati.
     * Jika status Inventory Keep sedang aktif untuk pemain ini, statusnya langsung
     * dikonsumsi (dihapus, hanya berlaku sekali) dan method ini mengembalikan true
     * supaya mixin membatalkan proses drop inventory.
     */
    public static boolean consumeKeepInventoryIfArmed(UUID playerUuid) {
        return keepInventoryArmed.remove(playerUuid);
    }

    /**
     * Menyimpan posisi terakhir pemain berpijak di tanah beserta dimensinya,
     * supaya Totem of the Void tahu ke mana harus men-teleport pemain kembali.
     */
    private static final class GroundPosition {
        final RegistryKey<World> dimension;
        final Vec3d pos;

        GroundPosition(RegistryKey<World> dimension, Vec3d pos) {
            this.dimension = dimension;
            this.pos = pos;
        }
    }

    public static void register() {
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, damageSource, damageAmount) -> {
            // Only process for players
            if (!(entity instanceof PlayerEntity player)) {
                return true; // Allow death for non-players
            }

            // Check for totems in hands
            ItemStack mainHand = player.getStackInHand(Hand.MAIN_HAND);
            ItemStack offHand = player.getStackInHand(Hand.OFF_HAND);

            ItemStack totemStack = null;
            Hand usedHand = null;

            // Priority: Quintuple Life > Triple Life > Fire > Resistance > Explosion > Thunder > Shockwave > Homecoming > Void > Keep > Regen > Breathing > Freeze > Vanilla Totem

            // Check main hand first
            if (TotemOfQuintupleLifeItem.isTotemOfQuintupleLife(mainHand)) {
                totemStack = mainHand;
                usedHand = Hand.MAIN_HAND;
            } else if (TotemOfTripleLifeItem.isTotemOfTripleLife(mainHand)) {
                totemStack = mainHand;
                usedHand = Hand.MAIN_HAND;
            } else if (TotemOfFireItem.isTotemOfFire(mainHand)) {
                totemStack = mainHand;
                usedHand = Hand.MAIN_HAND;
            } else if (TotemOfResistanceItem.isTotemOfResistance(mainHand)) {
                totemStack = mainHand;
                usedHand = Hand.MAIN_HAND;
            } else if (TotemOfExplosionItem.isTotemOfExplosion(mainHand)) {
                totemStack = mainHand;
                usedHand = Hand.MAIN_HAND;
            } else if (TotemOfThunderItem.isTotemOfThunder(mainHand)) {
                totemStack = mainHand;
                usedHand = Hand.MAIN_HAND;
            } else if (TotemOfShockwaveItem.isTotemOfShockwave(mainHand)) {
                totemStack = mainHand;
                usedHand = Hand.MAIN_HAND;
            } else if (TotemOfHomecomingItem.isTotemOfHomecoming(mainHand)) {
                totemStack = mainHand;
                usedHand = Hand.MAIN_HAND;
            } else if (TotemOfVoidItem.isTotemOfVoid(mainHand)) {
                totemStack = mainHand;
                usedHand = Hand.MAIN_HAND;
            } else if (TotemOfKeepItem.isTotemOfKeep(mainHand)) {
                totemStack = mainHand;
                usedHand = Hand.MAIN_HAND;
            } else if (TotemOfRegenItem.isTotemOfRegen(mainHand)) {
                totemStack = mainHand;
                usedHand = Hand.MAIN_HAND;
            } else if (TotemOfBreathingItem.isTotemOfBreathing(mainHand)) {
                totemStack = mainHand;
                usedHand = Hand.MAIN_HAND;
            } else if (TotemOfFreezeItem.isTotemOfFreeze(mainHand)) {
                totemStack = mainHand;
                usedHand = Hand.MAIN_HAND;
            } else if (TotemOfImmunityItem.isTotemOfImmunity(mainHand)) {
                totemStack = mainHand;
                usedHand = Hand.MAIN_HAND;
            } else if (TotemOfEnderItem.isTotemOfEnder(mainHand)) {
                totemStack = mainHand;
                usedHand = Hand.MAIN_HAND;
            } else if (mainHand.isOf(Items.TOTEM_OF_UNDYING)) {
                totemStack = mainHand;
                usedHand = Hand.MAIN_HAND;
            }

            // Check off hand if main hand doesn't have totem
            if (totemStack == null) {
                if (TotemOfQuintupleLifeItem.isTotemOfQuintupleLife(offHand)) {
                    totemStack = offHand;
                    usedHand = Hand.OFF_HAND;
                } else if (TotemOfTripleLifeItem.isTotemOfTripleLife(offHand)) {
                    totemStack = offHand;
                    usedHand = Hand.OFF_HAND;
                } else if (TotemOfFireItem.isTotemOfFire(offHand)) {
                    totemStack = offHand;
                    usedHand = Hand.OFF_HAND;
                } else if (TotemOfResistanceItem.isTotemOfResistance(offHand)) {
                    totemStack = offHand;
                    usedHand = Hand.OFF_HAND;
                } else if (TotemOfExplosionItem.isTotemOfExplosion(offHand)) {
                    totemStack = offHand;
                    usedHand = Hand.OFF_HAND;
                } else if (TotemOfThunderItem.isTotemOfThunder(offHand)) {
                    totemStack = offHand;
                    usedHand = Hand.OFF_HAND;
                } else if (TotemOfShockwaveItem.isTotemOfShockwave(offHand)) {
                    totemStack = offHand;
                    usedHand = Hand.OFF_HAND;
                } else if (TotemOfHomecomingItem.isTotemOfHomecoming(offHand)) {
                    totemStack = offHand;
                    usedHand = Hand.OFF_HAND;
                } else if (TotemOfVoidItem.isTotemOfVoid(offHand)) {
                    totemStack = offHand;
                    usedHand = Hand.OFF_HAND;
                } else if (TotemOfKeepItem.isTotemOfKeep(offHand)) {
                    totemStack = offHand;
                    usedHand = Hand.OFF_HAND;
                } else if (TotemOfRegenItem.isTotemOfRegen(offHand)) {
                    totemStack = offHand;
                    usedHand = Hand.OFF_HAND;
                } else if (TotemOfBreathingItem.isTotemOfBreathing(offHand)) {
                    totemStack = offHand;
                    usedHand = Hand.OFF_HAND;
                } else if (TotemOfFreezeItem.isTotemOfFreeze(offHand)) {
                    totemStack = offHand;
                    usedHand = Hand.OFF_HAND;
                } else if (TotemOfImmunityItem.isTotemOfImmunity(offHand)) {
                    totemStack = offHand;
                    usedHand = Hand.OFF_HAND;
                } else if (TotemOfEnderItem.isTotemOfEnder(offHand)) {
                    totemStack = offHand;
                    usedHand = Hand.OFF_HAND;
                } else if (offHand.isOf(Items.TOTEM_OF_UNDYING)) {
                    totemStack = offHand;
                    usedHand = Hand.OFF_HAND;
                }
            }

            // No totem found, allow death
            if (totemStack == null || usedHand == null) {
                return true;
            }

            // Handle totem activation
            if (TotemOfQuintupleLifeItem.isTotemOfQuintupleLife(totemStack)) {
                return handleQuintupleLifeTotem(player, totemStack, usedHand);
            } else if (TotemOfTripleLifeItem.isTotemOfTripleLife(totemStack)) {
                return handleTripleLifeTotem(player, totemStack, usedHand);
            } else if (TotemOfFireItem.isTotemOfFire(totemStack)) {
                return handleFireTotem(player, totemStack, usedHand);
            } else if (TotemOfResistanceItem.isTotemOfResistance(totemStack)) {
                return handleResistanceTotem(player, totemStack, usedHand);
            } else if (TotemOfExplosionItem.isTotemOfExplosion(totemStack)) {
                return handleExplosionTotem(player, totemStack, usedHand);
            } else if (TotemOfThunderItem.isTotemOfThunder(totemStack)) {
                return handleThunderTotem(player, totemStack, usedHand);
            } else if (TotemOfShockwaveItem.isTotemOfShockwave(totemStack)) {
                return handleShockwaveTotem(player, totemStack, usedHand);
            } else if (TotemOfHomecomingItem.isTotemOfHomecoming(totemStack)) {
                return handleHomecomingTotem(player, totemStack, usedHand);
            } else if (TotemOfVoidItem.isTotemOfVoid(totemStack)) {
                return handleVoidTotem(player, totemStack, usedHand, damageSource);
            } else if (TotemOfKeepItem.isTotemOfKeep(totemStack)) {
                return handleKeepTotem(player, totemStack, usedHand);
            } else if (TotemOfRegenItem.isTotemOfRegen(totemStack)) {
                return handleRegenTotem(player, totemStack, usedHand);
            } else if (TotemOfBreathingItem.isTotemOfBreathing(totemStack)) {
                return handleBreathingTotem(player, totemStack, usedHand);
            } else if (TotemOfFreezeItem.isTotemOfFreeze(totemStack)) {
                return handleFreezeTotem(player, totemStack, usedHand);
            } else if (TotemOfImmunityItem.isTotemOfImmunity(totemStack)) {
                return handleImmunityTotem(player, totemStack, usedHand);
            } else if (TotemOfEnderItem.isTotemOfEnder(totemStack)) {
                return handleEnderTotem(player, totemStack, usedHand);
            } else if (totemStack.isOf(Items.TOTEM_OF_UNDYING)) {
                // Let vanilla handle normal totem
                return true;
            }

            return true; // Default: allow death
        });

        // Blokir damage petir dari Totem of Thunder khusus untuk pemain yang sedang kebal sementara
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, damageSource, amount) -> {
            if (entity instanceof PlayerEntity player && thunderImmuneTicks.containsKey(player.getUuid())) {
                boolean isLightningDamage = damageSource.isOf(DamageTypes.LIGHTNING_BOLT)
                        || damageSource.getSource() instanceof LightningEntity;
                if (isLightningDamage) {
                    return false; // Blokir damage petir totem
                }
            }
            return true;
        });

        // Hitung mundur tick kekebalan petir setiap tick server, hapus setelah habis
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (thunderImmuneTicks.isEmpty()) {
                return;
            }
            thunderImmuneTicks.replaceAll((uuid, ticks) -> ticks - 1);
            thunderImmuneTicks.values().removeIf(ticks -> ticks <= 0);
        });

        // Mencatat posisi pijakan (ground) terakhir tiap pemain setiap tick,
        // dipakai oleh Totem of the Void untuk tahu ke mana harus kembali
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity serverPlayer : server.getPlayerManager().getPlayerList()) {
                if (serverPlayer.isAlive() && !serverPlayer.isSpectator() && serverPlayer.isOnGround()) {
                    lastGroundPositions.put(serverPlayer.getUuid(),
                            new GroundPosition(serverPlayer.getEntityWorld().getRegistryKey(), serverPlayer.getEntityPos()));
                }
            }
        });

        // Dipanggil Fabric API saat data pemain lama disalin ke pemain baru (respawn
        // setelah mati, atau pindah dimensi). Kalau status Inventory Keep dari Totem
        // of Keep sedang aktif untuk pemain yang mati tadi, paksa salin seluruh
        // inventory-nya ke pemain yang baru, terlepas dari gamerule keepInventory
        // (karena status ini per-pemain & sekali pakai, bukan pengaturan global).
        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
            if (alive) {
                return; // Pindah dimensi (bukan kematian), vanilla sudah menangani dengan benar
            }

            if (!consumeKeepInventoryIfArmed(oldPlayer.getUuid())) {
                return; // Status Inventory Keep tidak sedang aktif, biarkan perilaku vanilla/gamerule biasa
            }

            newPlayer.getInventory().clone(oldPlayer.getInventory());

            newPlayer.sendMessage(
                    Text.literal("Inventory Keep! ")
                            .formatted(Formatting.YELLOW, Formatting.BOLD)
                            .append(Text.literal("Your items were restored from Totem of Keep.")
                                    .formatted(Formatting.GOLD)),
                    false // Chat message
            );

            MoreTotem.LOGGER.info("Player {} respawned with Inventory Keep active; inventory restored",
                    newPlayer.getName().getString());
        });

        // Menjaga mob yang sedang di-freeze oleh Totem of Freeze agar BENAR-BENAR
        // tidak bisa bergerak setiap tick (AI dimatikan & velocity dipaksa nol),
        // sekaligus menempelkan balok es (display entity) mengikuti posisi mob,
        // sampai durasi freeze habis.
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (frozenMobs.isEmpty()) {
                return;
            }

            Iterator<Map.Entry<UUID, FrozenMobData>> iterator = frozenMobs.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<UUID, FrozenMobData> entry = iterator.next();
                UUID mobUuid = entry.getKey();
                FrozenMobData data = entry.getValue();

                ServerWorld world = server.getWorld(data.dimension);
                if (world == null) {
                    removeFreezeDisplays(server, data);
                    iterator.remove();
                    continue;
                }

                Entity entity = world.getEntity(mobUuid);
                if (!(entity instanceof LivingEntity livingEntity) || !livingEntity.isAlive()) {
                    removeFreezeDisplays(server, data);
                    iterator.remove();
                    continue;
                }

                // Paksa mob tetap diam total: matikan AI & nol-kan velocity setiap tick
                if (livingEntity instanceof MobEntity mobEntity) {
                    mobEntity.setAiDisabled(true);
                }
                livingEntity.setVelocity(Vec3d.ZERO);
                livingEntity.velocityModified = true;
                livingEntity.fallDistance = 0;

                // Balok es tetap menempel mengikuti posisi mob
                updateFreezeDisplayPositions(world, data, livingEntity);

                data.ticksLeft--;
                if (data.ticksLeft <= 0) {
                    if (livingEntity instanceof MobEntity mobEntity) {
                        mobEntity.setAiDisabled(false);
                    }
                    removeFreezeDisplays(server, data);
                    iterator.remove();
                }
            }
        });

        // Bersihkan balok es SEKETIKA saat mob yang sedang di-freeze mati,
        // alih-alih menunggu tick loop di atas mendeteksinya (yang punya jeda
        // maksimal 1 tick). Ini juga jadi jaring pengaman tambahan: kalau
        // karena sebab apa pun tick loop di atas gagal membersihkan entry-nya
        // (misalnya urutan event yang tidak terduga), balok es tetap akan
        // dibongkar begitu mob-nya benar-benar mati.
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            FrozenMobData data = frozenMobs.remove(entity.getUuid());
            if (data != null) {
                // Catatan: sejak MC 1.21.9, Entity#getServer() sudah tidak bisa dipakai
                // langsung lewat LivingEntity (perubahan hirarki class vanilla), jadi
                // MinecraftServer diambil lewat ServerWorld tempat entity berada.
                if (entity.getEntityWorld() instanceof ServerWorld entityServerWorld) {
                    MinecraftServer server = entityServerWorld.getServer();
                    if (server != null) {
                        removeFreezeDisplays(server, data);
                    }
                }
            }
        });

        // Jaring pengaman terakhir: kalau server dihentikan (di-restart/stop)
        // SAAT masih ada mob yang sedang freeze, balok es (display entity)
        // tersebut HARUS dibongkar sebelum world disimpan. Kalau tidak, balok
        // es itu akan ikut tersimpan ke file dunia sebagai entity biasa dan
        // akan tetap ada (menumpuk permanen, tidak pernah hilang) meskipun
        // server sudah di-restart, karena data pelacakan frozenMobs sendiri
        // cuma ada di memori dan hilang saat server mati.
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            if (frozenMobs.isEmpty()) {
                return;
            }

            for (FrozenMobData data : frozenMobs.values()) {
                removeFreezeDisplays(server, data);
            }

            frozenMobs.clear();
            MoreTotem.LOGGER.info("Totem of Freeze: cleaned up leftover ice displays on server stop");
        });

        MoreTotem.LOGGER.info("✅ Totem Death Handler registered");
    }

    /**
     * Handle Totem of Quintuple Life activation (5 uses)
     */
    private static boolean handleQuintupleLifeTotem(PlayerEntity player, ItemStack totemStack, Hand hand) {
        int remainingUses = TotemOfQuintupleLifeItem.getRemainingUses(totemStack);

        if (remainingUses <= 0) {
            return true; // Allow death if no uses left
        }

        // Use one charge
        TotemOfQuintupleLifeItem.useCharge(totemStack, player);
        int newRemaining = TotemOfQuintupleLifeItem.getRemainingUses(totemStack);

        // Activate totem effects
        activateBaseTotemEffects(player);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 800, 0)); // 40 seconds Fire Resistance

        // Send message to player
        if (newRemaining > 0) {
            player.sendMessage(
                    Text.literal("Totem of Quintuple Life saved you! ")
                            .formatted(Formatting.YELLOW, Formatting.BOLD)
                            .append(Text.literal(newRemaining + "/" + 5 + " uses remaining")
                                    .formatted(Formatting.GOLD)),
                    true // Action bar
            );

            MoreTotem.LOGGER.info("Player {} used Totem of Quintuple Life ({}/5 remaining)",
                    player.getName().getString(), newRemaining);
        } else {
            player.sendMessage(
                    Text.literal("Totem of Quintuple Life depleted!")
                            .formatted(Formatting.YELLOW, Formatting.BOLD),
                    true
            );

            MoreTotem.LOGGER.info("Player {} depleted Totem of Quintuple Life",
                    player.getName().getString());
        }

        // Grant advancement if player is on server
        if (player instanceof ServerPlayerEntity serverPlayer) {
            Criteria.USED_TOTEM.trigger(serverPlayer, totemStack);
            serverPlayer.incrementStat(Stats.USED.getOrCreateStat(totemStack.getItem()));
        }

        return false; // Prevent death
    }

    /**
     * Handle Totem of Triple Life activation (3 uses)
     */
    private static boolean handleTripleLifeTotem(PlayerEntity player, ItemStack totemStack, Hand hand) {
        int remainingUses = TotemOfTripleLifeItem.getRemainingUses(totemStack);

        if (remainingUses <= 0) {
            return true; // Allow death if no uses left
        }

        // Use one charge
        TotemOfTripleLifeItem.useCharge(totemStack, player);
        int newRemaining = TotemOfTripleLifeItem.getRemainingUses(totemStack);

        // Activate totem effects
        activateBaseTotemEffects(player);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 800, 0)); // 40 seconds Fire Resistance

        // Send message to player
        if (newRemaining > 0) {
            player.sendMessage(
                    Text.literal("Totem of Triple Life saved you! ")
                            .formatted(Formatting.YELLOW, Formatting.BOLD)
                            .append(Text.literal(newRemaining + "/" + 3 + " uses remaining")
                                    .formatted(Formatting.GOLD)),
                    true // Action bar
            );

            MoreTotem.LOGGER.info("Player {} used Totem of Triple Life ({}/3 remaining)",
                    player.getName().getString(), newRemaining);
        } else {
            player.sendMessage(
                    Text.literal("Totem of Triple Life depleted!")
                            .formatted(Formatting.YELLOW, Formatting.BOLD),
                    true
            );

            MoreTotem.LOGGER.info("Player {} depleted Totem of Triple Life",
                    player.getName().getString());
        }

        // Grant advancement if player is on server
        if (player instanceof ServerPlayerEntity serverPlayer) {
            Criteria.USED_TOTEM.trigger(serverPlayer, totemStack);
            serverPlayer.incrementStat(Stats.USED.getOrCreateStat(totemStack.getItem()));
        }

        return false; // Prevent death
    }

    /**
     * Handle Totem of Fire activation (single use, Fire Resistance 30s)
     */
    private static boolean handleFireTotem(PlayerEntity player, ItemStack totemStack, Hand hand) {
        // Activate base totem effects (revive) + Fire Resistance 30 seconds
        activateBaseTotemEffects(player);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 1800, 0)); // 30 seconds

        // Consume the totem (single use)
        totemStack.decrement(1);

        player.sendMessage(
                Text.literal("Totem of Fire saved you! ")
                        .formatted(Formatting.YELLOW, Formatting.BOLD)
                        .append(Text.literal("Fire Resistance for 1m 30s")
                                .formatted(Formatting.GOLD)),
                true // Action bar
        );

        MoreTotem.LOGGER.info("Player {} used Totem of Fire", player.getName().getString());

        // Grant advancement if player is on server
        if (player instanceof ServerPlayerEntity serverPlayer) {
            Criteria.USED_TOTEM.trigger(serverPlayer, totemStack);
            serverPlayer.incrementStat(Stats.USED.getOrCreateStat(totemStack.getItem()));
        }

        return false; // Prevent death
    }

    /**
     * Handle Totem of Keep activation (single use). Totem ini pop selayaknya
     * totem biasa (revive di tempat), lalu SEKALIGUS mengaktifkan status
     * "Inventory Keep" untuk pemain ini. Status tersebut berlaku untuk SATU KALI
     * kematian berikutnya saja: pada kematian itu inventory pemain tidak akan
     * drop, tapi setelah itu status langsung habis (harus pop Totem of Keep
     * lain lagi untuk mengaktifkannya kembali).
     */
    private static boolean handleKeepTotem(PlayerEntity player, ItemStack totemStack, Hand hand) {
        // Activate base totem effects (revive: health=1, clear effects, regen + absorption)
        activateBaseTotemEffects(player);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 800, 0)); // 40 seconds

        // Aktifkan status Inventory Keep untuk SATU KALI kematian berikutnya
        keepInventoryArmed.add(player.getUuid());

        // Consume the totem (single use)
        totemStack.decrement(1);

        player.sendMessage(
                Text.literal("Totem of Keep saved you! ")
                        .formatted(Formatting.YELLOW, Formatting.BOLD)
                        .append(Text.literal("Inventory Keep armed for your next death!")
                                .formatted(Formatting.GOLD)),
                true // Action bar
        );

        MoreTotem.LOGGER.info("Player {} used Totem of Keep; Inventory Keep armed for next death",
                player.getName().getString());

        // Grant advancement if player is on server
        if (player instanceof ServerPlayerEntity serverPlayer) {
            Criteria.USED_TOTEM.trigger(serverPlayer, totemStack);
            serverPlayer.incrementStat(Stats.USED.getOrCreateStat(totemStack.getItem()));
        }

        return false; // Prevent death
    }

    /**
     * Handle Totem of Resistance activation (single use, Resistance 30s)
     */
    private static boolean handleResistanceTotem(PlayerEntity player, ItemStack totemStack, Hand hand) {
        // Activate base totem effects (revive) + Resistance 30 seconds
        activateBaseTotemEffects(player);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 1800, 0)); // 30 seconds

        // Consume the totem (single use)
        totemStack.decrement(1);

        player.sendMessage(
                Text.literal("Totem of Resistance saved you! ")
                        .formatted(Formatting.YELLOW, Formatting.BOLD)
                        .append(Text.literal("Resistance for 1m 30s")
                                .formatted(Formatting.GOLD)),
                true // Action bar
        );

        MoreTotem.LOGGER.info("Player {} used Totem of Resistance", player.getName().getString());

        // Grant advancement if player is on server
        if (player instanceof ServerPlayerEntity serverPlayer) {
            Criteria.USED_TOTEM.trigger(serverPlayer, totemStack);
            serverPlayer.incrementStat(Stats.USED.getOrCreateStat(totemStack.getItem()));
        }

        return false; // Prevent death
    }

    /**
     * Handle Totem of Regen activation (single use, Regeneration 1 menit 30 detik)
     */
    private static boolean handleRegenTotem(PlayerEntity player, ItemStack totemStack, Hand hand) {
        // Activate base totem effects (revive) + Regeneration 1 menit 30 detik (1800 ticks)
        activateBaseTotemEffects(player);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 1800, 1)); // 1m 30s

        // Consume the totem (single use)
        totemStack.decrement(1);

        player.sendMessage(
                Text.literal("Totem of Regen saved you! ")
                        .formatted(Formatting.YELLOW, Formatting.BOLD)
                        .append(Text.literal("Regeneration for 1m 30s")
                                .formatted(Formatting.GOLD)),
                true // Action bar
        );

        MoreTotem.LOGGER.info("Player {} used Totem of Regen", player.getName().getString());

        // Grant advancement if player is on server
        if (player instanceof ServerPlayerEntity serverPlayer) {
            Criteria.USED_TOTEM.trigger(serverPlayer, totemStack);
            serverPlayer.incrementStat(Stats.USED.getOrCreateStat(totemStack.getItem()));
        }

        return false; // Prevent death
    }

    /**
     * Handle Totem of Breathing activation (single use, Water Breathing 1 menit 30 detik)
     */
    private static boolean handleBreathingTotem(PlayerEntity player, ItemStack totemStack, Hand hand) {
        // Activate base totem effects (revive) + Water Breathing 1 menit 30 detik (1800 ticks)
        activateBaseTotemEffects(player);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.WATER_BREATHING, 1800, 0)); // 1m 30s

        // Consume the totem (single use)
        totemStack.decrement(1);

        player.sendMessage(
                Text.literal("Totem of Breathing saved you! ")
                        .formatted(Formatting.YELLOW, Formatting.BOLD)
                        .append(Text.literal("Water Breathing for 1m 30s")
                                .formatted(Formatting.GOLD)),
                true // Action bar
        );

        MoreTotem.LOGGER.info("Player {} used Totem of Breathing", player.getName().getString());

        // Grant advancement if player is on server
        if (player instanceof ServerPlayerEntity serverPlayer) {
            Criteria.USED_TOTEM.trigger(serverPlayer, totemStack);
            serverPlayer.incrementStat(Stats.USED.getOrCreateStat(totemStack.getItem()));
        }

        return false; // Prevent death
    }

    /**
     * Handle Totem of Freeze activation (single use). Saat pop, semua mob
     * dalam radius 5 block di sekeliling pemain (360 derajat: depan,
     * belakang, kiri, kanan) langsung dibekukan total (tidak bisa bergerak
     * sama sekali) selama 10 detik, lengkap dengan balok es yang menyelimuti
     * seluruh tubuh mob tersebut sebagai efek visual.
     */
    private static boolean handleFreezeTotem(PlayerEntity player, ItemStack totemStack, Hand hand) {
        // Activate base totem effects (revive: health=1, clear effects, regen + absorption)
        activateBaseTotemEffects(player);

        // Bekukan semua mob di sekitar pemain
        int frozenCount = triggerFreezeBurst(player);

        // Consume the totem (single use)
        totemStack.decrement(1);

        player.sendMessage(
                Text.literal("Totem of Freeze saved you! ")
                        .formatted(Formatting.YELLOW, Formatting.BOLD)
                        .append(Text.literal("Nearby mobs are frozen solid for 10s")
                                .formatted(Formatting.GOLD)),
                true // Action bar
        );

        MoreTotem.LOGGER.info("Player {} used Totem of Freeze, froze {} nearby mob(s)",
                player.getName().getString(), frozenCount);

        // Grant advancement if player is on server
        if (player instanceof ServerPlayerEntity serverPlayer) {
            Criteria.USED_TOTEM.trigger(serverPlayer, totemStack);
            serverPlayer.incrementStat(Stats.USED.getOrCreateStat(totemStack.getItem()));
        }

        return false; // Prevent death
    }

    /**
     * Handle Totem of Immunity activation (single use). Totem ini pop
     * selayaknya totem biasa (revive: health=1, Regeneration + Absorption,
     * suara & animasi totem), TAPI ia TIDAK memakai
     * {@link #activateBaseTotemEffects(PlayerEntity)} apa adanya karena
     * method itu memanggil player.clearStatusEffects() yang akan menghapus
     * SEMUA status effect (baik positive maupun negative). Totem of Immunity
     * hanya boleh menghapus status effect yang NEGATIVE/HARMFUL saja - status
     * effect positive/beneficial yang sedang aktif pada pemain harus tetap
     * dipertahankan.
     * <p>
     * Jika pemain tidak sedang terkena effect negative apapun, totem tetap
     * pop seperti biasa (revive) tanpa ada tambahan efek/pesan khusus lain.
     */
    private static boolean handleImmunityTotem(PlayerEntity player, ItemStack totemStack, Hand hand) {
        // Revive pemain (health=1), sama seperti totem pada umumnya
        player.setHealth(1.0F);

        // Hapus HANYA status effect negative (harmful) yang sedang aktif.
        // Status effect positive/beneficial (mis. Speed, Strength, dll) TIDAK disentuh.
        int negativeEffectsRemoved = clearAllNegativeStatusEffects(player);

        // Beneficial totem effects standar (sama seperti totem lain), tidak
        // menimpa status effect positive yang sudah ada karena addStatusEffect
        // pada Regeneration/Absorption di sini hanya akan menambah/menimpa
        // effect Regeneration & Absorption itu sendiri, bukan effect lain.
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 900, 1)); // 45 detik Regeneration II
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 100, 1));    // 5 detik Absorption II

        // Suara & animasi pop totem (sama seperti base totem effect lainnya)
        player.getEntityWorld().sendEntityStatus(player, (byte) 35); // Totem particle animation
        player.getEntityWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ITEM_TOTEM_USE, SoundCategory.PLAYERS, 1.0F, 1.0F);

        // Consume the totem (single use)
        totemStack.decrement(1);

        if (negativeEffectsRemoved > 0) {
            player.sendMessage(
                    Text.literal("Totem of Immunity saved you! ")
                            .formatted(Formatting.YELLOW, Formatting.BOLD)
                            .append(Text.literal("All negative effects cleansed!")
                                    .formatted(Formatting.GOLD)),
                    true // Action bar
            );
        } else {
            player.sendMessage(
                    Text.literal("Totem of Immunity saved you!")
                            .formatted(Formatting.YELLOW, Formatting.BOLD),
                    true // Action bar
            );
        }

        MoreTotem.LOGGER.info("Player {} used Totem of Immunity, cleansed {} negative effect(s)",
                player.getName().getString(), negativeEffectsRemoved);

        // Grant advancement if player is on server
        if (player instanceof ServerPlayerEntity serverPlayer) {
            Criteria.USED_TOTEM.trigger(serverPlayer, totemStack);
            serverPlayer.incrementStat(Stats.USED.getOrCreateStat(totemStack.getItem()));
        }

        return false; // Prevent death
    }

    /**
     * Menghapus semua status effect yang berkategori HARMFUL (negative) dari
     * pemain, tanpa menyentuh status effect BENEFICIAL maupun NEUTRAL.
     * Berlaku untuk SEMUA effect negative bawaan vanilla Minecraft (Poison,
     * Wither, Weakness, Slowness, Mining Fatigue, Instant Damage, Nausea,
     * Blindness, Hunger, Unluck, Levitation, Bad Omen, Darkness, Infested,
     * Oozing, Raid Omen, Trial Omen, Weaving, Wind Charged, dll) karena
     * pengecekannya berdasarkan kategori resmi effect tersebut, bukan
     * daftar manual - sehingga tetap berlaku otomatis untuk effect negative
     * baru yang mungkin ditambahkan Mojang/mod lain di kemudian hari.
     * Mengembalikan jumlah effect negative yang berhasil dihapus.
     */
    private static int clearAllNegativeStatusEffects(PlayerEntity player) {
        List<RegistryEntry<StatusEffect>> negativeEffects = new ArrayList<>();

        for (StatusEffectInstance instance : player.getStatusEffects()) {
            RegistryEntry<StatusEffect> effectType = instance.getEffectType();
            if (effectType.value().getCategory() == StatusEffectCategory.HARMFUL) {
                negativeEffects.add(effectType);
            }
        }

        for (RegistryEntry<StatusEffect> effectType : negativeEffects) {
            player.removeStatusEffect(effectType);
        }

        return negativeEffects.size();
    }

    /**
     * Handle Totem of Ender activation (single use). Totem ini pop selayaknya
     * totem biasa (revive: health=1, clear effects, Regeneration + Absorption,
     * suara & animasi totem), lalu SEKALIGUS menenangkan (pacify) semua
     * Enderman yang sedang marah/menyerang di sekitar pemain dalam radius
     * {@link #ENDER_PACIFY_RADIUS} block - status marahnya (angry) dan target
     * serangannya langsung direset, jadi Enderman tersebut berhenti menyerang
     * dan kembali netral. Ini hanya berlaku SEKALI saat totem pop; jika
     * Enderman yang sama diserang lagi atau ditatap matanya setelah itu, ia
     * akan marah kembali seperti perilaku vanilla biasa.
     */
    private static boolean handleEnderTotem(PlayerEntity player, ItemStack totemStack, Hand hand) {
        // Activate base totem effects (revive: health=1, clear effects, regen + absorption)
        activateBaseTotemEffects(player);

        // Tenangkan semua Enderman yang sedang marah/menyerang di sekitar pemain
        int pacifiedCount = pacifyNearbyEndermen(player);

        // Consume the totem (single use)
        totemStack.decrement(1);

        if (pacifiedCount > 0) {
            player.sendMessage(
                    Text.literal("Totem of Ender saved you! ")
                            .formatted(Formatting.YELLOW, Formatting.BOLD)
                            .append(Text.literal("Nearby Endermen have calmed down")
                                    .formatted(Formatting.GOLD)),
                    true // Action bar
            );
        } else {
            player.sendMessage(
                    Text.literal("Totem of Ender saved you!")
                            .formatted(Formatting.YELLOW, Formatting.BOLD),
                    true // Action bar
            );
        }

        MoreTotem.LOGGER.info("Player {} used Totem of Ender, pacified {} nearby Enderman/Endermen",
                player.getName().getString(), pacifiedCount);

        // Grant advancement if player is on server
        if (player instanceof ServerPlayerEntity serverPlayer) {
            Criteria.USED_TOTEM.trigger(serverPlayer, totemStack);
            serverPlayer.incrementStat(Stats.USED.getOrCreateStat(totemStack.getItem()));
        }

        return false; // Prevent death
    }

    /**
     * Mencari semua Enderman dalam radius ENDER_PACIFY_RADIUS di sekitar
     * pemain yang sedang marah (angry) dan/atau sedang menargetkan pemain,
     * lalu mereset status tersebut supaya Enderman kembali netral (berhenti
     * menyerang). Enderman yang memang sudah netral dari awal tidak diubah
     * apa-apa. Mengembalikan jumlah Enderman yang berhasil ditenangkan.
     */
    private static int pacifyNearbyEndermen(PlayerEntity player) {
        World world = player.getEntityWorld();

        List<EndermanEntity> nearbyEndermen = world.getEntitiesByClass(
                EndermanEntity.class,
                player.getBoundingBox().expand(ENDER_PACIFY_RADIUS),
                EndermanEntity::isAlive
        );

        int pacifiedCount = 0;
        for (EndermanEntity enderman : nearbyEndermen) {
            boolean wasAngry = enderman.isAngry();
            boolean wasTargetingPlayer = enderman.getTarget() == player;

            if (wasAngry || wasTargetingPlayer) {
                enderman.setTarget(null);
                enderman.setAngerTime(0);
                enderman.setAngryAt(null);
                pacifiedCount++;
            }
        }

        return pacifiedCount;
    }

    /**
     * Mencari semua mob dalam radius FREEZE_RADIUS (360 derajat) di sekitar
     * pemain, lalu membekukan masing-masing mob tersebut. Juga memunculkan
     * partikel & suara "ledakan frost" di posisi pemain sebagai umpan balik
     * visual/audio bahwa totem baru saja pop.
     * Mengembalikan jumlah mob yang berhasil dibekukan.
     */
    private static int triggerFreezeBurst(PlayerEntity player) {
        World world = player.getEntityWorld();

        if (!(world instanceof ServerWorld serverWorld)) {
            return 0;
        }

        Vec3d center = player.getEntityPos();

        // Kotak pencarian: 5 block ke segala arah (depan, belakang, kiri, kanan, atas, bawah)
        Box searchBox = new Box(center, center).expand(FREEZE_RADIUS);
        List<Entity> nearbyEntities = world.getOtherEntities(player, searchBox);

        int frozenCount = 0;
        for (Entity entity : nearbyEntities) {
            if (!(entity instanceof MobEntity mob) || !mob.isAlive()) {
                continue;
            }

            double distance = mob.getEntityPos().distanceTo(center);
            if (distance > FREEZE_RADIUS) {
                continue;
            }

            freezeMob(serverWorld, mob);
            frozenCount++;
        }

        // Partikel & suara "ledakan frost" di sekitar pemain
        serverWorld.spawnParticles(ParticleTypes.SNOWFLAKE, center.x, center.y + 1, center.z, 80,
                FREEZE_RADIUS * 0.5, 1.0, FREEZE_RADIUS * 0.5, 0.02);
        serverWorld.spawnParticles(ParticleTypes.CLOUD, center.x, center.y + 1, center.z, 30,
                FREEZE_RADIUS * 0.3, 0.5, FREEZE_RADIUS * 0.3, 0.01);

        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLOCK_GLASS_PLACE, SoundCategory.PLAYERS, 1.0f, 0.7f);
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.PLAYERS, 1.0f, 0.5f);

        return frozenCount;
    }

    /**
     * Membekukan satu mob: mematikan AI-nya, menghentikan pergerakannya,
     * menyelimuti tubuhnya dengan balok es (display entity) yang ukurannya
     * menyesuaikan besar tubuh mob tersebut, lalu mendaftarkan mob tersebut
     * ke peta pelacakan supaya statusnya terus dijaga (dan balok esnya terus
     * mengikuti posisinya) setiap tick sampai durasi habis.
     */
    private static void freezeMob(ServerWorld world, MobEntity mob) {
        UUID mobUuid = mob.getUuid();

        // PENTING (fix bug balok es menumpuk): kalau mob ini SUDAH sedang
        // di-freeze sebelumnya (misalnya kena Totem of Freeze lagi sebelum
        // durasi freeze yang lama habis / cooldown belum habis), balok es
        // yang LAMA harus dibongkar dulu SEBELUM data yang baru dipasang.
        //
        // Sebelumnya, frozenMobs.put(...) langsung MENIMPA (overwrite) entry
        // lama tanpa membongkar balok es lama itu dulu. Akibatnya referensi ke
        // balok es lama hilang begitu saja (tidak ada lagi yang menyimpan
        // UUID-nya), sehingga balok tersebut jadi "yatim piatu" (orphan) dan
        // tidak akan PERNAH dihapus oleh siapa pun lagi -> inilah penyebab
        // balok es menumpuk terus-menerus tiap kali mob yang sama di-freeze
        // ulang sebelum freeze sebelumnya selesai.
        FrozenMobData previousData = frozenMobs.get(mobUuid);
        if (previousData != null) {
            discardDisplays(world, previousData.displays);
        }

        mob.setAiDisabled(true);
        mob.setVelocity(Vec3d.ZERO);
        mob.velocityModified = true;

        List<FrozenDisplay> displays = spawnFreezeDisplays(world, mob);

        frozenMobs.put(mobUuid, new FrozenMobData(world.getRegistryKey(), displays, FREEZE_DURATION_TICKS));

        // Partikel es langsung di tubuh mob supaya efeknya terasa seketika
        world.spawnParticles(ParticleTypes.SNOWFLAKE,
                mob.getX(), mob.getY() + mob.getHeight() / 2.0, mob.getZ(),
                25, mob.getWidth() / 2.0, mob.getHeight() / 2.0, mob.getWidth() / 2.0, 0.01);
    }

    /**
     * Menghitung ukuran grid balok es (lebar/panjang x tinggi) yang dibutuhkan
     * supaya balok es benar-benar menutupi SELURUH badan mob, menyesuaikan
     * lebar (getWidth) dan tinggi (getHeight) mob tersebut. Contoh: Zombie
     * (sempit & tinggi seperti pemain) akan menghasilkan grid 1x2x1, sedangkan
     * mob yang lebih lebar seperti Cow/Ravager akan menghasilkan grid yang
     * lebih lebar ke samping (2x..x2) sesuai ukuran aslinya.
     */
    private static int freezeBlocksSide(LivingEntity mob) {
        return Math.max(1, (int) Math.ceil(mob.getWidth()));
    }

    private static int freezeBlocksHigh(LivingEntity mob) {
        return Math.max(1, (int) Math.ceil(mob.getHeight()));
    }

    /**
     * Memunculkan grid block display entity (balok Ice) yang disusun
     * horizontal (lebar x panjang) & vertikal (tinggi) supaya menyelimuti
     * SELURUH badan mob, terpusat pada posisi mob. Mengembalikan daftar
     * FrozenDisplay (UUID + offset relatif) yang berhasil dimunculkan, supaya
     * bisa terus diikuti & dihapus lagi belakangan.
     */
    private static List<FrozenDisplay> spawnFreezeDisplays(ServerWorld world, MobEntity mob) {
        List<FrozenDisplay> displays = new ArrayList<>();

        // Ukuran grid balok es menyesuaikan lebar & tinggi tubuh mob, supaya
        // seluruh badannya (misalnya zombie yang tinggi, atau mob yang lebih
        // lebar) tertutup sepenuhnya oleh balok es.
        int blocksSide = freezeBlocksSide(mob);
        int blocksHigh = freezeBlocksHigh(mob);

        // Balok display di-anchor dari pojok (x, y, z), jadi digeser supaya
        // grid balok tetap terpusat di tengah tubuh mob
        double baseX = mob.getX() - (blocksSide / 2.0);
        double baseY = mob.getY();
        double baseZ = mob.getZ() - (blocksSide / 2.0);

        for (int by = 0; by < blocksHigh; by++) {
            for (int bx = 0; bx < blocksSide; bx++) {
                for (int bz = 0; bz < blocksSide; bz++) {
                    DisplayEntity.BlockDisplayEntity display = EntityType.BLOCK_DISPLAY.create(world, SpawnReason.TRIGGERED);
                    if (display == null) {
                        continue;
                    }

                    display.setBlockState(FREEZE_BLOCK_STATE);
                    display.refreshPositionAndAngles(baseX + bx, baseY + by, baseZ + bz, 0f, 0f);
                    world.spawnEntity(display);

                    displays.add(new FrozenDisplay(display.getUuid(), bx, by, bz));
                }
            }
        }

        return displays;
    }

    /**
     * Menggeser posisi seluruh balok es (display entity) milik satu mob agar
     * tetap menempel & terpusat pada posisi mob tersebut setiap tick, dengan
     * susunan grid yang sama seperti saat pertama kali dimunculkan.
     */
    private static void updateFreezeDisplayPositions(ServerWorld world, FrozenMobData data, LivingEntity mob) {
        int blocksSide = freezeBlocksSide(mob);
        double baseX = mob.getX() - (blocksSide / 2.0);
        double baseY = mob.getY();
        double baseZ = mob.getZ() - (blocksSide / 2.0);

        for (FrozenDisplay frozenDisplay : data.displays) {
            Entity display = world.getEntity(frozenDisplay.entityUuid);
            if (display != null) {
                display.refreshPositionAndAngles(
                        baseX + frozenDisplay.offsetX,
                        baseY + frozenDisplay.offsetY,
                        baseZ + frozenDisplay.offsetZ,
                        0f, 0f);
            }
        }
    }

    /**
     * Menghapus semua balok es (display entity) milik satu mob dari dunia,
     * dipanggil saat durasi freeze habis atau mob-nya sudah tidak valid lagi.
     */
    private static void removeFreezeDisplays(MinecraftServer server, FrozenMobData data) {
        ServerWorld world = server.getWorld(data.dimension);
        if (world == null) {
            return;
        }

        discardDisplays(world, data.displays);
    }

    /**
     * Membongkar (discard) satu set balok es (display entity) dari dunia.
     * Dipakai baik saat freeze selesai/mob mati (removeFreezeDisplays) maupun
     * saat mob yang sama kena freeze ULANG sebelum freeze sebelumnya habis
     * (freezeMob), supaya balok es LAMA tidak pernah tersisa/menumpuk di dunia.
     */
    private static void discardDisplays(ServerWorld world, List<FrozenDisplay> displays) {
        for (FrozenDisplay frozenDisplay : displays) {
            Entity display = world.getEntity(frozenDisplay.entityUuid);
            if (display != null) {
                display.discard();
            }
        }
    }

    /**
     * Handle Totem of Explosion activation (single use, TNT-like explosion
     * around the player that never damages or knocks back the player itself)
     */
    private static boolean handleExplosionTotem(PlayerEntity player, ItemStack totemStack, Hand hand) {
        // Activate base totem effects (revive: health=1, clear effects, regen + absorption)
        activateBaseTotemEffects(player);

        // Trigger a safe explosion (blocks & other entities affected, player is untouched)
        triggerSafeExplosion(player);

        // Consume the totem (single use)
        totemStack.decrement(1);

        player.sendMessage(
                Text.literal("Totem of Explosion saved you! ")
                        .formatted(Formatting.YELLOW, Formatting.BOLD)
                        .append(Text.literal("Boom!")
                                .formatted(Formatting.GOLD)),
                true // Action bar
        );

        MoreTotem.LOGGER.info("Player {} used Totem of Explosion", player.getName().getString());

        // Grant advancement if player is on server
        if (player instanceof ServerPlayerEntity serverPlayer) {
            Criteria.USED_TOTEM.trigger(serverPlayer, totemStack);
            serverPlayer.incrementStat(Stats.USED.getOrCreateStat(totemStack.getItem()));
        }

        return false; // Prevent death
    }

    /**
     * Handle Totem of Thunder activation (single use, strikes nearby mobs
     * with lightning, or 3 random bolts if no mobs are around; never
     * damages the player itself)
     */
    private static boolean handleThunderTotem(PlayerEntity player, ItemStack totemStack, Hand hand) {
        // Activate base totem effects (revive: health=1, clear effects, regen + absorption)
        activateBaseTotemEffects(player);

        // Trigger safe lightning strikes (mobs affected, player is untouched)
        triggerSafeThunder(player);

        // Consume the totem (single use)
        totemStack.decrement(1);

        player.sendMessage(
                Text.literal("Totem of Thunder saved you! ")
                        .formatted(Formatting.YELLOW, Formatting.BOLD)
                        .append(Text.literal("Zap!")
                                .formatted(Formatting.GOLD)),
                true // Action bar
        );

        MoreTotem.LOGGER.info("Player {} used Totem of Thunder", player.getName().getString());

        // Grant advancement if player is on server
        if (player instanceof ServerPlayerEntity serverPlayer) {
            Criteria.USED_TOTEM.trigger(serverPlayer, totemStack);
            serverPlayer.incrementStat(Stats.USED.getOrCreateStat(totemStack.getItem()));
        }

        return false; // Prevent death
    }

    /**
     * Handle Totem of Shockwave activation (single use, 360° push around the
     * player regardless of whether any mobs are nearby; never affects the
     * player who triggered it)
     */
    private static boolean handleShockwaveTotem(PlayerEntity player, ItemStack totemStack, Hand hand) {
        // Activate base totem effects (revive: health=1, clear effects, regen + absorption)
        activateBaseTotemEffects(player);

        // Trigger the 360° shockwave push (player itself is never pushed)
        triggerShockwave(player);

        // Consume the totem (single use)
        totemStack.decrement(1);

        player.sendMessage(
                Text.literal("Totem of Shockwave saved you! ")
                        .formatted(Formatting.YELLOW, Formatting.BOLD)
                        .append(Text.literal("Boom!")
                                .formatted(Formatting.GOLD)),
                true // Action bar
        );

        MoreTotem.LOGGER.info("Player {} used Totem of Shockwave", player.getName().getString());

        // Grant advancement if player is on server
        if (player instanceof ServerPlayerEntity serverPlayer) {
            Criteria.USED_TOTEM.trigger(serverPlayer, totemStack);
            serverPlayer.incrementStat(Stats.USED.getOrCreateStat(totemStack.getItem()));
        }

        return false; // Prevent death
    }

    /**
     * Handle Totem of Homecoming activation (single use). Totem di-pop seperti
     * totem biasa (revive: health=1, clear effects, regen + absorption), lalu
     * pemain langsung diteleportasikan ke titik respawn terakhirnya — yaitu bed
     * atau respawn anchor terakhir yang ia pakai untuk mengatur ulang titik
     * spawn-nya, di dimensi manapun titik itu berada (bisa berbeda dari dimensi
     * tempat pemain mati). Posisi presisi & aman dicari ulang lewat
     * ServerPlayerEntity#getRespawnTarget, persis seperti perhitungan yang
     * dipakai game untuk respawn normal setelah kematian, supaya pemain tidak
     * muncul menyatu di dalam block.
     *
     * Jika pemain belum pernah mengatur titik respawn sama sekali, ATAU titik
     * yang tercatat sudah tidak valid lagi (misalnya bed/anchor-nya sudah hancur
     * atau diganti oleh block lain), pemain akan diteleportasikan ke world spawn
     * dimensi saat ini sebagai fallback, dan totem tetap menyelamatkan pemain.
     */
    private static boolean handleHomecomingTotem(PlayerEntity player, ItemStack totemStack, Hand hand) {
        // Activate base totem effects (revive: health=1, clear effects, regen + absorption)
        activateBaseTotemEffects(player);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 800, 0)); // 40 seconds

        if (player instanceof ServerPlayerEntity serverPlayer) {
            teleportToHomecomingPoint(serverPlayer);
        }

        // Consume the totem (single use)
        totemStack.decrement(1);

        // Grant advancement if player is on server
        if (player instanceof ServerPlayerEntity serverPlayer) {
            Criteria.USED_TOTEM.trigger(serverPlayer, totemStack);
            serverPlayer.incrementStat(Stats.USED.getOrCreateStat(totemStack.getItem()));
        }

        return false; // Prevent death
    }

    /**
     * Mencari titik respawn (bed/respawn anchor) terakhir milik pemain lalu
     * men-teleportasikannya ke sana. Memakai ServerPlayerEntity#getRespawnTarget,
     * method bawaan yang SAMA PERSIS dipakai vanilla saat pemain respawn normal
     * setelah mati — jadi otomatis mencari posisi presisi & aman di sekitar
     * bed/respawn anchor terakhir, dan otomatis fallback ke world spawn kalau
     * pemain belum pernah mengatur titik respawn atau titik itu sudah tidak
     * valid lagi (misalnya block-nya sudah hancur/berubah).
     */
    private static void teleportToHomecomingPoint(ServerPlayerEntity player) {
        TeleportTarget target = player.getRespawnTarget(true, TeleportTarget.NO_OP);

        performHomecomingTeleport(player, target.world(), target.position(), target.yaw());

        if (!target.missingRespawnBlock()) {
            player.sendMessage(
                    Text.literal("Totem of Homecoming saved you! ")
                            .formatted(Formatting.YELLOW, Formatting.BOLD)
                            .append(Text.literal("Teleported to your last respawn point!")
                                    .formatted(Formatting.GOLD)),
                    true // Action bar
            );

            MoreTotem.LOGGER.info("Player {} used Totem of Homecoming and teleported to their last respawn point",
                    player.getName().getString());
        } else {
            player.sendMessage(
                    Text.literal("Totem of Homecoming saved you! ")
                            .formatted(Formatting.YELLOW, Formatting.BOLD)
                            .append(Text.literal("No respawn point found, sent to world spawn")
                                    .formatted(Formatting.GOLD)),
                    true // Action bar
            );

            MoreTotem.LOGGER.info("Player {} used Totem of Homecoming but had no valid respawn point; sent to world spawn",
                    player.getName().getString());
        }
    }

    /**
     * Melakukan teleport aktual ke titik tujuan (di dimensi manapun), lalu
     * mereset fallDistance & velocity supaya pemain tidak kena fall damage
     * susulan, dan menambahkan efek visual & suara kedatangan.
     */
    private static void performHomecomingTeleport(ServerPlayerEntity player, ServerWorld destWorld,
                                                  Vec3d pos, float yaw) {
        if (destWorld == player.getEntityWorld()) {
            // Tujuan ada di dimensi yang SAMA -> teleport biasa, langsung tersinkronisasi ke client
            player.networkHandler.requestTeleport(pos.x, pos.y, pos.z, yaw, player.getPitch());
        } else {
            // Tujuan ada di DIMENSI LAIN -> pindahkan pemain ke dimensi tersebut dulu
            player.teleportTo(new TeleportTarget(
                    destWorld,
                    pos,
                    Vec3d.ZERO,
                    yaw,
                    player.getPitch(),
                    TeleportTarget.NO_OP
            ));
        }

        // PENTING: reset fallDistance & velocity setelah teleport, supaya fallDistance yang
        // sudah menumpuk sebelum totem pop tidak menyebabkan fall damage susulan di posisi baru.
        player.fallDistance = 0.0F;
        player.setVelocity(Vec3d.ZERO);
        player.velocityModified = true;

        destWorld.spawnParticles(ParticleTypes.END_ROD, pos.x, pos.y + 1, pos.z,
                40, 0.4, 0.4, 0.4, 0.05);
        destWorld.playSound(null, pos.x, pos.y, pos.z,
                SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.0f, 1.0f);
    }

    /**
     * Handle Totem of the Void activation. Jika kematian disebabkan oleh jatuh
     * ke Void (di Overworld ataupun The End), totem ini men-teleport pemain
     * kembali ke posisi pijakan terakhir sebelum ia jatuh ke Void. Jika
     * kematian disebabkan hal lain, totem ini bekerja seperti totem biasa
     * (revive di tempat, tanpa teleport khusus).
     */
    private static boolean handleVoidTotem(PlayerEntity player, ItemStack totemStack, Hand hand, DamageSource damageSource) {
        // Activate base totem effects (revive: health=1, clear effects, regen + absorption)
        activateBaseTotemEffects(player);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 600, 0)); // 30 seconds

        boolean isVoidDeath = damageSource.isOf(DamageTypes.OUT_OF_WORLD);

        if (isVoidDeath && player instanceof ServerPlayerEntity serverPlayer
                && player.getEntityWorld() instanceof ServerWorld serverWorld) {
            GroundPosition ground = lastGroundPositions.get(player.getUuid());

            if (ground != null && ground.dimension.equals(serverWorld.getRegistryKey())) {
                Vec3d pos = ground.pos;

                serverPlayer.networkHandler.requestTeleport(pos.x, pos.y + 0.1, pos.z,
                        player.getYaw(), player.getPitch());

                // PENTING: reset fallDistance & velocity setelah teleport.
                // Tanpa ini, fallDistance yang sudah menumpuk selama jatuh ke Void
                // (bisa ratusan block) tetap tersimpan, sehingga begitu pemain
                // "mendarat" di posisi baru, game menghitung fall damage dari
                // fallDistance lama tersebut dan membunuh pemain lagi (dengan
                // pesan kematian "fall damage") walaupun sudah berhasil diselamatkan
                // dan diteleport oleh totem.
                serverPlayer.fallDistance = 0.0F;
                serverPlayer.setVelocity(Vec3d.ZERO);
                serverPlayer.velocityModified = true;

                serverWorld.spawnParticles(ParticleTypes.END_ROD, pos.x, pos.y + 0.5, pos.z,
                        40, 0.4, 0.4, 0.4, 0.05);
                serverWorld.playSound(null, pos.x, pos.y, pos.z,
                        SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.0f, 1.0f);

                player.sendMessage(
                        Text.literal("Totem of the Void saved you! ")
                                .formatted(Formatting.YELLOW, Formatting.BOLD)
                                .append(Text.literal("Teleported back to solid ground!")
                                        .formatted(Formatting.GOLD)),
                        true // Action bar
                );

                MoreTotem.LOGGER.info("Player {} used Totem of the Void, teleported back to last ground position",
                        player.getName().getString());
            } else {
                // Tidak ada posisi pijakan yang tercatat (kasus langka): kirim ke posisi aman sebagai fallback.
                //
                // Catatan penting: sejak MC 1.21.9, Mojang merombak total sistem world-spawn
                // (/setworldspawn & /spawnpoint sekarang mendukung dimensi + arah pandang penuh),
                // sehingga method lama seperti World#getSpawnPos() / WorldProperties#getSpawnPos() /
                // ServerWorldProperties#getSpawnPos() sudah tidak bisa dipakai lagi dan nama
                // penggantinya belum bisa dipastikan tanpa membuka langsung sumber ter-decompile
                // versi 1.21.9 kamu. Supaya tidak menebak-nebak nama method yang salah lagi, fallback
                // di bawah ini dihitung sendiri (posisi X=0, Z=0, lalu Y diambil dari permukaan
                // tertinggi/heightmap) sehingga TIDAK bergantung ke API spawn point yang berubah itu.
                //
                // Kalau kamu mau posisi ini persis sama dengan /setworldspawn milikmu, ketik
                // "serverWorld.getLevelProperties()." di IDE dan lihat saran autocomplete-nya —
                // itu cara paling akurat untuk tahu nama method versi 1.21.9 kamu persis.
                int safeX = 0;
                int safeZ = 0;
                int safeY = serverWorld.getTopY(Heightmap.Type.MOTION_BLOCKING, safeX, safeZ);
                BlockPos spawnPos = new BlockPos(safeX, safeY, safeZ);

                serverPlayer.networkHandler.requestTeleport(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5,
                        player.getYaw(), player.getPitch());

                // Sama seperti cabang di atas: reset fallDistance & velocity supaya
                // tidak kena fall damage susulan setelah diteleport ke world spawn.
                serverPlayer.fallDistance = 0.0F;
                serverPlayer.setVelocity(Vec3d.ZERO);
                serverPlayer.velocityModified = true;

                player.sendMessage(
                        Text.literal("Totem of the Void saved you! ")
                                .formatted(Formatting.YELLOW, Formatting.BOLD)
                                .append(Text.literal("No ground recorded, sent to world spawn")
                                        .formatted(Formatting.GOLD)),
                        true // Action bar
                );

                MoreTotem.LOGGER.info("Player {} used Totem of the Void but no ground position was recorded; sent to world spawn",
                        player.getName().getString());
            }
        } else {
            // Bukan kematian karena Void: totem bekerja seperti totem biasa, tanpa teleport khusus
            player.sendMessage(
                    Text.literal("Totem of the Void saved you!")
                            .formatted(Formatting.YELLOW, Formatting.BOLD),
                    true // Action bar
            );

            MoreTotem.LOGGER.info("Player {} used Totem of the Void (non-Void death, acted as a normal totem)",
                    player.getName().getString());
        }

        // Consume the totem (single use)
        totemStack.decrement(1);

        // Grant advancement if player is on server
        if (player instanceof ServerPlayerEntity serverPlayer) {
            Criteria.USED_TOTEM.trigger(serverPlayer, totemStack);
            serverPlayer.incrementStat(Stats.USED.getOrCreateStat(totemStack.getItem()));
        }

        return false; // Prevent death
    }

    /**
     * Membuat ledakan seperti TNT di posisi pemain berdiri, tapi dipastikan
     * TIDAK mendamage maupun mendorong (knockback) pemain yang memicunya.
     * Block di sekitar tetap hancur dan entity lain di sekitar tetap kena damage,
     * persis seperti ledakan TNT/Creeper biasa.
     */
    private static void triggerSafeExplosion(PlayerEntity player) {
        World world = player.getEntityWorld();

        // Explosion hanya perlu dijalankan di sisi server
        if (world.isClient()) {
            return;
        }

        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();

        // Simpan state pemain sebelum ledakan, supaya bisa dikembalikan persis
        boolean wasInvulnerable = player.isInvulnerable();
        float healthBefore = player.getHealth();
        Vec3d velocityBefore = player.getVelocity();

        // Buat pemain kebal sementara agar damage ledakan tidak mengenainya sama sekali
        player.setInvulnerable(true);

        // Ledakan seperti TNT (power 4.0F, tanpa membuat api, menghancurkan block di sekitar)
        world.createExplosion(player, x, y, z, 4.0F, false, World.ExplosionSourceType.TNT);

        // Kembalikan health & velocity pemain persis seperti sebelum ledakan
        // (mencegah knockback / perubahan health akibat ledakan)
        player.setHealth(healthBefore);
        player.setVelocity(velocityBefore);
        player.velocityModified = true;

        // Kembalikan status invulnerable pemain seperti semula
        player.setInvulnerable(wasInvulnerable);
    }

    /**
     * Mencari mob (MobEntity) di sekitar pemain dan menyambarnya dengan petir satu per satu.
     * Jika tidak ada mob ditemukan dalam radius, membuat beberapa petir di posisi acak
     * di sekitar pemain. Pemain diberi kekebalan sementara terhadap damage petir
     * (lihat listener ALLOW_DAMAGE & thunderImmuneTicks) supaya tidak pernah kena damage,
     * meskipun berdiri dekat dengan mob/titik yang tersambar.
     */
    private static void triggerSafeThunder(PlayerEntity player) {
        World world = player.getEntityWorld();

        if (!(world instanceof ServerWorld serverWorld)) {
            return;
        }

        // Tandai pemain kebal sementara dari damage petir totem ini
        thunderImmuneTicks.put(player.getUuid(), THUNDER_IMMUNITY_DURATION_TICKS);

        // Cari semua mob hidup di sekitar pemain
        List<MobEntity> nearbyMobs = serverWorld.getEntitiesByClass(
                MobEntity.class,
                player.getBoundingBox().expand(THUNDER_SEARCH_RADIUS),
                MobEntity::isAlive
        );

        if (!nearbyMobs.isEmpty()) {
            for (MobEntity mob : nearbyMobs) {
                spawnLightningAt(serverWorld, mob.getX(), mob.getY(), mob.getZ());
            }
            MoreTotem.LOGGER.info("Totem of Thunder struck {} nearby mob(s)", nearbyMobs.size());
        } else {
            Random random = player.getRandom();
            for (int i = 0; i < THUNDER_RANDOM_BOLTS; i++) {
                double angle = random.nextDouble() * Math.PI * 2;
                double distance = THUNDER_RANDOM_MIN_DISTANCE
                        + random.nextDouble() * (THUNDER_RANDOM_MAX_DISTANCE - THUNDER_RANDOM_MIN_DISTANCE);
                double x = player.getX() + Math.cos(angle) * distance;
                double z = player.getZ() + Math.sin(angle) * distance;
                int y = serverWorld.getTopY(Heightmap.Type.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z));

                spawnLightningAt(serverWorld, x, y, z);
            }
            MoreTotem.LOGGER.info("Totem of Thunder found no nearby mobs, striking {} random bolt(s)",
                    THUNDER_RANDOM_BOLTS);
        }
    }

    /**
     * Spawn sebuah entity petir (LightningEntity) di posisi tertentu.
     */
    private static void spawnLightningAt(ServerWorld world, double x, double y, double z) {
        LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(world, SpawnReason.TRIGGERED);
        if (bolt == null) {
            return;
        }
        bolt.refreshPositionAfterTeleport(x, y, z);
        world.spawnEntity(bolt);
    }

    /**
     * Membuat shockwave 360 derajat di sekitar pemain: partikel cincin penuh
     * mengelilingi pemain (bukan cuma di depan), lalu mendorong semua entity
     * lain yang ada dalam radius menjauh dari pemain. Pemain sendiri TIDAK
     * pernah ikut terdorong ataupun kena damage (di-skip dari perhitungan).
     * Berjalan selalu, baik ada entity di sekitar ataupun tidak.
     */
    private static void triggerShockwave(PlayerEntity player) {
        World world = player.getEntityWorld();

        if (!(world instanceof ServerWorld serverWorld)) {
            return;
        }

        Vec3d center = player.getEntityPos();

        // Partikel cincin penuh 360 derajat mengelilingi pemain
        spawnShockwaveRingParticles(serverWorld, center);

        // Suara ledakan gelombang kejut
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.0f, 1.5f);
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ITEM_TRIDENT_RIPTIDE_1, SoundCategory.PLAYERS, 0.8f, 0.8f);

        // Cari semua entity lain (selain pemain) dalam radius shockwave
        Box searchBox = new Box(center, center).expand(SHOCKWAVE_RADIUS);
        List<Entity> nearbyEntities = world.getOtherEntities(player, searchBox);

        int affectedCount = 0;
        for (Entity entity : nearbyEntities) {
            if (!(entity instanceof LivingEntity livingEntity)) continue;

            double distance = entity.getEntityPos().distanceTo(center);
            if (distance > SHOCKWAVE_RADIUS) continue;

            double distanceFactor = 1.0 - (distance / SHOCKWAVE_RADIUS);
            applyRadialKnockback(livingEntity, center, SHOCKWAVE_KNOCKBACK_STRENGTH * distanceFactor);
            spawnHitParticles(serverWorld, livingEntity.getEntityPos());

            affectedCount++;
        }

        // Partikel dampak di tanah
        spawnGroundImpactParticles(serverWorld, center);

        MoreTotem.LOGGER.info("Totem of Shockwave pushed {} nearby entities", affectedCount);
    }

    /**
     * Mendorong target menjauh dari titik pusat (dipakai untuk Totem of Shockwave).
     */
    private static void applyRadialKnockback(LivingEntity target, Vec3d center, double strength) {
        Vec3d direction = target.getEntityPos().subtract(center);
        if (direction.lengthSquared() < 1.0E-4) {
            // Kalau posisinya persis sama (jarang terjadi), dorong ke arah acak
            direction = new Vec3d(target.getRandom().nextDouble() - 0.5, 0, target.getRandom().nextDouble() - 0.5);
        }
        direction = direction.normalize();

        Vec3d knockbackVelocity = direction.multiply(strength, 0.8, strength).add(0, 0.5, 0);
        target.setVelocity(target.getVelocity().add(knockbackVelocity));
        target.velocityModified = true;
    }

    // ============================================
    // SHOCKWAVE PARTICLES
    // ============================================

    private static void spawnShockwaveRingParticles(ServerWorld world, Vec3d center) {
        int particleCount = 50;
        double radius = SHOCKWAVE_RADIUS;

        for (int i = 0; i < particleCount; i++) {
            double angle = (2 * Math.PI * i) / particleCount;
            double x = center.x + radius * Math.cos(angle);
            double z = center.z + radius * Math.sin(angle);
            double y = center.y;

            world.spawnParticles(ParticleTypes.SWEEP_ATTACK, x, y, z, 1, 0, 0.1, 0, 0.0);
            world.spawnParticles(ParticleTypes.EXPLOSION, x, y, z, 1, 0, 0, 0, 0.0);
        }

        world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y, center.z, 1, 0, 0, 0, 0.0);
    }

    private static void spawnGroundImpactParticles(ServerWorld world, Vec3d center) {
        world.spawnParticles(ParticleTypes.CLOUD, center.x, center.y, center.z, 30,
                SHOCKWAVE_RADIUS * 0.3, 0.1, SHOCKWAVE_RADIUS * 0.3, 0.1);
        world.spawnParticles(ParticleTypes.POOF, center.x, center.y, center.z, 20,
                SHOCKWAVE_RADIUS * 0.2, 0.1, SHOCKWAVE_RADIUS * 0.2, 0.05);
    }

    private static void spawnHitParticles(ServerWorld world, Vec3d pos) {
        world.spawnParticles(ParticleTypes.CRIT, pos.x, pos.y + 1, pos.z, 5, 0.3, 0.5, 0.3, 0.1);
    }

    /**
     * Activate base totem effects (revive: health=1, clear effects, regen + absorption, sound & animation).
     * Efek Fire Resistance / Resistance / dll ditambahkan terpisah oleh masing-masing
     * handler totem, supaya durasinya tidak saling tertimpa (misalnya Totem of Fire
     * yang seharusnya 30 detik tidak tertimpa oleh Fire Resistance 40 detik).
     */
    private static void activateBaseTotemEffects(PlayerEntity player) {
        // Set health to 1 (like vanilla totem)
        player.setHealth(1.0F);

        // Clear harmful effects
        player.clearStatusEffects();

        // Apply beneficial effects (same as vanilla totem, minus Fire Resistance)
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 900, 1)); // 45 seconds Regeneration II
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 100, 1));    // 5 seconds Absorption II

        // Play totem sound and animation
        player.getEntityWorld().sendEntityStatus(player, (byte) 35); // Totem particle animation

        player.getEntityWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ITEM_TOTEM_USE, SoundCategory.PLAYERS, 1.0F, 1.0F);
    }
}