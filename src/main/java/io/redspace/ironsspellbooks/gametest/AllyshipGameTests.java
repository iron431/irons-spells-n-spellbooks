package io.redspace.ironsspellbooks.gametest;

import com.mojang.authlib.GameProfile;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.capabilities.magic.SummonManager;
import io.redspace.ironsspellbooks.config.ServerConfigs;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.entity.mobs.SummonedZombie;
import io.redspace.ironsspellbooks.entity.spells.ender_chain.EnderChain;
import io.redspace.ironsspellbooks.entity.spells.HealingAoe;
import io.redspace.ironsspellbooks.entity.spells.ice_tomb.IceTombEntity;
import io.redspace.ironsspellbooks.entity.spells.magic_missile.MagicMissileProjectile;
import io.redspace.ironsspellbooks.registries.EntityRegistry;
import io.redspace.ironsspellbooks.spells.lightning.AscensionSpell;
import io.redspace.skillcasting.data.CastContext;
import io.redspace.skillcasting.data.cast.CastSource;
import io.redspace.skillcasting.data.cast.CasterRef;
import io.redspace.skillcasting.lifecycle.SkillcastingManager;
import io.redspace.skillcasting.registry.SkillRegistry;
import io.redspace.skillcasting.relation.Allyship;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import java.util.concurrent.atomic.AtomicInteger;

@GameTestHolder(IronsSpellbooks.MODID)
@PrefixGameTestTemplate(false)
public class AllyshipGameTests {
    private static final AtomicInteger PLAYER_COUNTER = new AtomicInteger();

