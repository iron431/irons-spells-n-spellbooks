package io.redspace.ironsspellbooks.gametest;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import net.minecraft.world.effect.MobEffectInstance;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.skillcasting.api.event.SkillRecastEvent;
import io.redspace.skillcasting.api.event.SummonEvent;
import io.redspace.skillcasting.data.AbstractSkill;
import io.redspace.skillcasting.data.CastContext;
import io.redspace.skillcasting.data.cast.CastSource;
import io.redspace.skillcasting.data.cast.CasterId;
import io.redspace.skillcasting.data.cast.CasterRef;
import io.redspace.skillcasting.data.recast.RecastConfig;
import io.redspace.skillcasting.data.recast.RecastInstance;
import io.redspace.skillcasting.data.recast.RecastResult;
import io.redspace.skillcasting.lifecycle.SkillcastingManager;
import io.redspace.skillcasting.registry.SkillRegistry;
import io.redspace.skillcasting.registry.SkillcastingAttachments;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.relation.Allyship;
import io.redspace.skillcasting.summon.SummonData;
import io.redspace.skillcasting.summon.SummonHelper;
import io.redspace.skillcasting.summon.SummonManager;
import io.redspace.skillcasting.summon.SummonedEntitiesCastData;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(IronsSpellbooks.MODID)
@PrefixGameTestTemplate(false)
public class SummonGameTests {

    @GameTest(template = "floor_5x5")
    public static void casterIdRoundTripsThroughSaveCodec(GameTestHelper helper) {
        var level = helper.getLevel();
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 1, 1, 1);
        CasterId entityId = CasterId.entity(zombie);
        CasterId blockId = new CasterId.Block(level.dimension(), helper.absolutePos(BlockPos.ZERO));
        CasterId virtualId = new CasterId.Virtual(level.dimension(), UUID.randomUUID());

        CasterId decodedEntityId = null;
        for (CasterId original : new CasterId[]{entityId, blockId, virtualId}) {
            Tag encoded = CasterId.CODEC.encodeStart(NbtOps.INSTANCE, original).getOrThrow();
            CasterId decoded = CasterId.CODEC.parse(NbtOps.INSTANCE, encoded).getOrThrow();
            helper.assertTrue(decoded.equals(original), "Round trip changed " + original + " into " + decoded);
            if (original == entityId) {
                decodedEntityId = decoded;
            }
        }

        var decoded = (CasterId.Entity) decodedEntityId;
        helper.assertTrue(decoded.entityId() == -1, "Decoded entity id has no network id");
        var ref = decoded.resolve(level);
        helper.assertTrue(ref != null && ref.get() == zombie, "Decoded entity id resolves to the zombie");
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void casterIdRejectsUnknownType(GameTestHelper helper) {
        CompoundTag tag = new CompoundTag();
        tag.put("type", StringTag.valueOf("nonsense"));
        helper.assertTrue(CasterId.CODEC.parse(NbtOps.INSTANCE, tag).error().isPresent(), "Unknown caster id type is a decode error");
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void summonSetsOwnerBeforeJoin(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Zombie zombie = EntityType.ZOMBIE.create(level);
        zombie.setPos(helper.absoluteVec(new Vec3(1, 1, 1)));
        AtomicReference<CasterId> ownerAtJoin = new AtomicReference<>();
        Consumer<EntityJoinLevelEvent> onJoin = event -> {
            if (event.getEntity() == zombie) {
                ownerAtJoin.set(SummonHelper.getOwnerId(zombie));
            }
        };
        NeoForge.EVENT_BUS.addListener(EntityJoinLevelEvent.class, onJoin);
        try {
            var context = new CastContext(SkillRegistry.holder(SpellRegistry.FIREBOLT_SPELL.get()), CasterRef.entity(player), level);
            SummonManager.summon(context, zombie, 100);
        } finally {
            NeoForge.EVENT_BUS.unregister(onJoin);
        }
        helper.assertTrue(CasterId.entity(player).equals(ownerAtJoin.get()), "Join listeners see the owner, saw " + ownerAtJoin.get());
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void lifetimeExpiresSummon(GameTestHelper helper) {
        Zombie owner = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 1, 1, 1);
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 2, 1, 1);
        AtomicInteger expiries = new AtomicInteger();
        Consumer<SummonEvent.Ended> onEnded = event -> {
            if (event.getSummon() == zombie && event.getReason() == SummonEvent.Ended.Reason.EXPIRED) {
                expiries.incrementAndGet();
            }
        };
        NeoForge.EVENT_BUS.addListener(SummonEvent.Ended.class, onEnded);
        SummonManager.setOwner(zombie, CasterId.entity(owner), 5);
        helper.runAfterDelay(10, () -> {
            NeoForge.EVENT_BUS.unregister(onEnded);
            helper.assertTrue(zombie.isRemoved(), "Summon is removed when its lifetime runs out");
            helper.assertTrue(expiries.get() == 1, "One EXPIRED end, got " + expiries.get());
            helper.succeed();
        });
    }

