package io.redspace.ironsspellbooks.capabilities.magic;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.data.IronsDataStorage;
import io.redspace.ironsspellbooks.entity.spells.portal.PortalData;
import io.redspace.ironsspellbooks.entity.spells.portal.PortalEntity;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.Entity;
import io.redspace.ironsspellbooks.api.network.INBTSerializable;
import net.neoforged.neoforge.entity.PartEntity;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

//@EventBusSubscriber
public class PortalManager implements INBTSerializable<CompoundTag> {

    public static final PortalManager INSTANCE = new PortalManager();

    public final HashMap<UUID, HashMap<UUID, AtomicInteger>> cooldownLookup = new HashMap<>();
    private final HashMap<UUID, PortalData> portalLookup = new HashMap<>();
    private static final int cooldownTicks = 10;

    public PortalData getPortalData(PortalEntity portalEntity) {
        return portalLookup.get(portalEntity.getUUID());
    }

    public PortalData getPortalData(UUID portalId) {
        return portalLookup.get(portalId);
    }

    public void addPortalData(UUID portalEntityUUID, PortalData portalData) {
        portalLookup.put(portalEntityUUID, portalData);
        IronsDataStorage.INSTANCE.setDirty();
    }

    public void addPortalCooldown(Entity entity, UUID portalId) {
        var portalData = portalLookup.get(portalId);
        if (portalData == null) {
            return;
        }
        addDirectPortalCooldown(entity, portalData.getConnectedPortalUUID(portalId));
    }

    public void addDirectPortalCooldown(Entity entity, UUID portalId) {
        var playerMap = cooldownLookup.computeIfAbsent(portalId, k -> new HashMap<>());
        playerMap.put(entity.getUUID(), new AtomicInteger(cooldownTicks));
    }

    public boolean isEntityOnCooldown(Entity entity, UUID portalId) {
        var playerMap = cooldownLookup.get(portalId);

        return playerMap != null && playerMap.containsKey(entity.getUUID());
    }

    public boolean isPortalConnected(UUID portalID) {
        var portalData = portalLookup.get(portalID);
        if (portalData != null) {
            var connectedPortal = portalData.getConnectedPortalUUID(portalID);
            if (connectedPortal != null) {
                return true;
            }
        }
        return false;
    }

    public boolean canUsePortal(UUID portalId, Entity entityToTeleport) {
        var portalData = portalLookup.get(portalId);

        return !entityToTeleport.isPassenger() &&
                !(entityToTeleport instanceof PartEntity<?>) &&
                portalData != null &&
                portalData.portalEntityId1 != null &&
                portalData.portalEntityId2 != null &&
                !isEntityOnCooldown(entityToTeleport, portalId);
    }

    public boolean canUsePortal(PortalEntity portalEntity, Entity entity) {
        //IronsSpellbooks.LOGGER.debug("canUsePortal portal:{}, entity:{}", portalEntity.getUUID(), entity);
        if (portalEntity == null || entity == null) {
            return false;
        }
        return canUsePortal(portalEntity.getUUID(), entity);
    }

    public void processCooldownTick(UUID portalUUID, int delta) {
        var playerCooldownsForPortal = cooldownLookup.get(portalUUID);
        if (playerCooldownsForPortal != null) {
            playerCooldownsForPortal.entrySet()
                    .stream()
                    .filter(item -> item.getValue().addAndGet(delta) <= 0)
                    .toList()
                    .forEach(itemToRemove -> playerCooldownsForPortal.remove(itemToRemove.getKey()));
        }
    }

    public void processDelayCooldown(UUID portalUUID, UUID playerUUID, int delta) {
        var playerCooldownsForPortal = cooldownLookup.get(portalUUID);
        if (playerCooldownsForPortal != null) {
            var cooldown = playerCooldownsForPortal.get(playerUUID);
            if (cooldown != null) {
                cooldown.addAndGet(delta);
            }
        }
    }

    public void removePortalData(UUID portalUUID) {
        portalLookup.remove(portalUUID);
        cooldownLookup.remove(portalUUID);
        IronsDataStorage.INSTANCE.setDirty();
    }

    public void killPortal(UUID portalUUID, @Nullable UUID ownerUUID) {
        var removedPortalData = portalLookup.remove(portalUUID);

        if (removedPortalData != null) {
            if (removedPortalData.portalEntityId2 == null || removedPortalData.globalPos2 == null) {
                tryCancelRecast(portalUUID, ownerUUID);
            } else {
                var connectedPortalUUID = removedPortalData.getConnectedPortalUUID(portalUUID);
                if (connectedPortalUUID != null) {
                    removedPortalData = portalLookup.remove(connectedPortalUUID);

                    removedPortalData.getConnectedPortalPos(portalUUID).ifPresent(globalPos -> {
                        var level = IronsSpellbooks.MCS.getLevel(globalPos.dimension());
                        if (level != null) {
                            var connectedPortalToRemove = level.getEntity(connectedPortalUUID);
                            if (connectedPortalToRemove != null) {
                                connectedPortalToRemove.discard();
                            }
                        }
                    });
                    cooldownLookup.remove(connectedPortalUUID);
                }
            }
        }

        cooldownLookup.remove(portalUUID);
        IronsDataStorage.INSTANCE.setDirty();
    }

    private void tryCancelRecast(UUID portalUUID, @Nullable UUID ownerUUID) {
        if (ownerUUID == null) {
            return;
        }
        IronsSpellbooks.MCS.getAllLevels().forEach(level -> {
            var player = level.getPlayerByUUID(ownerUUID);
            if (player != null) {
                var magicData = MagicData.getPlayerMagicData(player);
                var playerRecasts = magicData.getPlayerRecasts();
                var spellId = SpellRegistry.PORTAL_SPELL.get().getSpellId();
                var recastInstance = playerRecasts.getRecastInstance(spellId);
                if (recastInstance != null) {
                    if (recastInstance.castData instanceof PortalData portalData) {
                        if (portalData.portalEntityId1 == portalUUID) {
                            playerRecasts.removeRecast(recastInstance, RecastResult.COUNTERSPELL);
                            return;
                        }
                    }
                }
            }
        });
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider pRegistries) {
        //Ignoring cooldowns. Too short to care about persisting them

        var tag = new CompoundTag();
        var portalLookupTag = new ListTag();

        if (!portalLookup.isEmpty()) {
            portalLookupTag.addAll(portalLookup.entrySet().stream().map(entry -> {
                CompoundTag itemTag = new CompoundTag();
                itemTag.putString("key", entry.getKey().toString());
                itemTag.put("value", entry.getValue().serializeNBT(pRegistries));
                return itemTag;
            }).toList());
        }

        tag.put("portalLookup", portalLookupTag);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider pRegistries, CompoundTag compoundTag) {
        if (compoundTag.contains("portalLookup")) {
            var portalLookupTag = compoundTag.getList("portalLookup").orElseGet(ListTag::new);
            if (portalLookupTag != null) {
                portalLookupTag.forEach(tag -> {
                    var portalLookupItem = (CompoundTag) tag;
                    var portalData = new PortalData();
                    portalData.deserializeNBT(pRegistries, portalLookupItem.getCompoundOrEmpty("value"));
                    portalLookup.put(UUID.fromString(portalLookupItem.getStringOr("key", "")), portalData);
                });
            }
        }
    }
}
