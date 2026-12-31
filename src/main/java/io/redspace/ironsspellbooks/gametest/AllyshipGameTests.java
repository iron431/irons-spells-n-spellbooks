package io.redspace.ironsspellbooks.gametest;

import com.mojang.authlib.GameProfile;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.skillcasting.summon.SummonManager;
import io.redspace.skillcasting.cast.CasterId;
import io.redspace.skillcasting.config.SkillcastingServerConfig;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.entity.mobs.SummonedPolarBear;
import io.redspace.ironsspellbooks.entity.mobs.SummonedSkeleton;
import io.redspace.ironsspellbooks.entity.mobs.SummonedZombie;
import io.redspace.ironsspellbooks.entity.mobs.wizards.priest.PriestEntity;
import io.redspace.ironsspellbooks.entity.spells.ChainLightning;
import io.redspace.ironsspellbooks.entity.spells.HealingAoe;
import io.redspace.ironsspellbooks.entity.spells.acid_orb.AcidOrb;
import io.redspace.ironsspellbooks.entity.spells.ender_chain.EnderChain;
import io.redspace.ironsspellbooks.entity.spells.firefly_swarm.FireflySwarmProjectile;
import io.redspace.ironsspellbooks.entity.spells.ice_tomb.IceTombEntity;
import io.redspace.ironsspellbooks.entity.spells.magic_missile.MagicMissileProjectile;
import io.redspace.ironsspellbooks.entity.spells.portal.PortalEntity;
import io.redspace.ironsspellbooks.entity.spells.wisp.WispEntity;
import io.redspace.ironsspellbooks.registries.EntityRegistry;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import io.redspace.ironsspellbooks.spells.lightning.AscensionSpell;
import io.redspace.skillcasting.cast.CastContext;
import io.redspace.skillcasting.cast.CastSource;
import io.redspace.skillcasting.cast.CasterRef;
import io.redspace.skillcasting.cast.SkillcastingManager;
import io.redspace.skillcasting.registry.SkillRegistry;
import io.redspace.skillcasting.relation.Allyship;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