    @GameTest(template = "floor_5x5", timeoutTicks = 60)
    public static void endedFiresOnceForEachEnding(GameTestHelper helper) {
        Zombie owner = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 0, 1, 0);
        Map<SummonEvent.Ended.Reason, Zombie> summons = new EnumMap<>(SummonEvent.Ended.Reason.class);
        int x = 0;
        for (SummonEvent.Ended.Reason reason : List.of(SummonEvent.Ended.Reason.DISMISSED, SummonEvent.Ended.Reason.ANTI_MAGIC,
                SummonEvent.Ended.Reason.DIED, SummonEvent.Ended.Reason.REMOVED)) {
            Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, ++x, 1, 2);
            SummonManager.setOwner(zombie, CasterId.entity(owner));
            summons.put(reason, zombie);
        }
        Map<Entity, List<SummonEvent.Ended.Reason>> ended = new HashMap<>();
        Consumer<SummonEvent.Ended> onEnded = event -> ended.computeIfAbsent(event.getSummon(), e -> new ArrayList<>()).add(event.getReason());
        NeoForge.EVENT_BUS.addListener(SummonEvent.Ended.class, onEnded);
        SummonManager.unsummon(summons.get(SummonEvent.Ended.Reason.DISMISSED), SummonEvent.Ended.Reason.DISMISSED);
        SummonManager.unsummon(summons.get(SummonEvent.Ended.Reason.ANTI_MAGIC), SummonEvent.Ended.Reason.ANTI_MAGIC);
        summons.get(SummonEvent.Ended.Reason.DIED).kill();
        summons.get(SummonEvent.Ended.Reason.REMOVED).discard();
        // past the 20 ticks a dead mob takes to leave the level
        helper.runAfterDelay(30, () -> {
            NeoForge.EVENT_BUS.unregister(onEnded);
            summons.forEach((reason, zombie) -> {
                helper.assertTrue(zombie.isRemoved(), reason + ": the summon is gone");
                helper.assertTrue(List.of(reason).equals(ended.get(zombie)), reason + ": one Ended with that reason, got " + ended.get(zombie));
            });
            helper.succeed();
        });
    }

    @GameTest(template = "floor_5x5")
    public static void boundNamesItsSource(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Zombie first = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 1, 1, 1);
        Zombie second = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 2, 1, 1);
        Zombie cast = EntityType.ZOMBIE.create(level);
        cast.setPos(helper.absoluteVec(new Vec3(3, 1, 3)));
        List<SummonEvent.Bound.Source> sources = new ArrayList<>();
        Consumer<SummonEvent.Bound> onBound = event -> sources.add(event.getSource());
        NeoForge.EVENT_BUS.addListener(SummonEvent.Bound.class, onBound);
        try {
            var context = new CastContext(SkillRegistry.holder(SpellRegistry.FIREBOLT_SPELL.get()), CasterRef.entity(player), level);
            SummonManager.summon(context, cast, 100);
            SummonManager.setOwner(second, CasterId.entity(first));
            SummonManager.setOwner(second, CasterId.entity(player));
        } finally {
            NeoForge.EVENT_BUS.unregister(onBound);
        }
        cast.discard();
        second.discard();
        helper.assertTrue(sources.size() == 3, "One Bound per owner assignment, got " + sources);
        helper.assertTrue(sources.get(0) instanceof SummonEvent.Bound.Cast c && c.castContext().level() == level, "A cast binds with its context");
        helper.assertTrue(sources.get(1) instanceof SummonEvent.Bound.Assigned, "setOwner on a new summon is an assignment");
        helper.assertTrue(sources.get(2) instanceof SummonEvent.Bound.Transferred t && t.previousOwner().equals(CasterId.entity(first)),
                "A new owner is a transfer from the previous one");
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void setOwnerMovesSummonBetweenOwners(GameTestHelper helper) {
        Zombie a = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 1, 1, 1);
        Zombie b = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 2, 1, 1);
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 3, 1, 1);
        SummonManager.setOwner(zombie, CasterId.entity(a));
        SummonManager.setOwner(zombie, CasterId.entity(b));
        MinecraftServer server = helper.getLevel().getServer();
        helper.assertTrue(SummonHelper.getSummons(server, CasterId.entity(a)).isEmpty(), "The previous owner keeps no summons");
        helper.assertTrue(SummonHelper.getSummons(server, CasterId.entity(b)).contains(zombie), "The new owner holds the summon");

        SummonManager.setOwner(a, CasterId.entity(b));
        SummonManager.setOwner(b, CasterId.entity(a));
        helper.assertTrue(SummonHelper.getOwner(a) == b, "A is owned by B");
        helper.assertTrue(Allyship.resolveOwnerChain(a) != null, "A root exists for an owner cycle");
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void summonCannotChangeDimensionAlone(GameTestHelper helper) {
        Zombie owner = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 1, 1, 1);
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 2, 1, 1);
        SummonManager.setOwner(zombie, CasterId.entity(owner));
        ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        var moved = zombie.changeDimension(new DimensionTransition(nether, zombie.position(), Vec3.ZERO, 0, 0, DimensionTransition.DO_NOTHING));
        helper.assertTrue(moved == null, "A summon without its owner aboard cannot change dimension");
        helper.assertTrue(!zombie.isRemoved() && zombie.level() == helper.getLevel(), "The summon stays in its level");
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void refusedDuplicateKeepsLoadedSummonDismissible(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Zombie owner = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 1, 1, 1);
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 2, 1, 1);
        SummonManager.setOwner(zombie, CasterId.entity(owner));
        Zombie copy = EntityType.ZOMBIE.create(level);
        copy.setUUID(zombie.getUUID());
        copy.setPos(helper.absoluteVec(new Vec3(3, 1, 1)));
        SummonManager.setOwner(copy, CasterId.entity(owner));
        helper.assertTrue(!level.addFreshEntity(copy), "The level refuses a second entity with the same UUID");

        var castData = new SummonedEntitiesCastData();
        castData.add(zombie);
        var context = new CastContext(SkillRegistry.holder(SpellRegistry.FIREBOLT_SPELL.get()), CasterRef.entity(owner), level);
        context.set(SkillcastingComponentTypes.SUMMONED_ENTITY_DATA, castData);
        SummonManager.dismissRecastSummons(context, RecastResult.INTERRUPTED);
        helper.assertTrue(zombie.isRemoved(), "Dismissal reaches the summon in the level");
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void logoutStoresPlayerSummons(GameTestHelper helper) {
        ServerPlayer player = MockPlayers.inLevel(helper);
        CasterId ownerId = CasterId.entity(player);
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 1, 1, 1);
        Horse horse = helper.spawnWithNoFreeWill(EntityType.HORSE, 3, 1, 3);
        Zombie sailor = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 1, 1, 3);
        Boat boat = helper.spawn(EntityType.BOAT, 1, 1, 3);
        SummonManager.setOwner(zombie, ownerId);
        SummonManager.setOwner(horse, ownerId);
        SummonManager.setOwner(sailor, ownerId);
        player.startRiding(horse, true);
        sailor.startRiding(boat, true);
        helper.getLevel().getServer().getPlayerList().remove(player);
        boolean removed = zombie.isRemoved() && sailor.isRemoved();
        var stored = player.getData(SkillcastingAttachments.STORED_SUMMONS).takeAll();
        Set<UUID> storedIds = new HashSet<>();
        stored.forEach(tag -> storedIds.add(tag.getUUID("UUID")));
        boat.discard();
        helper.assertTrue(removed, "The unmounted summon and the summon in a boat are removed on logout");
        helper.assertTrue(storedIds.equals(Set.of(zombie.getUUID(), sailor.getUUID())), "The store holds the zombie and the sailor, got " + stored.size());
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void restoreSkipsLoadedAndPlacesBesidePlayer(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = MockPlayers.inLevel(helper);
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 1, 1, 1);
        SummonManager.setOwner(zombie, CasterId.entity(player));
        UUID uuid = zombie.getUUID();
        CompoundTag tag = new CompoundTag();
        zombie.save(tag);
        zombie.discard();
        var stored = player.getData(SkillcastingAttachments.STORED_SUMMONS);
        stored.add(tag);
        NeoForge.EVENT_BUS.post(new EntityJoinLevelEvent(player, level));
        helper.runAfterDelay(1, () -> {
            Entity restored = level.getEntity(uuid);
            helper.assertTrue(restored != null && restored.distanceTo(player) <= 3, "The summon is restored beside the player");
            helper.assertTrue(stored.isEmpty(), "The store is empty after restoring");
            stored.add(tag.copy());
            NeoForge.EVENT_BUS.post(new EntityJoinLevelEvent(player, level));
            helper.runAfterDelay(1, () -> {
                boolean sameEntity = level.getEntity(uuid) == restored;
                boolean onlyOne = level.getEntities(EntityTypeTest.forClass(Zombie.class), z -> z.getUUID().equals(uuid)).size() == 1;
                restored.discard();
                level.getServer().getPlayerList().remove(player);
                helper.assertTrue(sameEntity, "A loaded summon is not restored twice");
                helper.assertTrue(onlyOne, "One entity holds the UUID");
                helper.succeed();
            });
        });
    }

    @GameTest(template = "floor_5x5", timeoutTicks = 200)
    public static void ownerInAnotherLevelReceivesSummon(GameTestHelper helper) {
        ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        ServerPlayer player = MockPlayers.inLevel(helper);
        MockPlayers.addToPlayerList(player);
        Zombie zombie = EntityType.ZOMBIE.create(nether);
        zombie.setNoAi(true);
        zombie.setPos(player.position());
        SummonManager.setOwner(zombie, CasterId.entity(player));
        helper.runAfterDelay(20, () -> {
            Entity arrived = helper.getLevel().getEntity(zombie.getUUID());
            boolean owned = arrived != null && SummonHelper.isOwnedBy(arrived, CasterId.entity(player));
            player.server.getPlayerList().remove(player);
            helper.assertTrue(owned, "the summon should join its owner, was " + arrived);
            helper.succeed();
        });
    }

    @GameTest(template = "floor_5x5", timeoutTicks = 200)
    public static void dimensionChangeBringsSummons(GameTestHelper helper) {
        ServerLevel overworld = helper.getLevel();
        ServerLevel nether = overworld.getServer().getLevel(Level.NETHER);
        ServerPlayer player = MockPlayers.inLevel(helper);
        // riding the horse moves the player, maybe into another chunk
        Vec3 arrival = player.position();
        ChunkPos chunk = new ChunkPos(player.blockPosition());
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                nether.getChunk(chunk.x + dx, chunk.z + dz);
            }
        }
        nether.setChunkForced(chunk.x, chunk.z, true);
        whenEntityTicking(helper, nether, player.blockPosition(), () -> {
            CasterId ownerId = CasterId.entity(player);
            Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 1, 1, 1);
            Horse horse = helper.spawnWithNoFreeWill(EntityType.HORSE, 3, 1, 3);
            SummonManager.setOwner(zombie, ownerId);
            SummonManager.setOwner(horse, ownerId);
            // an untamed horse throws its rider at random
            horse.setTamed(true);
            player.startRiding(horse, true);
            UUID zombieId = zombie.getUUID();
            UUID horseId = horse.getUUID();
            horse.changeDimension(new DimensionTransition(nether, arrival, Vec3.ZERO, 0, 0, DimensionTransition.DO_NOTHING));
            helper.runAfterDelay(2, () -> {
                Entity restoredZombie = nether.getEntity(zombieId);
                Entity restoredHorse = nether.getEntity(horseId);
                boolean zombieBeside = restoredZombie != null && restoredZombie.distanceTo(player) <= 3;
                boolean noCopies = overworld.getEntity(zombieId) == null && overworld.getEntity(horseId) == null;
                boolean horseMounted = restoredHorse != null && player.getVehicle() == restoredHorse;
                boolean horseOnce = nether.getEntities(EntityTypeTest.forClass(Horse.class), h -> h.getUUID().equals(horseId)).size() == 1;
                if (restoredZombie != null) {
                    restoredZombie.discard();
                }
                if (restoredHorse != null) {
                    player.stopRiding();
                    restoredHorse.discard();
                }
                overworld.getServer().getPlayerList().remove(player);
                nether.setChunkForced(chunk.x, chunk.z, false);
                helper.assertTrue(zombieBeside, "The summon is beside the player in the nether");
                helper.assertTrue(noCopies, "No copy stays in the overworld");
                helper.assertTrue(horseMounted, "The ridden summon is in the nether under the player");
                helper.assertTrue(horseOnce, "The ridden summon exists once");
                helper.succeed();
            });
        });
    }

    @GameTest(template = "floor_5x5")
    public static void endCreditsStoreSummons(GameTestHelper helper) {
        ServerPlayer player = MockPlayers.inLevel(helper);
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 1, 1, 1);
        SummonManager.setOwner(zombie, CasterId.entity(player));
        player.showEndCredits();
        boolean removed = zombie.isRemoved();
        var stored = player.getData(SkillcastingAttachments.STORED_SUMMONS).takeAll();
        helper.getLevel().getServer().getPlayerList().remove(player);
        helper.assertTrue(removed, "The summon is removed with its player");
        helper.assertTrue(stored.size() == 1, "The store holds the summon, got " + stored.size());
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void leftBehindSummonEndsAndLeavesRecast(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = MockPlayers.inLevel(helper);
        CasterRef caster = CasterRef.entity(player);
        CasterId ownerId = CasterId.entity(player);
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 1, 1, 1);
        Chicken chicken = helper.spawnWithNoFreeWill(EntityType.CHICKEN, 1, 1, 2);
        SummonManager.setOwner(zombie, ownerId, 200);
        chicken.startRiding(zombie, true);
        Holder<AbstractSkill> skill = SkillRegistry.holder(SpellRegistry.FLAMING_BARRAGE_SPELL.get());
        var castData = new SummonedEntitiesCastData();
        castData.add(zombie);
        castData.getSummons().add(UUID.randomUUID());
        CastContext context = SkillcastingManager.buildCastContext(caster, skill, 1, CastSource.of("test", EquipmentSlot.MAINHAND));
        context.set(SkillcastingComponentTypes.SUMMONED_ENTITY_DATA, castData);
        var recasts = caster.skillcastingData().recasts();
        recasts.addRecast(new RecastInstance(context.getOrNull(SkillcastingComponentTypes.RECAST_CONFIG), context));
        var listed = recasts.get(skill).components().getOrNull(SkillcastingComponentTypes.SUMMONED_ENTITY_DATA.get());
        boolean listedBefore = listed.getSummons().contains(zombie.getUUID());
        AtomicInteger leftBehind = new AtomicInteger();
        Consumer<SummonEvent.Ended> onEnded = event -> {
            if (event.getSummon() == zombie) {
                leftBehind.incrementAndGet();
            }
        };
        NeoForge.EVENT_BUS.addListener(SummonEvent.Ended.class, onEnded);
        NeoForge.EVENT_BUS.post(new EntityLeaveLevelEvent(zombie, level));
        boolean endedAtOnce = zombie.getData(SkillcastingAttachments.SUMMON_DATA).state() == SummonData.State.ENDED
                && !SummonHelper.getSummons(level.getServer(), ownerId).contains(zombie)
                && !listed.getSummons().contains(zombie.getUUID());
        int eventsAtOnce = leftBehind.get();
        helper.runAfterDelay(2, () -> {
            NeoForge.EVENT_BUS.unregister(onEnded);
            boolean zombieRemoved = zombie.isRemoved();
            int events = leftBehind.get();
            boolean chickenFree = !chicken.isRemoved() && chicken.getVehicle() == null;
            recasts.removeRecast(caster, skill, RecastResult.TIMEOUT);
            chicken.discard();
            zombie.discard();
            level.getServer().getPlayerList().remove(player);
            helper.assertTrue(listedBefore, "The recast lists the summon");
            helper.assertTrue(endedAtOnce, "Leaving ends the summon, drops it from its owner's summons and leaves the recast");
            helper.assertTrue(eventsAtOnce == 1, "One end at once, got " + eventsAtOnce);
            helper.assertTrue(zombieRemoved, "The summon discards on its next tick");
            helper.assertTrue(events == 1, "No second end, got " + events);
            helper.assertTrue(chickenFree, "The passenger survives and stops riding");
            helper.succeed();
        });
    }

    @GameTest(template = "floor_5x5")
    public static void deathEndsRecastsExceptUninterruptible(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = MockPlayers.inLevel(helper);
        CasterRef caster = CasterRef.entity(player);
        Holder<AbstractSkill> endingSkill = SkillRegistry.holder(SpellRegistry.FLAMING_BARRAGE_SPELL.get());
        Holder<AbstractSkill> keptSkill = SkillRegistry.holder(SpellRegistry.FIREBOLT_SPELL.get());
        var recasts = caster.skillcastingData().recasts();
        for (var skill : List.of(endingSkill, keptSkill)) {
            CastContext context = SkillcastingManager.buildCastContext(caster, skill, 1, CastSource.of("test", EquipmentSlot.MAINHAND));
            if (skill == keptSkill) {
                context.set(SkillcastingComponentTypes.UNINTERRUPTIBLE_RECAST, Unit.INSTANCE);
            }
            recasts.addRecast(new RecastInstance(new RecastConfig(2, 200), context));
        }
        List<RecastResult> endingResults = new ArrayList<>();
        List<RecastResult> keptResults = new ArrayList<>();
        Consumer<SkillRecastEvent.Finish> onFinish = event -> {
            if (event.getCastContext().skill().equals(endingSkill)) {
                endingResults.add(event.getRecastResult());
            } else if (event.getCastContext().skill().equals(keptSkill)) {
                keptResults.add(event.getRecastResult());
            }
        };
        NeoForge.EVENT_BUS.addListener(SkillRecastEvent.Finish.class, onFinish);
        player.kill();
        NeoForge.EVENT_BUS.unregister(onFinish);
        boolean endingGone = !recasts.hasRecast(endingSkill);
        boolean keptActive = recasts.hasRecast(keptSkill);
        level.getServer().getPlayerList().remove(player);
        helper.assertTrue(endingGone, "Death ends an interruptible recast");
        helper.assertTrue(endingResults.equals(List.of(RecastResult.DEATH)), "One DEATH finish, got " + endingResults);
        helper.assertTrue(keptActive, "An uninterruptible recast survives death");
        helper.assertTrue(keptResults.isEmpty(), "The kept recast does not finish, got " + keptResults);
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void castSummonsJoinTheRecastAndLeaveOnItsFinish(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = MockPlayers.inLevel(helper);
        CasterRef caster = CasterRef.entity(player);
        Holder<AbstractSkill> skill = SkillRegistry.holder(SpellRegistry.FLAMING_BARRAGE_SPELL.get());
        CastContext context = SkillcastingManager.buildCastContext(caster, skill, 1, CastSource.of("test", EquipmentSlot.MAINHAND));
        Zombie zombie = EntityType.ZOMBIE.create(level);
        zombie.setPos(helper.absoluteVec(new Vec3(1, 1, 1)));
        SummonManager.summon(context, zombie, 200);
        var recasts = caster.skillcastingData().recasts();
        recasts.addRecast(new RecastInstance(new RecastConfig(2, 200), context));
        var listed = recasts.get(skill).components().getOrNull(SkillcastingComponentTypes.SUMMONED_ENTITY_DATA.get());
        boolean isListed = listed != null && listed.getSummons().contains(zombie.getUUID());
        boolean interrupted = recasts.removeRecast(caster, skill, RecastResult.INTERRUPTED);
        boolean aliveAfterInterrupt = !zombie.isRemoved();
        boolean finished = recasts.removeRecast(caster, skill, RecastResult.USED_ALL_RECASTS);
        boolean dismissed = zombie.isRemoved();
        zombie.discard();
        level.getServer().getPlayerList().remove(player);
        helper.assertTrue(isListed, "The recast lists the cast's summon");
        helper.assertTrue(!interrupted && aliveAfterInterrupt, "A summoning recast ignores interrupts");
        helper.assertTrue(finished && dismissed, "Finishing the recast dismisses its summon");
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void deadPlayerTakesSummonsAlong(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = MockPlayers.inLevel(helper);
        MockPlayers.addToPlayerList(player);
        CasterRef caster = CasterRef.entity(player);
        CasterId ownerId = CasterId.entity(player);
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 1, 1, 1);
        SummonManager.setOwner(zombie, ownerId, 200);
        Holder<AbstractSkill> skill = SkillRegistry.holder(SpellRegistry.FLAMING_BARRAGE_SPELL.get());
        var castData = new SummonedEntitiesCastData();
        castData.add(zombie);
        CastContext context = SkillcastingManager.buildCastContext(caster, skill, 1, CastSource.of("test", EquipmentSlot.MAINHAND));
        context.set(SkillcastingComponentTypes.SUMMONED_ENTITY_DATA, castData);
        context.set(SkillcastingComponentTypes.UNINTERRUPTIBLE_RECAST, Unit.INSTANCE);
        var recasts = caster.skillcastingData().recasts();
        recasts.addRecast(new RecastInstance(new RecastConfig(2, 200), context));
        player.kill();
        boolean aliveWhileDead = !zombie.isRemoved();
        // what LivingEntity.tickDeath does 20 ticks after death
        player.remove(Entity.RemovalReason.KILLED);
        boolean stored = zombie.isRemoved() && player.getData(SkillcastingAttachments.STORED_SUMMONS).takeAll().stream()
                .anyMatch(tag -> tag.hasUUID("UUID") && tag.getUUID("UUID").equals(zombie.getUUID()));
        var listed = recasts.hasRecast(skill) ? recasts.get(skill).components().getOrNull(SkillcastingComponentTypes.SUMMONED_ENTITY_DATA.get()) : null;
        boolean stillListed = listed != null && listed.getSummons().contains(zombie.getUUID());
        recasts.removeRecast(caster, skill, RecastResult.TIMEOUT);
        level.getServer().getPlayerList().remove(player);
        helper.assertTrue(aliveWhileDead, "Summons stay while their player is dying");
        helper.assertTrue(stored, "Summons go with the dead player when it leaves the level");
        helper.assertTrue(stillListed, "The recast still lists the summon");
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void playerSummonDiscardsWhenPlayerAbsent(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = MockPlayers.inLevel(helper);
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 1, 1, 1);
        SummonManager.setOwner(zombie, CasterId.entity(player));
        CompoundTag tag = new CompoundTag();
        zombie.save(tag);
        level.getServer().getPlayerList().remove(player);
        Entity stale = EntityType.create(tag, level).orElse(null);
        boolean added = stale != null && level.addFreshEntity(stale);
        helper.runAfterDelay(2, () -> {
            boolean removed = stale != null && stale.isRemoved();
            if (stale != null) {
                stale.discard();
            }
            helper.assertTrue(added, "The stale copy joins the level");
            helper.assertTrue(removed, "A player summon without its player discards");
            helper.succeed();
        });
    }

    @GameTest(template = "floor_5x5")
    public static void fakePlayerSummonIsNotPlayerOwned(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Zombie zombie = EntityType.ZOMBIE.create(level);
        zombie.setPos(helper.absoluteVec(new Vec3(1, 1, 1)));
        var context = new CastContext(SkillRegistry.holder(SpellRegistry.FIREBOLT_SPELL.get()), CasterRef.entity(FakePlayerFactory.getMinecraft(level)), level);
        SummonManager.summon(context, zombie, 100);
        boolean playerOwned = zombie.getData(SkillcastingAttachments.SUMMON_DATA).playerOwned();
        helper.runAfterDelay(5, () -> {
            boolean alive = !zombie.isRemoved();
            zombie.discard();
            helper.assertTrue(!playerOwned, "A fake player does not own player summons");
            helper.assertTrue(alive, "The summon stays while its fake owner is absent");
            helper.succeed();
        });
    }

    @GameTest(template = "floor_5x5")
    public static void sacrificialMarkExplodesOnDeath(GameTestHelper helper) {
        Zombie owner = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 0, 1, 0);
        Zombie summon = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 2, 1, 2);
        Chicken bystander = helper.spawnWithNoFreeWill(EntityType.CHICKEN, 3, 1, 2);
        SummonManager.setOwner(summon, CasterId.entity(owner));
        summon.addEffect(new MobEffectInstance(MobEffectRegistry.SACRIFICIAL_MARK, 200, 0));
        summon.kill();
        helper.succeedWhen(() -> helper.assertTrue(bystander.isDeadOrDying() || bystander.getHealth() < bystander.getMaxHealth(),
                "The marked summon's death sets off Sacrifice"));
    }

    @GameTest(template = "floor_5x5")
    public static void mobSummonSurvivesMissingOwner(GameTestHelper helper) {
        Zombie mob = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 1, 1, 1);
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 2, 1, 1);
        SummonManager.setOwner(zombie, CasterId.entity(mob));
        mob.discard();
        helper.runAfterDelay(5, () -> {
            boolean alive = !zombie.isRemoved();
            zombie.discard();
            helper.assertTrue(alive, "A mob summon is never removed for a missing owner");
            helper.succeed();
        });
    }

    private static void whenEntityTicking(GameTestHelper helper, ServerLevel level, BlockPos pos, Runnable action) {
        if (level.isPositionEntityTicking(pos)) {
            action.run();
        } else {
            helper.runAfterDelay(1, () -> whenEntityTicking(helper, level, pos, action));
        }
    }
}