    @GameTest(template = "empty")
    public static void sidesAndStrangers(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        boolean pvp = server.isPvpAllowed();
        Player me = player(helper);
        Player other = player(helper);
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

    @GameTest(template = "empty")
    public static void teamsDecideBetweenTeamedRoots(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        boolean pvp = server.isPvpAllowed();
        var scoreboard = helper.getLevel().getScoreboard();
        Player a = player(helper);
        Player b = player(helper);
        Player loner = player(helper);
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

    @GameTest(template = "empty")
    public static void ownersShareARoot(GameTestHelper helper) {
        Player me = player(helper);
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

    @GameTest(template = "empty")
    public static void targetingMakesChainsHostile(GameTestHelper helper) {
        Player me = player(helper);
        try {
            Mob villager = still(helper, EntityType.VILLAGER);
            Mob summon = ownedBy(still(helper, EntityType.ZOMBIE), me);
            Mob sibling = ownedBy(still(helper, EntityType.ZOMBIE), me);
            summon.setTarget(villager);
            assertBoth(helper, villager, summon, Allyship.HOSTILE);
            assertBoth(helper, villager, me, Allyship.NEUTRAL);
            summon.setTarget(null);
            Mob golem = still(helper, EntityType.IRON_GOLEM);
            golem.setTarget(summon);
            assertBoth(helper, golem, me, Allyship.HOSTILE);
            assertBoth(helper, golem, sibling, Allyship.HOSTILE);
            golem.setTarget(null);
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

    @GameTest(template = "empty")
    public static void alliedRootsAreFriends(GameTestHelper helper) {
        Mob keeper = still(helper, EntityRegistry.KEEPER.get());
        Mob boss = still(helper, EntityRegistry.FIRE_BOSS.get());
        assertBoth(helper, keeper, boss, Allyship.FRIEND);
        assertBoth(helper, keeper, ownedBy(still(helper, EntityType.ZOMBIE), boss), Allyship.FRIEND);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void pvpSelfAndOwnerConfigShapeAllyship(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        boolean pvp = server.isPvpAllowed();
        boolean canAttackOwnSummons = ServerConfigs.CAN_ATTACK_OWN_SUMMONS.get();
        Player me = player(helper);
        Player other = player(helper);
        try {
            Mob summon = ownedBy(still(helper, EntityType.ZOMBIE), me);
            Mob sibling = ownedBy(still(helper, EntityType.ZOMBIE), me);
            Wolf wolf = tamedWolf(helper, me);
            server.setPvpAllowed(false);
            assertBoth(helper, me, other, Allyship.FRIEND);
            assertBoth(helper, summon, other, Allyship.FRIEND);
            server.setPvpAllowed(true);
            Arrow arrow = new Arrow(helper.getLevel(), me, new ItemStack(Items.ARROW), null);
            ServerConfigs.CAN_ATTACK_OWN_SUMMONS.set(false);
            assertBoth(helper, me, summon, Allyship.FRIEND);
            ServerConfigs.CAN_ATTACK_OWN_SUMMONS.set(true);
            helper.assertTrue(Allyship.allyshipBetween(me, me) == Allyship.FRIEND, "a player heals itself but never hurts itself");
            helper.assertTrue(Allyship.allyshipBetween(arrow, me) == Allyship.FRIEND, "an own arrow never hits its shooter");
            helper.assertTrue(Allyship.allyshipBetween(me, summon) == Allyship.NEUTRAL, "owner config on");
            helper.assertTrue(Allyship.allyshipBetween(summon, me) == Allyship.FRIEND, "a summon never hurts its owner");
            helper.assertTrue(Allyship.allyshipBetween(arrow, summon) == Allyship.FRIEND, "own projectiles pass through own summons");
            helper.assertTrue(Allyship.allyshipBetween(me, wolf) == Allyship.NEUTRAL, "owner config covers pets");
            assertBoth(helper, summon, sibling, Allyship.FRIEND);
            DamageSource melee = new DamageSource(helper.getLevel().damageSources().mobAttack(summon).typeHolder(), summon, me);
            helper.assertFalse(Allyship.canHurt(melee, sibling), "a summon's melee is the summon's hit");
        } finally {
            server.setPvpAllowed(pvp);
            ServerConfigs.CAN_ATTACK_OWN_SUMMONS.set(canAttackOwnSummons);
            me.discard();
            other.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void questionsFollowAllyship(GameTestHelper helper) {
        Player me = player(helper);
        try {
            Mob summon = ownedBy(still(helper, EntityType.ZOMBIE), me);
            Mob villager = still(helper, EntityType.VILLAGER);
            Mob zombie = still(helper, EntityType.ZOMBIE);
            helper.assertFalse(Allyship.canTarget(summon, villager), "a summon never picks a neutral target");
            helper.assertTrue(Allyship.canHurt(summon, villager), "a summon may answer a neutral");
            helper.assertTrue(Allyship.canTarget(summon, zombie), "a summon picks a hostile target");
            helper.assertFalse(Allyship.canHurt(summon, me), "a summon never answers its owner");
            helper.assertTrue(Allyship.allyshipBetween(null, villager) == Allyship.NEUTRAL && Allyship.allyshipBetween(null, zombie) == Allyship.NEUTRAL, "a null actor is neutral to anyone");
        } finally {
            me.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void chainEdgeCases(GameTestHelper helper) {
        Mob a = still(helper, EntityType.ZOMBIE);
        Mob b = ownedBy(still(helper, EntityType.ZOMBIE), a);
        SummonManager.setOwner(a, b);
        Allyship.allyshipBetween(a, b);
        Allyship.canTarget(a, b);
        Mob x = still(helper, EntityType.ZOMBIE);
        Mob y = ownedBy(still(helper, EntityType.ZOMBIE), x);
        Mob z = ownedBy(still(helper, EntityType.ZOMBIE), y);
        SummonManager.setOwner(x, z);
        helper.assertTrue(Allyship.root(x) == x, "an owner loop has no root");
        x.isAlliedTo(still(helper, EntityType.VILLAGER));
        Player me = player(helper);
        Mob orphan = ownedBy(still(helper, EntityType.ZOMBIE), me);
        me.discard();
        helper.assertTrue(Allyship.root(orphan) == orphan, "an unloaded owner ends the chain");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void vanillaAllianceFollowsOwners(GameTestHelper helper) {
        Player me = player(helper);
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

    @GameTest(template = "empty")
    public static void spellEntitiesCountAsTheirOwner(GameTestHelper helper) {
        Player me = player(helper);
        try {
            helper.assertTrue(Allyship.root(new IceTombEntity(helper.getLevel(), me)) == me, "an ice tomb resolves to its owner");
            EnderChain chain = new EnderChain(helper.getLevel(), me, still(helper, EntityType.ZOMBIE), Vec3.ZERO);
            helper.assertTrue(Allyship.root(chain) == me, "an ender chain resolves to its owner");
        } finally {
            me.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void summonDamageFollowsAllyship(GameTestHelper helper) {
        boolean canAttackOwnSummons = ServerConfigs.CAN_ATTACK_OWN_SUMMONS.get();
        Player me = player(helper);
        try {
            ServerConfigs.CAN_ATTACK_OWN_SUMMONS.set(false);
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
            ServerConfigs.CAN_ATTACK_OWN_SUMMONS.set(canAttackOwnSummons);
            me.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void ownArrowHitsSummonWithoutHarm(GameTestHelper helper) {
        Player me = player(helper);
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

    @GameTest(template = "empty")
    public static void bypassDamageIgnoresAllyship(GameTestHelper helper) {
        Player me = player(helper);
        try {
            Mob summon = summonedZombie(helper, me, 0, 0);
            summon.hurt(new DamageSource(helper.getLevel().damageSources().genericKill().typeHolder(), me), Float.MAX_VALUE);
            helper.assertTrue(summon.isDeadOrDying(), "kill damage from the owner still kills a summon");
        } finally {
            me.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void projectilesPassThroughFriends(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        boolean pvp = server.isPvpAllowed();
        var scoreboard = helper.getLevel().getScoreboard();
        Player a = player(helper);
        Player b = player(helper);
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

    @GameTest(template = "empty")
    public static void unfilteredSpellSparesFriend(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        boolean pvp = server.isPvpAllowed();
        var scoreboard = helper.getLevel().getScoreboard();
        Player caster = player(helper);
        Player teammate = player(helper);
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

    @GameTest(template = "empty")
    public static void healingCircleFollowsAllyship(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        boolean pvp = server.isPvpAllowed();
        var scoreboard = helper.getLevel().getScoreboard();
        Player caster = player(helper);
        Player teammate = player(helper);
        Player stranger = player(helper);
        Player teamless = player(helper);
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

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void summonJoinsOwnersFightWithNeutral(GameTestHelper helper) {
        Player me = player(helper);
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

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void summonDefendsWithoutPickingNeutrals(GameTestHelper helper) {
        Player me = player(helper);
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

    @GameTest(template = "empty")
    public static void golemSparesPlayerSummon(GameTestHelper helper) {
        Player me = player(helper);
        try {
            Mob summon = summonedZombie(helper, me, 0, 0);
            summon.setNoAi(true);
            Mob golem = still(helper, EntityType.IRON_GOLEM);
            golem.setTarget(summon);
            helper.assertTrue(golem.getTarget() == null, "a golem does not pick a player's summon");
            summon.setTarget(golem);
            golem.setTarget(summon);
            helper.assertTrue(golem.getTarget() == summon, "a golem fights a summon that targets it");
        } finally {
            me.discard();
        }
        helper.succeed();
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

    // added to the level so the summon manager can look the owner up
    private static Player player(GameTestHelper helper) {
        var profile = new GameProfile(UUID.randomUUID(), "allyship-" + PLAYER_COUNTER.incrementAndGet());
        Player player = new Player(helper.getLevel(), helper.absolutePos(new BlockPos(1, 2, 1)), 0.0F, profile) {
            @Override
            public boolean isSpectator() {
                return false;
            }

            @Override
            public boolean isCreative() {
                return false;
            }
        };
        helper.getLevel().addFreshEntity(player);
        return player;
    }

    private static <T extends Mob> T still(GameTestHelper helper, EntityType<T> type) {
        T mob = helper.spawn(type, 1, 2, 1);
        mob.setNoAi(true);
        mob.setInvulnerable(true);
        return mob;
    }

    private static <T extends Mob> T ownedBy(T summon, Entity owner) {
        SummonManager.setOwner(summon, owner);
        return summon;
    }

    // test players are not in the level's player list, so vanilla cannot find the owner
    private static Wolf tamedWolf(GameTestHelper helper, Player owner) {
        Wolf wolf = new Wolf(EntityType.WOLF, helper.getLevel()) {
            @Override
            public LivingEntity getOwner() {
                return owner;
            }
        };
        wolf.setNoAi(true);
        wolf.tame(owner);
        wolf.moveTo(helper.absoluteVec(new Vec3(1.5, 2, 1.5)));
        helper.getLevel().addFreshEntity(wolf);
        return wolf;
    }

    // an IMagicSummon, so the summon damage rules apply to it
    private static Mob summonedZombie(GameTestHelper helper, Player owner, int x, int z) {
        SummonedZombie summon = new SummonedZombie(helper.getLevel(), false);
        summon.moveTo(helper.absoluteVec(new Vec3(x + 0.5, 2, z + 0.5)));
        SummonManager.setOwner(summon, owner);
        helper.getLevel().addFreshEntity(summon);
        return summon;
    }
}