@GameTestHolder(IronsSpellbooks.MODID)
@PrefixGameTestTemplate(false)
public class AllyshipGameTests {
    @GameTest(template = "floor_5x5")
    public static void sidesAndStrangers(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        boolean pvp = server.isPvpAllowed();
        Player me = MockPlayers.inLevel(helper);
        Player other = MockPlayers.inLevel(helper);
        try {
            server.setPvpAllowed(true);
            assertBoth(helper, still(helper, EntityType.ZOMBIE), me, Allyship.HOSTILE);
            assertBoth(helper, still(helper, EntityType.VILLAGER), me, Allyship.NEUTRAL);
            assertBoth(helper, still(helper, EntityType.COW), me, Allyship.NEUTRAL);
            assertBoth(helper, me, other, Allyship.NEUTRAL);
            Mob necromancer = still(helper, EntityRegistry.NECROMANCER.get());
            assertBoth(helper, necromancer, still(helper, EntityType.ZOMBIE), Allyship.NEUTRAL);
            assertBoth(helper, necromancer, me, Allyship.HOSTILE);
        } finally {
            server.setPvpAllowed(pvp);
            me.discard();
            other.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void playerVanillaWouldSpareIsFriend(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        boolean pvp = server.isPvpAllowed();
        Player me = MockPlayers.inLevel(helper);
        Player spared = sparedPlayer(helper);
        try {
            server.setPvpAllowed(true);
            Mob summon = ownedBy(still(helper, EntityType.ZOMBIE), me);
            helper.assertTrue(Allyship.allyshipBetween(me, spared) == Allyship.FRIEND, "a caster spares a player vanilla would spare");
            helper.assertTrue(Allyship.allyshipBetween(summon, spared) == Allyship.FRIEND, "a summon spares whoever its owner does");
        } finally {
            server.setPvpAllowed(pvp);
            me.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void teamsDecideBetweenTeamedRoots(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        boolean pvp = server.isPvpAllowed();
        var scoreboard = helper.getLevel().getScoreboard();
        Player a = MockPlayers.inLevel(helper);
        Player b = MockPlayers.inLevel(helper);
        Player loner = MockPlayers.inLevel(helper);
        PlayerTeam red = scoreboard.addPlayerTeam("allyship_red");
        PlayerTeam blue = scoreboard.addPlayerTeam("allyship_blue");
        try {
            server.setPvpAllowed(true);
            scoreboard.addPlayerToTeam(a.getScoreboardName(), red);
            scoreboard.addPlayerToTeam(b.getScoreboardName(), red);
            red.setAllowFriendlyFire(false);
            assertBoth(helper, a, b, Allyship.FRIEND);
            red.setAllowFriendlyFire(true);
            assertBoth(helper, a, b, Allyship.NEUTRAL);
            scoreboard.addPlayerToTeam(b.getScoreboardName(), blue);
            assertBoth(helper, a, b, Allyship.HOSTILE);
            assertBoth(helper, a, ownedBy(still(helper, EntityType.ZOMBIE), b), Allyship.HOSTILE);
            assertBoth(helper, a, loner, Allyship.NEUTRAL);
        } finally {
            server.setPvpAllowed(pvp);
            scoreboard.removePlayerTeam(red);
            scoreboard.removePlayerTeam(blue);
            a.discard();
            b.discard();
            loner.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void ownersShareARoot(GameTestHelper helper) {
        Player me = MockPlayers.inLevel(helper);
        try {
            Mob first = ownedBy(still(helper, EntityType.ZOMBIE), me);
            Mob second = ownedBy(still(helper, EntityType.ZOMBIE), me);
            Mob nested = ownedBy(still(helper, EntityType.SKELETON), first);
            assertBoth(helper, me, first, Allyship.FRIEND);
            assertBoth(helper, first, second, Allyship.FRIEND);
            assertBoth(helper, me, nested, Allyship.FRIEND);
            assertBoth(helper, me, tamedWolf(helper, me), Allyship.FRIEND);
            assertBoth(helper, first, still(helper, EntityType.ZOMBIE), Allyship.HOSTILE);
            Mob necromancer = still(helper, EntityRegistry.NECROMANCER.get());
            Mob raised = ownedBy(still(helper, EntityType.ZOMBIE), necromancer);
            assertBoth(helper, raised, still(helper, EntityType.VILLAGER), Allyship.HOSTILE);
        } finally {
            me.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void targetingMakesChainsHostile(GameTestHelper helper) {
        Player me = MockPlayers.inLevel(helper);
        try {
            Mob villager = still(helper, EntityType.VILLAGER);
            Mob summon = ownedBy(still(helper, EntityType.ZOMBIE), me);
            Mob sibling = ownedBy(still(helper, EntityType.ZOMBIE), me);
            summon.setTarget(villager);
            assertBoth(helper, villager, summon, Allyship.HOSTILE);
            assertBoth(helper, villager, me, Allyship.NEUTRAL);
            summon.setTarget(null);
            Mob golem = still(helper, EntityType.IRON_GOLEM);
            summon.setTarget(golem);
            golem.setTarget(summon);
            assertBoth(helper, golem, me, Allyship.HOSTILE);
            assertBoth(helper, golem, sibling, Allyship.HOSTILE);
            golem.setTarget(null);
            summon.setTarget(null);
            Wolf wolf = still(helper, EntityType.WOLF);
            wolf.setPersistentAngerTarget(me.getUUID());
            wolf.setRemainingPersistentAngerTime(200);
            assertBoth(helper, wolf, me, Allyship.HOSTILE);
            assertBoth(helper, wolf, summon, Allyship.HOSTILE);
        } finally {
            me.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void sharedVehicleMakesFriends(GameTestHelper helper) {
        Player me = MockPlayers.inLevel(helper);
        try {
            Boat boat = helper.spawn(EntityType.BOAT, 2, 2, 2);
            Mob villager = still(helper, EntityType.VILLAGER);
            me.startRiding(boat, true);
            villager.startRiding(boat, true);
            assertBoth(helper, me, villager, Allyship.FRIEND);
            assertBoth(helper, summonedZombie(helper, me, 0, 0), villager, Allyship.FRIEND);
            Mob pig = still(helper, EntityType.PIG);
            assertBoth(helper, me, pig, Allyship.NEUTRAL);
            villager.stopRiding();
            villager.startRiding(pig, true);
            assertBoth(helper, pig, villager, Allyship.FRIEND);
        } finally {
            me.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void riderIsFriendOfAnEnemysMount(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        boolean pvp = server.isPvpAllowed();
        var scoreboard = helper.getLevel().getScoreboard();
        PlayerTeam red = scoreboard.addPlayerTeam("allyship_rider_red");
        PlayerTeam blue = scoreboard.addPlayerTeam("allyship_rider_blue");
        Player me = MockPlayers.inLevel(helper);
        Player other = MockPlayers.inLevel(helper);
        try {
            server.setPvpAllowed(true);
            scoreboard.addPlayerToTeam(me.getScoreboardName(), red);
            scoreboard.addPlayerToTeam(other.getScoreboardName(), blue);
            Mob horse = ownedBy(still(helper, EntityType.HORSE), other);
            me.startRiding(horse, true);
            assertBoth(helper, me, horse, Allyship.FRIEND);
        } finally {
            server.setPvpAllowed(pvp);
            scoreboard.removePlayerTeam(red);
            scoreboard.removePlayerTeam(blue);
            me.discard();
            other.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void priestSupportsVillageAllies(GameTestHelper helper) {
        PriestEntity priest = still(helper, EntityRegistry.PRIEST.get());
        Goal findSupportTarget = priest.supportTargetSelector.getAvailableGoals().iterator().next().getGoal();
        Mob cow = helper.spawn(EntityType.COW, 2, 2, 1);
        cow.setNoAi(true);
        cow.setHealth(cow.getMaxHealth() / 2);
        helper.assertFalse(findsTarget(findSupportTarget), "a priest does not support a neutral animal");
        Mob villager = helper.spawn(EntityType.VILLAGER, 1, 2, 2);
        villager.setNoAi(true);
        villager.setHealth(villager.getMaxHealth() / 2);
        helper.assertTrue(findsTarget(findSupportTarget) && priest.getSupportTarget() == villager, "a priest supports a villager");
        assertBoth(helper, priest, helper.spawn(EntityType.IRON_GOLEM, 0, 2, 4), Allyship.FRIEND);
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void priestSkipsPlayersItIsAngryAt(GameTestHelper helper) {
        Player me = MockPlayers.inLevel(helper);
        GameRules.BooleanValue universalAnger = helper.getLevel().getGameRules().getRule(GameRules.RULE_UNIVERSAL_ANGER);
        boolean universalAngerWas = universalAnger.get();
        var scoreboard = helper.getLevel().getScoreboard();
        PlayerTeam team = scoreboard.addPlayerTeam("allyship_priest");
        team.setAllowFriendlyFire(false);
        try {
            me.setHealth(me.getMaxHealth() / 2);
            PriestEntity priest = still(helper, EntityRegistry.PRIEST.get());
            Goal findSupportTarget = priest.supportTargetSelector.getAvailableGoals().iterator().next().getGoal();
            helper.assertTrue(findsTarget(findSupportTarget), "a priest supports an injured player");
            universalAnger.set(true, helper.getLevel().getServer());
            priest.setRemainingPersistentAngerTime(100);
            helper.assertFalse(findsTarget(findSupportTarget), "a priest does not support a player it is angry at");
            helper.assertFalse(Allyship.canHeal(priest, me), "a neutral mob does not heal a player it is angry at");
            scoreboard.addPlayerToTeam(me.getScoreboardName(), team);
            scoreboard.addPlayerToTeam(priest.getScoreboardName(), team);
            helper.assertFalse(findsTarget(findSupportTarget), "a priest does not support a teammate it is angry at");
        } finally {
            universalAnger.set(universalAngerWas, helper.getLevel().getServer());
            scoreboard.removePlayerTeam(team);
            me.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void alliedRootsAreFriends(GameTestHelper helper) {
        Mob keeper = still(helper, EntityRegistry.KEEPER.get());
        Mob boss = still(helper, EntityRegistry.FIRE_BOSS.get());
        assertBoth(helper, keeper, boss, Allyship.FRIEND);
        assertBoth(helper, keeper, ownedBy(still(helper, EntityType.ZOMBIE), boss), Allyship.FRIEND);
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void blockOwnedSummonsAreFriends(GameTestHelper helper) {
        var dimension = helper.getLevel().dimension();
        CasterId block = new CasterId.Block(dimension, helper.absolutePos(BlockPos.ZERO));
        CasterId otherBlock = new CasterId.Block(dimension, helper.absolutePos(new BlockPos(5, 0, 5)));
        Mob first = still(helper, EntityType.ZOMBIE);
        Mob second = still(helper, EntityType.ZOMBIE);
        Mob stranger = still(helper, EntityType.ZOMBIE);
        SummonManager.setOwner(first, block);
        SummonManager.setOwner(second, block);
        SummonManager.setOwner(stranger, otherBlock);
        assertBoth(helper, first, second, Allyship.FRIEND);
        helper.assertTrue(Allyship.allyshipBetween(first, stranger) != Allyship.FRIEND, "summons of another block are not friends");
        Mob lostOwner = still(helper, EntityType.ZOMBIE);
        Mob orphan = still(helper, EntityType.ZOMBIE);
        Mob twin = still(helper, EntityType.ZOMBIE);
        ownedBy(orphan, lostOwner);
        ownedBy(twin, lostOwner);
        lostOwner.discard();
        helper.assertTrue(Allyship.allyshipBetween(orphan, twin) != Allyship.FRIEND, "summons of a vanished entity owner are not friends by owner id");
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void pvpSelfAndOwnerConfigShapeAllyship(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        boolean pvp = server.isPvpAllowed();
        boolean canAttackOwnSummons = SkillcastingServerConfig.CAN_ATTACK_OWN_SUMMONS.get();
        Player me = MockPlayers.inLevel(helper);
        Player other = MockPlayers.inLevel(helper);
        try {
            Mob summon = ownedBy(still(helper, EntityType.ZOMBIE), me);
            Mob sibling = ownedBy(still(helper, EntityType.ZOMBIE), me);
            Wolf wolf = tamedWolf(helper, me);
            server.setPvpAllowed(false);
            assertBoth(helper, me, other, Allyship.FRIEND);
            assertBoth(helper, summon, other, Allyship.FRIEND);
            server.setPvpAllowed(true);
            Arrow arrow = new Arrow(helper.getLevel(), me, new ItemStack(Items.ARROW), null);
            SkillcastingServerConfig.CAN_ATTACK_OWN_SUMMONS.set(false);
            assertBoth(helper, me, summon, Allyship.FRIEND);
            SkillcastingServerConfig.CAN_ATTACK_OWN_SUMMONS.set(true);
            helper.assertTrue(Allyship.allyshipBetween(me, me) == Allyship.FRIEND, "a player heals itself but never hurts itself");
            helper.assertTrue(Allyship.allyshipBetween(arrow, me) == Allyship.FRIEND, "an own arrow never hits its shooter");
            helper.assertTrue(Allyship.allyshipBetween(me, summon) == Allyship.NEUTRAL, "owner config on");
            helper.assertTrue(Allyship.allyshipBetween(summon, me) == Allyship.FRIEND, "a summon never hurts its owner");
            helper.assertTrue(Allyship.allyshipBetween(arrow, summon) == Allyship.NEUTRAL, "owner config covers the owner's projectiles");
            Arrow summonArrow = new Arrow(helper.getLevel(), summon, new ItemStack(Items.ARROW), null);
            helper.assertTrue(Allyship.allyshipBetween(summonArrow, sibling) == Allyship.FRIEND, "a summon's projectile spares its sibling");
            helper.assertTrue(Allyship.allyshipBetween(me, wolf) == Allyship.NEUTRAL, "owner config covers pets");
            assertBoth(helper, summon, sibling, Allyship.FRIEND);
            DamageSource melee = new DamageSource(helper.getLevel().damageSources().mobAttack(summon).typeHolder(), summon, me);
            helper.assertFalse(Allyship.canHurt(melee, sibling), "a summon's melee is the summon's hit");
        } finally {
            server.setPvpAllowed(pvp);
            SkillcastingServerConfig.CAN_ATTACK_OWN_SUMMONS.set(canAttackOwnSummons);
            me.discard();
            other.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void questionsFollowAllyship(GameTestHelper helper) {
        Player me = MockPlayers.inLevel(helper);
        try {
            Mob summon = ownedBy(still(helper, EntityType.ZOMBIE), me);
            Mob villager = still(helper, EntityType.VILLAGER);
            Mob zombie = still(helper, EntityType.ZOMBIE);
            helper.assertFalse(Allyship.isHostile(summon, villager), "a summon never picks a neutral target");
            helper.assertTrue(Allyship.canHurt(summon, villager), "a summon may answer a neutral");
            helper.assertTrue(Allyship.isHostile(summon, zombie), "a summon picks a hostile target");
            helper.assertFalse(Allyship.canHurt(summon, me), "a summon never answers its owner");
            helper.assertTrue(Allyship.allyshipBetween(null, villager) == Allyship.NEUTRAL && Allyship.allyshipBetween(null, zombie) == Allyship.NEUTRAL, "a null actor is neutral to anyone");
        } finally {
            me.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void chainEdgeCases(GameTestHelper helper) {
        Mob a = still(helper, EntityType.ZOMBIE);
        Mob b = ownedBy(still(helper, EntityType.ZOMBIE), a);
        SummonManager.setOwner(a, CasterId.entity(b));
        Allyship.allyshipBetween(a, b);
        Allyship.isHostile(a, b);
        Mob x = still(helper, EntityType.ZOMBIE);
        Mob y = ownedBy(still(helper, EntityType.ZOMBIE), x);
        Mob z = ownedBy(still(helper, EntityType.ZOMBIE), y);
        SummonManager.setOwner(x, CasterId.entity(z));
        helper.assertTrue(Allyship.resolveOwnerChain(x) == x, "an owner loop has no root");
        x.isAlliedTo(still(helper, EntityType.VILLAGER));
        Player me = MockPlayers.inLevel(helper);
        Mob orphan = ownedBy(still(helper, EntityType.ZOMBIE), me);
        me.discard();
        helper.assertTrue(Allyship.resolveOwnerChain(orphan) == orphan, "an unloaded owner ends the chain");
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void vanillaAllianceFollowsOwners(GameTestHelper helper) {
        Player me = MockPlayers.inLevel(helper);
        try {
            Mob keeper = still(helper, EntityRegistry.KEEPER.get());
            Mob boss = still(helper, EntityRegistry.FIRE_BOSS.get());
            helper.assertTrue(keeper.isAlliedTo(ownedBy(still(helper, EntityType.ZOMBIE), boss)), "an ally's summon is an ally");
            Mob summon = ownedBy(still(helper, EntityType.ZOMBIE), me);
            helper.assertTrue(me.isAlliedTo(summon) && summon.isAlliedTo(me), "owner and summon ally both ways");
            helper.assertFalse(me.isAlliedTo(still(helper, EntityType.VILLAGER)), "a neutral is not an ally");
        } finally {
            me.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void spellEntitiesCountAsTheirOwner(GameTestHelper helper) {
        Player me = MockPlayers.inLevel(helper);
        try {
            helper.assertTrue(Allyship.resolveOwnerChain(new IceTombEntity(helper.getLevel(), me)) == me, "an ice tomb resolves to its owner");
            EnderChain chain = new EnderChain(helper.getLevel(), me, still(helper, EntityType.ZOMBIE), Vec3.ZERO);
            helper.assertTrue(Allyship.resolveOwnerChain(chain) == me, "an ender chain resolves to its owner");
            Entity fireflies = new FireflySwarmProjectile(helper.getLevel(), me, null, 1);
            helper.assertTrue(Allyship.resolveOwnerChain(fireflies) == me, "a firefly swarm resolves to its owner");
            Entity wisp = new WispEntity(helper.getLevel(), me, 1, 0, 0);
            helper.assertTrue(Allyship.resolveOwnerChain(wisp) == me, "a wisp resolves to its owner");
            PortalEntity portal = new PortalEntity(EntityRegistry.PORTAL.get(), helper.getLevel());
            portal.setOwnerUUID(me.getUUID());
            helper.assertTrue(Allyship.resolveOwnerChain(portal) == me, "a portal resolves to its owner");
        } finally {
            me.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void ownerlessEffectsAreNeutral(GameTestHelper helper) {
        Mob zombie = still(helper, EntityType.ZOMBIE);
        Mob villager = still(helper, EntityType.VILLAGER);
        Entity missile = new MagicMissileProjectile(helper.getLevel(), null);
        helper.assertTrue(Allyship.allyshipBetween(missile, zombie) == Allyship.NEUTRAL, "an ownerless missile is neutral to a monster");
        helper.assertTrue(Allyship.allyshipBetween(missile, villager) == Allyship.NEUTRAL, "an ownerless missile is neutral to a villager");
        helper.assertTrue(chainLightningHits(helper, null, zombie) && chainLightningHits(helper, null, villager), "ownerless chain lightning hits anyone");
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void chainLightningHitsWhatItCanHurt(GameTestHelper helper) {
        Player me = MockPlayers.inLevel(helper);
        try {
            helper.assertTrue(chainLightningHits(helper, me, still(helper, EntityType.VILLAGER)), "chain lightning hits a neutral villager");
            helper.assertFalse(chainLightningHits(helper, me, summonedZombie(helper, me, 1, 1)), "chain lightning spares its caster's summon");
        } finally {
            me.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void summonDamageFollowsAllyship(GameTestHelper helper) {
        boolean canAttackOwnSummons = SkillcastingServerConfig.CAN_ATTACK_OWN_SUMMONS.get();
        Player me = MockPlayers.inLevel(helper);
        try {
            SkillcastingServerConfig.CAN_ATTACK_OWN_SUMMONS.set(false);
            Mob summon = summonedZombie(helper, me, 0, 0);
            Mob sibling = summonedZombie(helper, me, 1, 0);
            summon.setNoAi(true);
            sibling.setNoAi(true);
            DamageSource summonSpell = SpellRegistry.MAGIC_MISSILE_SPELL.get().getDamageSource(helper.getLevel(), summon, me);
            DamageSources.applyDamage(sibling, 5, summonSpell);
            DamageSources.applyDamage(me, 5, summonSpell);
            helper.assertTrue(sibling.getHealth() == sibling.getMaxHealth(), "a summon's spell spares its sibling");
            helper.assertTrue(me.getHealth() == me.getMaxHealth(), "a summon's spell spares its owner");
            sibling.hurt(helper.getLevel().damageSources().playerAttack(me), 5);
            helper.assertTrue(sibling.getHealth() == sibling.getMaxHealth(), "an owner's melee spares its summon with the owner config off");
            Mob raised = helper.spawn(EntityType.ZOMBIE, 2, 2, 1);
            raised.setNoAi(true);
            ownedBy(raised, me);
            raised.hurt(helper.getLevel().damageSources().playerAttack(me), 5);
            helper.assertTrue(raised.getHealth() == raised.getMaxHealth(), "a vanilla mob given an owner is gated like a summon");
            Wolf wolf = tamedWolf(helper, me);
            me.attack(wolf);
            helper.assertTrue(wolf.getHealth() < wolf.getMaxHealth(), "vanilla melee on a pet is unchanged");
        } finally {
            SkillcastingServerConfig.CAN_ATTACK_OWN_SUMMONS.set(canAttackOwnSummons);
            me.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void ownArrowHitsSummonWithoutHarm(GameTestHelper helper) {
        Player me = MockPlayers.inLevel(helper);
        try {
            Mob summon = summonedZombie(helper, me, 0, 0);
            Arrow arrow = new Arrow(helper.getLevel(), me, new ItemStack(Items.ARROW), null);
            boolean cancelled = NeoForge.EVENT_BUS.post(new ProjectileImpactEvent(arrow, new EntityHitResult(summon))).isCanceled();
            helper.assertFalse(cancelled, "an owner's arrow hits its summon");
            summon.hurt(summon.damageSources().arrow(arrow, me), 4);
            helper.assertTrue(summon.getHealth() == summon.getMaxHealth(), "an owner's arrow does not hurt its summon");
        } finally {
            me.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void summonArrowSparesOwner(GameTestHelper helper) {
        Mob owner = still(helper, EntityType.VILLAGER);
        owner.setInvulnerable(false);
        SummonedSkeleton skeleton = new SummonedSkeleton(helper.getLevel(), false);
        skeleton.moveTo(helper.absoluteVec(new Vec3(2.5, 2, 2.5)));
        SummonManager.setOwner(skeleton, CasterId.entity(owner));
        helper.getLevel().addFreshEntity(skeleton);
        Arrow arrow = new Arrow(helper.getLevel(), skeleton, new ItemStack(Items.ARROW), null);
        owner.hurt(owner.damageSources().arrow(arrow, skeleton), 4);
        helper.assertTrue(owner.getHealth() == owner.getMaxHealth(), "a summoned skeleton's arrow does not hurt its owner");
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void bypassDamageIgnoresAllyship(GameTestHelper helper) {
        Player me = MockPlayers.inLevel(helper);
        try {
            Mob summon = summonedZombie(helper, me, 0, 0);
            summon.hurt(new DamageSource(helper.getLevel().damageSources().genericKill().typeHolder(), me), Float.MAX_VALUE);
            helper.assertTrue(summon.isDeadOrDying(), "kill damage from the owner still kills a summon");
        } finally {
            me.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void projectilesPassThroughFriends(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        boolean pvp = server.isPvpAllowed();
        var scoreboard = helper.getLevel().getScoreboard();
        Player a = MockPlayers.inLevel(helper);
        Player b = MockPlayers.inLevel(helper);
        PlayerTeam red = scoreboard.addPlayerTeam("allyship_red");
        try {
            server.setPvpAllowed(true);
            scoreboard.addPlayerToTeam(a.getScoreboardName(), red);
            scoreboard.addPlayerToTeam(b.getScoreboardName(), red);
            red.setAllowFriendlyFire(false);
            helper.assertFalse(missileHits(helper, a, b), "a missile passes through a teammate");
            red.setAllowFriendlyFire(true);
            helper.assertTrue(missileHits(helper, a, b), "a missile hits a teammate with friendly fire on");
            scoreboard.removePlayerTeam(red);
            server.setPvpAllowed(false);
            helper.assertFalse(missileHits(helper, a, b), "a missile passes through a player with pvp off");
            helper.assertTrue(missileHits(helper, null, still(helper, EntityType.VILLAGER)), "an ownerless missile hits anyone");
        } finally {
            server.setPvpAllowed(pvp);
            if (scoreboard.getPlayerTeam("allyship_red") != null) {
                scoreboard.removePlayerTeam(red);
            }
            a.discard();
            b.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void unfilteredSpellSparesFriend(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        boolean pvp = server.isPvpAllowed();
        var scoreboard = helper.getLevel().getScoreboard();
        Player caster = MockPlayers.inLevel(helper);
        Player teammate = MockPlayers.inLevel(helper);
        PlayerTeam red = scoreboard.addPlayerTeam("allyship_red");
        try {
            server.setPvpAllowed(true);
            scoreboard.addPlayerToTeam(caster.getScoreboardName(), red);
            scoreboard.addPlayerToTeam(teammate.getScoreboardName(), red);
            red.setAllowFriendlyFire(false);
            caster.moveTo(helper.absoluteVec(new Vec3(1.5, 2, 1.5)), -90, 0);
            teammate.moveTo(helper.absoluteVec(new Vec3(3.5, 2, 1.5)));
            Mob zombie = helper.spawn(EntityType.ZOMBIE, 1, 2, 3);
            zombie.setNoAi(true);
            float zombieHealth = zombie.getHealth();
            float teammateHealth = teammate.getHealth();
            Vec3 teammateMotion = teammate.getDeltaMovement();
            AscensionSpell ascension = SpellRegistry.ASCENSION_SPELL.get();
            CastContext context = SkillcastingManager.buildCastContext(CasterRef.entity(caster), SkillRegistry.holder(ascension), 1, CastSource.of("test", ""));
            ascension.onCast(helper.getLevel(), context);
            helper.assertTrue(zombie.getHealth() < zombieHealth, "ascension hurts the zombie");
            helper.assertTrue(teammate.getHealth() == teammateHealth, "ascension does not hurt a teammate");
            helper.assertTrue(teammate.getDeltaMovement().equals(teammateMotion), "ascension does not push a teammate");
        } finally {
            server.setPvpAllowed(pvp);
            scoreboard.removePlayerTeam(red);
            caster.discard();
            teammate.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void healingCircleFollowsAllyship(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        boolean pvp = server.isPvpAllowed();
        var scoreboard = helper.getLevel().getScoreboard();
        Player caster = MockPlayers.inLevel(helper);
        Player teammate = MockPlayers.inLevel(helper);
        Player stranger = MockPlayers.inLevel(helper);
        Player teamless = MockPlayers.inLevel(helper);
        PlayerTeam red = scoreboard.addPlayerTeam("allyship_red");
        PlayerTeam blue = scoreboard.addPlayerTeam("allyship_blue");
        try {
            server.setPvpAllowed(true);
            scoreboard.addPlayerToTeam(caster.getScoreboardName(), red);
            scoreboard.addPlayerToTeam(teammate.getScoreboardName(), red);
            scoreboard.addPlayerToTeam(stranger.getScoreboardName(), blue);
            Mob villager = still(helper, EntityType.VILLAGER);
            Mob zombie = still(helper, EntityType.ZOMBIE);
            List<LivingEntity> targets = List.of(villager, teammate, teamless, zombie, stranger);
            targets.forEach(target -> target.setHealth(1));
            HealingAoe circle = new HealingAoe(helper.getLevel());
            circle.setOwner(caster);
            circle.setDamage(5);
            targets.forEach(circle::applyEffect);
            helper.assertTrue(villager.getHealth() > 1, "heals a villager");
            helper.assertTrue(teammate.getHealth() > 1, "heals a teammate");
            helper.assertTrue(teamless.getHealth() > 1, "heals a teamless player");
            helper.assertTrue(zombie.getHealth() == 1, "does not heal a zombie");
            helper.assertTrue(stranger.getHealth() == 1, "does not heal another team");
            HealingAoe monsterCircle = new HealingAoe(helper.getLevel());
            monsterCircle.setOwner(still(helper, EntityRegistry.NECROMANCER.get()));
            monsterCircle.setDamage(5);
            monsterCircle.applyEffect(zombie);
            helper.assertTrue(zombie.getHealth() > 1, "a monster's circle heals another monster");
            villager.setHealth(1);
            zombie.setHealth(1);
            HealingAoe ownerless = new HealingAoe(helper.getLevel());
            ownerless.setDamage(5);
            ownerless.applyEffect(villager);
            ownerless.applyEffect(zombie);
            helper.assertTrue(villager.getHealth() > 1 && zombie.getHealth() > 1, "an ownerless circle heals anyone");
        } finally {
            server.setPvpAllowed(pvp);
            scoreboard.removePlayerTeam(red);
            scoreboard.removePlayerTeam(blue);
            caster.discard();
            teammate.discard();
            stranger.discard();
            teamless.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "floor_5x5", timeoutTicks = 40)
    public static void summonJoinsOwnersFightWithNeutral(GameTestHelper helper) {
        Player me = MockPlayers.inLevel(helper);
        Mob cow = helper.spawn(EntityType.COW, 2, 2, 1);
        cow.setNoAi(true);
        Mob summon = summonedZombie(helper, me, 0, 1);
        helper.runAfterDelay(2, () -> me.attack(cow));
        helper.runAfterDelay(6, () -> {
            helper.assertTrue(summon.getTarget() == cow, "a summon joins its owner's fight with a neutral");
            me.discard();
            helper.succeed();
        });
    }

    @GameTest(template = "floor_5x5", timeoutTicks = 40)
    public static void summonDefendsWithoutPickingNeutrals(GameTestHelper helper) {
        Player me = MockPlayers.inLevel(helper);
        Mob villager = helper.spawn(EntityType.VILLAGER, 1, 2, 2);
        Mob idle = helper.spawn(EntityType.ZOMBIE, 2, 2, 1);
        Mob aggressor = helper.spawn(EntityType.ZOMBIE, 2, 2, 0);
        for (Mob mob : List.of(villager, idle, aggressor)) {
            mob.setNoAi(true);
        }
        aggressor.setTarget(me);
        Mob summon = summonedZombie(helper, me, 0, 0);
        helper.onEachTick(() -> {
            if (summon.getTarget() == villager || summon.getTarget() == idle) {
                helper.fail("a summon picks only a mob that targets its owner");
            }
        });
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(summon.getTarget() == aggressor, "a summon defends its owner");
            me.discard();
            helper.succeed();
        });
    }

    @GameTest(template = "floor_5x5", timeoutTicks = 40)
    public static void summonCopiesOwnersNeutralTarget(GameTestHelper helper) {
        Mob owner = still(helper, EntityType.VILLAGER);
        Mob cow = helper.spawn(EntityType.COW, 2, 2, 1);
        cow.setNoAi(true);
        owner.setTarget(cow);
        Mob summon = summonedZombie(helper, owner, 0, 1);
        helper.runAfterDelay(6, () -> {
            helper.assertTrue(summon.getTarget() == cow, "a summon copies its owner's neutral target");
            helper.succeed();
        });
    }

    @GameTest(template = "floor_5x5")
    public static void golemSparesPlayerSummon(GameTestHelper helper) {
        Player me = MockPlayers.inLevel(helper);
        try {
            Mob summon = summonedZombie(helper, me, 0, 0);
            summon.setNoAi(true);
            Mob golem = still(helper, EntityType.IRON_GOLEM);
            golem.setTarget(summon);
            helper.assertTrue(golem.getTarget() == null, "a golem does not pick a player's summon");
            summon.setTarget(golem);
            golem.setTarget(summon);
            helper.assertTrue(golem.getTarget() == summon, "a golem fights a summon that targets it");
            Mob bear = new SummonedPolarBear(EntityRegistry.SUMMONED_POLAR_BEAR.get(), helper.getLevel());
            bear.moveTo(helper.absoluteVec(new Vec3(2.5, 2, 0.5)));
            SummonManager.setOwner(bear, CasterId.entity(me));
            helper.getLevel().addFreshEntity(bear);
            Mob calmGolem = still(helper, EntityType.IRON_GOLEM);
            calmGolem.setTarget(bear);
            helper.assertTrue(calmGolem.getTarget() == bear, "a golem picks a player's non-monster summon");
        } finally {
            me.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "floor_5x5", timeoutTicks = 40)
    public static void summonJoinsOwnersFightWithAnotherSummon(GameTestHelper helper) {
        Player me = MockPlayers.inLevel(helper);
        Mob ally = summonedZombie(helper, me, 0, 1);
        Mob foe = summonedZombie(helper, still(helper, EntityType.VILLAGER), 2, 1);
        foe.setNoAi(true);
        helper.runAfterDelay(2, () -> me.attack(foe));
        helper.runAfterDelay(6, () -> {
            me.discard();
            helper.assertTrue(ally.getTarget() == foe, "a summon joins its owner's fight with a neutral summon");
            helper.succeed();
        });
    }

    @GameTest(template = "floor_5x5")
    public static void acidOrbSparesFriends(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        boolean pvp = server.isPvpAllowed();
        var scoreboard = helper.getLevel().getScoreboard();
        Player caster = MockPlayers.inLevel(helper);
        Player teammate = MockPlayers.inLevel(helper);
        PlayerTeam red = scoreboard.addPlayerTeam("allyship_red");
        try {
            server.setPvpAllowed(true);
            scoreboard.addPlayerToTeam(caster.getScoreboardName(), red);
            scoreboard.addPlayerToTeam(teammate.getScoreboardName(), red);
            red.setAllowFriendlyFire(false);
            Mob summon = summonedZombie(helper, caster, 1, 1);
            summon.setNoAi(true);
            Mob zombie = still(helper, EntityType.ZOMBIE);
            class Probe extends AcidOrb {
                Probe() {
                    super(helper.getLevel(), caster);
                    setPos(teammate.position());
                }

                void burstAt(Entity hit) {
                    onHit(new EntityHitResult(hit));
                }
            }
            new Probe().burstAt(teammate);
            helper.assertTrue(zombie.hasEffect(MobEffectRegistry.REND), "acid orb rends a monster");
            helper.assertFalse(teammate.hasEffect(MobEffectRegistry.REND), "acid orb spares a teammate");
            helper.assertFalse(summon.hasEffect(MobEffectRegistry.REND), "acid orb spares its caster's summon");
        } finally {
            server.setPvpAllowed(pvp);
            scoreboard.removePlayerTeam(red);
            caster.discard();
            teammate.discard();
        }
        helper.succeed();
    }

    private static boolean chainLightningHits(GameTestHelper helper, @Nullable Player owner, Entity target) {
        class Probe extends ChainLightning {
            Probe() {
                super(helper.getLevel(), owner, Vec3.ZERO, still(helper, EntityType.PIG));
            }

            boolean hits() {
                return canHitEntity(target);
            }
        }
        return new Probe().hits();
    }

    // target goals look for a target only at random intervals
    private static boolean findsTarget(Goal goal) {
        for (int i = 0; i < 400; i++) {
            if (goal.canUse()) {
                goal.start();
                return true;
            }
        }
        return false;
    }

    private static boolean missileHits(GameTestHelper helper, @Nullable Player owner, Entity target) {
        class Probe extends MagicMissileProjectile {
            Probe() {
                super(helper.getLevel(), owner);
            }

            boolean hits() {
                return canHitEntity(target);
            }
        }
        return new Probe().hits();
    }

    private static void assertBoth(GameTestHelper helper, Entity a, Entity b, Allyship expected) {
        helper.assertTrue(Allyship.allyshipBetween(a, b) == expected, a + " vs " + b + " should be " + expected + " but is " + Allyship.allyshipBetween(a, b));
        helper.assertTrue(Allyship.allyshipBetween(b, a) == expected, b + " vs " + a + " should be " + expected + " but is " + Allyship.allyshipBetween(b, a));
    }

    private static <T extends Mob> T still(GameTestHelper helper, EntityType<T> type) {
        T mob = helper.spawn(type, 1, 2, 1);
        mob.setNoAi(true);
        mob.setInvulnerable(true);
        return mob;
    }

    private static <T extends Mob> T ownedBy(T summon, Entity owner) {
        SummonManager.setOwner(summon, CasterId.entity(owner));
        return summon;
    }

    private static Player sparedPlayer(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        UUID id = UUID.randomUUID();
        return new ServerPlayer(level.getServer(), level, new GameProfile(id, id.toString().substring(0, 16)), ClientInformation.createDefault()) {
            @Override
            public boolean canHarmPlayer(Player other) {
                return false;
            }
        };
    }

    private static Wolf tamedWolf(GameTestHelper helper, Player owner) {
        Wolf wolf = new Wolf(EntityType.WOLF, helper.getLevel());
        wolf.setNoAi(true);
        wolf.tame(owner);
        wolf.moveTo(helper.absoluteVec(new Vec3(1.5, 2, 1.5)));
        helper.getLevel().addFreshEntity(wolf);
        return wolf;
    }

    // a summon, so the summon damage rules apply to it
    private static Mob summonedZombie(GameTestHelper helper, Entity owner, int x, int z) {
        SummonedZombie summon = new SummonedZombie(helper.getLevel(), false);
        summon.moveTo(helper.absoluteVec(new Vec3(x + 0.5, 2, z + 0.5)));
        SummonManager.setOwner(summon, CasterId.entity(owner));
        helper.getLevel().addFreshEntity(summon);
        return summon;
    }
}
