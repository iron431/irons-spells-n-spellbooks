package io.redspace.ironsspellbooks.gametest;

import io.redspace.skillcasting.cast.SkillcastingData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import io.redspace.ironsspellbooks.entity.mobs.goals.WizardAttackGoal;
import io.redspace.ironsspellbooks.registries.ComponentRegistry;
import io.redspace.ironsspellbooks.registries.EntityRegistry;
import io.redspace.ironsspellbooks.entity.mobs.wizards.pyromancer.PyromancerEntity;
import io.redspace.ironsspellbooks.data.MagicData;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.skillcasting.cast.EntityCasterRef;
import io.redspace.skillcasting.cast.CastResult;
import net.minecraft.network.chat.Component;
import io.redspace.skillcasting.cast.PositionAnchor;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.minecraft.world.level.ChunkPos;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.Entity;
import io.redspace.ironsspellbooks.entity.spells.fireball.MagicFireball;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import io.redspace.skillcasting.container.ISkillContainer;
import io.redspace.skillcasting.cast.VirtualCasterManager;
import io.redspace.skillcasting.cast.VirtualCasterRef;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.util.Unit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import io.redspace.skillcasting.cast.BlockCasterRef;
import io.redspace.skillcasting.event.SkillCastEvent;
import io.redspace.ironsspellbooks.spells.SpellcastingComponentTypes;
import io.redspace.ironsspellbooks.spells.SpellCastSources;
import io.redspace.ironsspellbooks.spells.SpellRarity;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import io.netty.buffer.Unpooled;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.data.UpgradeData;
import io.redspace.ironsspellbooks.data.ManaChangeSource;
import io.redspace.ironsspellbooks.events.ChangeManaEvent;
import io.redspace.ironsspellbooks.registries.AttributeRegistry;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.item.armor.UpgradeOrbType;
import io.redspace.ironsspellbooks.item.spell_containers.ImbuedContainer;
import io.redspace.ironsspellbooks.item.spell_containers.ScrollContainer;
import io.redspace.ironsspellbooks.player.SpinAttackType;
import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import io.redspace.skillcasting.event.BuildCooldownEvent;
import io.redspace.skillcasting.event.GatherSkillSelectionEvent;
import io.redspace.skillcasting.event.SkillRecastEvent;
import io.redspace.skillcasting.skill.AbstractSkill;
import io.redspace.skillcasting.cast.CastContext;
import io.redspace.skillcasting.cast.CastEndReason;
import io.redspace.skillcasting.cast.CastSource;
import io.redspace.skillcasting.cast.CasterRef;
import io.redspace.skillcasting.component.CastComponentMap;
import io.redspace.skillcasting.recast.RecastInstance;
import io.redspace.skillcasting.recast.RecastManager;
import io.redspace.skillcasting.selection.SkillSelection;
import io.redspace.skillcasting.selection.SkillSelectionManager;
import io.redspace.skillcasting.selection.SkillSelectionPriority;
import io.redspace.skillcasting.container.SkillContainer;
import io.redspace.skillcasting.skill.SkillData;
import io.redspace.skillcasting.container.SkillSlot;
import io.redspace.skillcasting.cast.SkillcastingManager;
import io.redspace.skillcasting.registry.SkillRegistry;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.util.SkillcastingUtils;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

@GameTestHolder(IronsSpellbooks.MODID)
@PrefixGameTestTemplate(false)
public class SkillcastingGameTests {

    @GameTest(template = "empty")
    public static void equalPrioritySortsBySource(GameTestHelper helper) {
        var container = SkillContainer.fromSerialized(1, false, false, List.of());
        var b = new GatherSkillSelectionEvent.Source(container, CastSource.of("b", "head"), SkillSelectionPriority.ARMOR);
        var a = new GatherSkillSelectionEvent.Source(container, CastSource.of("a", "chest"), SkillSelectionPriority.ARMOR);

        var forward = new ArrayList<>(List.of(b, a));
        var reversed = new ArrayList<>(List.of(a, b));
        forward.sort(GatherSkillSelectionEvent.Source.ORDER);
        reversed.sort(GatherSkillSelectionEvent.Source.ORDER);

        helper.assertTrue(forward.equals(List.of(a, b)), "[b, a] should sort to [a, b]");
        helper.assertTrue(reversed.equals(List.of(a, b)), "[a, b] should stay [a, b]");

        var feet = new GatherSkillSelectionEvent.Source(container, CastSource.of("same", "feet"), SkillSelectionPriority.ARMOR);
        var head = new GatherSkillSelectionEvent.Source(container, CastSource.of("same", "head"), SkillSelectionPriority.ARMOR);
        var feetFirst = new ArrayList<>(List.of(feet, head));
        var headFirst = new ArrayList<>(List.of(head, feet));
        feetFirst.sort(GatherSkillSelectionEvent.Source.ORDER);
        headFirst.sort(GatherSkillSelectionEvent.Source.ORDER);
        helper.assertTrue(feetFirst.equals(List.of(head, feet)) && headFirst.equals(List.of(head, feet)), "head should sort before feet");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void sourcesInOneHandKeepSeparateSelections(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        ImbuedContainer.set(sword, ImbuedContainer.create(false, new SkillData(SpellRegistry.ICICLE_SPELL, 1)));
        player.setItemSlot(EquipmentSlot.MAINHAND, sword);
        Consumer<GatherSkillSelectionEvent> addWeaponSkill = event -> {
            if (event.getEntity() == player) {
                event.addSource(ISkillContainer.create(false, new SkillData(SpellRegistry.FIREBALL_SPELL, 1)), CastSource.of("test", EquipmentSlot.MAINHAND), SkillSelectionPriority.PRIMARY_SKILL_SOURCE);
            }
        };
        NeoForge.EVENT_BUS.addListener(GatherSkillSelectionEvent.class, addWeaponSkill);
        try {
            for (int i = 0; i < 2; i++) {
                var manager = new SkillSelectionManager(new SkillSelection("mainhand", i));
                manager.refresh(player);
                helper.assertTrue(manager.getSkillCount() == 2, "both sources should be listed, was " + manager.getAllOptions());
                helper.assertTrue(manager.getSelectionIndex() == i, "skill " + i + " should stay selected, was " + manager.getSelectionIndex());
            }

            ItemStack chestplate = new ItemStack(Items.DIAMOND_CHESTPLATE);
            ImbuedContainer.set(chestplate, ImbuedContainer.create(true, new SkillData(SpellRegistry.FIREBALL_SPELL, 5)));
            var manager = new SkillSelectionManager(new SkillSelection("mainhand", 1));
            manager.refresh(player);
            AbstractSkill selected = manager.getSelection().getSkill();
            player.setItemSlot(EquipmentSlot.CHEST, chestplate);
            manager.refresh(player);
            helper.assertTrue(manager.getSelection().getSkill() == selected, "armor should not change the weapon's selected skill, was " + manager.getSelection());
        } finally {
            NeoForge.EVENT_BUS.unregister(addWeaponSkill);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void heldLegacyImbueCastsAsImbue(GameTestHelper helper) {
        ServerPlayer player = MockPlayers.inLevel(helper);
        ItemStack staff = new ItemStack(ItemRegistry.GRAYBEARD_STAFF.get());
        staff.set(ComponentRegistry.SPELL_CONTAINER, ImbuedContainer.create(false, new SkillData(SpellRegistry.FIREBALL_SPELL, 3)));
        player.setItemSlot(EquipmentSlot.MAINHAND, staff);
        helper.runAfterDelay(2, () -> {
            // the mock player is not ticked by a connection
            player.doTick();
            var options = SkillcastingData.get(player).selectionManager().getAllOptions();
            helper.assertTrue(options.size() == 1 && options.getFirst().getLevel() == 3 && options.getFirst().castSource().isType(SpellCastSources.IMBUE),
                    "the staff should offer its level 3 imbue, was " + options);
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void rightClickMidCastKeepsStaffCast(GameTestHelper helper) {
        ServerPlayer player = MockPlayers.inLevel(helper);
        ItemStack staff = new ItemStack(ItemRegistry.GRAYBEARD_STAFF.get());
        ImbuedContainer.set(staff, ImbuedContainer.create(false, new SkillData(SpellRegistry.FIREBALL_SPELL, 1)));
        player.setItemSlot(EquipmentSlot.MAINHAND, staff);
        MagicData.get(player).setMana(100);
        SkillcastingData data = SkillcastingData.get(player);
        SkillcastingManager.refreshSelection(player);

        for (int i = 0; i < 2; i++) {
            player.gameMode.useItem(player, player.level(), staff, InteractionHand.MAIN_HAND);
            helper.assertTrue(data.isCasting(), "Fireball should be casting after right-click " + (i + 1));
        }
        SkillcastingManager.cancelCast(CasterRef.entity(player), CastEndReason.INTERRUPTED);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void managerCopyDoesNotShareSelection(GameTestHelper helper) {
        var original = new SkillSelectionManager(new SkillSelection("mainhand", 0));
        var copy = original.copy();

        copy.getSkillSelection().makeSelection("offhand", 3);

        helper.assertTrue(original.getSkillSelection().index() == 0, "original index changed to " + original.getSkillSelection().index());
        helper.assertTrue("mainhand".equals(original.getSkillSelection().equipmentSlot()), "original slot changed to " + original.getSkillSelection().equipmentSlot());
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void recastExhaustCooldownOnce(GameTestHelper helper) {
        assertRecastFinishCooldownOnce(helper, (caster, skill) -> {
            RecastManager recasts = caster.skillcastingData().recasts();
            startRecast(caster, skill);
            for (int i = 0; i < 100 && recasts.handleRecastConsumption(recastableContext(caster, skill)); i++) {
            }
        });
    }

    @GameTest(template = "empty")
    public static void recastTimeoutCooldownOnce(GameTestHelper helper) {
        assertRecastFinishCooldownOnce(helper, (caster, skill) -> {
            RecastManager recasts = caster.skillcastingData().recasts();
            startRecast(caster, skill);
            for (int i = 0; i < 20_000 && recasts.hasRecast(skill); i++) {
                recasts.tick(caster);
            }
        });
    }

    @GameTest(template = "empty")
    public static void recastExhaustByCastingCooldownOnce(GameTestHelper helper) {
        assertRecastFinishCooldownOnce(helper, (caster, skill) -> {
            RecastManager recasts = caster.skillcastingData().recasts();
            for (int i = 0; i < 100 && (i == 0 || recasts.hasRecast(skill)); i++) {
                SkillcastingManager.initiateCast(caster, recastableContext(caster, skill));
                SkillcastingManager.cancelCast(caster, CastEndReason.COMPLETED);
            }
        });
    }

    @GameTest(template = "empty")
    public static void attributesModifyCastComponents(GameTestHelper helper) {
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 1, 1, 1);
        CasterRef caster = CasterRef.entity(zombie);
        Holder<AbstractSkill> firebolt = SkillRegistry.holder(SpellRegistry.FIREBOLT_SPELL.get());

        CastContext unmodified = fireboltContext(caster, firebolt);
        helper.assertTrue(unmodified.getOrNull(SkillcastingComponentTypes.PROJECTILE_SPEED) == 1.75f, "firebolt speed should be 1.75");
        helper.assertFalse(unmodified.has(SkillcastingComponentTypes.CAST_RANGE), "firebolt should not set a range");
        helper.assertFalse(unmodified.has(SkillcastingComponentTypes.PROJECTILE_PIERCE), "firebolt should not set pierce");

        addModifier(helper, zombie, AttributeRegistry.SPELL_PROJECTILE_SPEED, modifier("speed", 0.2, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        addModifier(helper, zombie, AttributeRegistry.SPELL_RANGE, modifier("range_base", 0.5, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        CastContext percentOnly = fireboltContext(caster, firebolt);
        helper.assertTrue(Math.abs(percentOnly.getOrNull(SkillcastingComponentTypes.PROJECTILE_SPEED) - 2.1f) < 1e-5, "speed 1.75 with +20% should be 2.1");
        helper.assertFalse(percentOnly.has(SkillcastingComponentTypes.CAST_RANGE), "percent alone should not create a range");

        addModifier(helper, zombie, AttributeRegistry.SPELL_RANGE, modifier("range_flat", 1, AttributeModifier.Operation.ADD_VALUE));
        addModifier(helper, zombie, AttributeRegistry.SPELL_RANGE, modifier("range_total", 1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        addModifier(helper, zombie, AttributeRegistry.SPELL_PIERCING, modifier("pierce", 2, AttributeModifier.Operation.ADD_VALUE));
        CastContext withFlat = fireboltContext(caster, firebolt);
        helper.assertTrue(Math.abs(withFlat.getOrNull(SkillcastingComponentTypes.CAST_RANGE) - 3f) < 1e-5, "range (0 + 1) * 1.5 * 2 should be 3");
        helper.assertTrue(withFlat.getOrNull(SkillcastingComponentTypes.PROJECTILE_PIERCE) == 2, "pierce 0 + 2 should be 2");
        for (Holder<AbstractSkill> infinitePierce : List.<Holder<AbstractSkill>>of(SpellRegistry.ICICLE_SPELL, SpellRegistry.MAGIC_ARROW_SPELL)) {
            CastContext context = SkillcastingManager.buildCastContext(caster, infinitePierce, 1, CastSource.EMPTY);
            helper.assertTrue(context.getOrDefault(SkillcastingComponentTypes.PROJECTILE_PIERCE, 0) == -1, "infinite pierce + 2 should stay infinite");
        }

        attribute(helper, zombie, AttributeRegistry.SPELL_PIERCING).removeModifier(IronsSpellbooks.id("test_pierce"));
        CastContext flatRemoved = fireboltContext(caster, firebolt);
        helper.assertFalse(flatRemoved.has(SkillcastingComponentTypes.PROJECTILE_PIERCE), "a removed flat modifier should not create pierce");

        addModifier(helper, zombie, AttributeRegistry.SPELL_PIERCING, modifier("pierce", -1, AttributeModifier.Operation.ADD_VALUE));
        CastContext reduced = fireboltContext(caster, firebolt);
        helper.assertTrue(reduced.getOrNull(SkillcastingComponentTypes.PROJECTILE_PIERCE) == 0, "pierce 0 - 1 should be 0");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void contextFireAndFreezeTicksReachTarget(GameTestHelper helper) {
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 1, 1, 1);
        CasterRef caster = CasterRef.entity(zombie);
        Holder<AbstractSkill> firebolt = SkillRegistry.holder(SpellRegistry.FIREBOLT_SPELL.get());
        CastContext context = fireboltContext(caster, firebolt);
        context.set(SkillcastingComponentTypes.FIRE_TICKS, 100);
        context.set(SkillcastingComponentTypes.FREEZE_TICKS, 30);
        Zombie target = helper.spawn(EntityType.ZOMBIE, 2, 1, 2);

        DamageSources.applyDamage(target, 1, SpellRegistry.FIREBOLT_SPELL.get().getDamageSource(context, false));

        helper.assertTrue(target.getRemainingFireTicks() == 100, "burn should be 100, was " + target.getRemainingFireTicks());
        helper.assertTrue(target.getTicksFrozen() == 30 * DamageSources.FREEZE_THAW_RATE, "frozen ticks should be 60, was " + target.getTicksFrozen());
        zombie.discard();
        target.discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void unknownIdsDropOnlyTheirEntry(GameTestHelper helper) {
        var registryAccess = helper.getLevel().registryAccess();
        var ops = RegistryOps.create(JsonOps.INSTANCE, registryAccess);

        var container = SkillContainer.fromSerialized(2, true, false, List.of(
                SkillSlot.of(new SkillData(SpellRegistry.FIREBOLT_SPELL.get(), 1), 0),
                SkillSlot.of(new SkillData(SpellRegistry.FIREBALL_SPELL.get(), 1), 1)));
        JsonObject containerJson = SkillContainer.CODEC.encodeStart(ops, container).getOrThrow().getAsJsonObject();
        containerJson.getAsJsonArray("data").get(1).getAsJsonObject().getAsJsonObject("skill").addProperty("skill", "irons_spellbooks:missing");
        var slots = SkillContainer.CODEC.parse(ops, containerJson).getOrThrow().getActiveSkills();
        helper.assertTrue(slots.size() == 1 && slots.get(0).getSkill() == SpellRegistry.FIREBOLT_SPELL.get(), "container should keep only firebolt, kept " + slots);

        var components = new CastComponentMap();
        components.set(SkillcastingComponentTypes.SKILL_LEVEL.get(), 3);
        JsonObject componentsJson = CastComponentMap.COMPONENT_CODEC.encodeStart(ops, components).getOrThrow().getAsJsonObject();
        componentsJson.addProperty("skillcasting:missing", 1);
        componentsJson.addProperty(SkillcastingComponentTypes.CAST_START_ANIMATION.getId().toString(), 1);
        var decodedComponents = CastComponentMap.COMPONENT_CODEC.parse(ops, componentsJson).getOrThrow();
        helper.assertTrue(Integer.valueOf(3).equals(decodedComponents.getOrNull(SkillcastingComponentTypes.SKILL_LEVEL.get())), "skill level should survive unknown and non-persisted components");

        Holder<UpgradeOrbType> fire = registryAccess.registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY).getHolderOrThrow(UpgradeOrbTypeRegistry.FIRE_SPELL_POWER);
        JsonObject upgradeJson = UpgradeData.REAL_CODEC.encodeStart(ops, new UpgradeData(Map.of(fire, 2), "chest")).getOrThrow().getAsJsonObject();
        upgradeJson.getAsJsonObject("upgrades").addProperty("irons_spellbooks:missing", 1);
        var upgrades = UpgradeData.CODEC.parse(ops, upgradeJson).getOrThrow().upgrades();
        helper.assertTrue(upgrades.size() == 1 && upgrades.get(fire) == 2, "upgrades should keep only fire power, kept " + upgrades);
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void continuousCastPulsesEveryInterval(GameTestHelper helper) {
        Zombie inTick = stillZombie(helper);
        Zombie betweenTicks = stillZombie(helper);
        Map<Entity, Long> starts = new HashMap<>();
        Map<Entity, List<Long>> pulses = new HashMap<>(Map.of(inTick, new ArrayList<>(), betweenTicks, new ArrayList<>()));
        Consumer<SkillCastEvent.PostCast> onPulse = event -> {
            if (event.getCastContext().caster() instanceof EntityCasterRef entity && pulses.containsKey(entity.entity())) {
                pulses.get(entity.entity()).add(helper.getLevel().getGameTime());
            }
        };
        NeoForge.EVENT_BUS.addListener(SkillCastEvent.PostCast.class, onPulse);
        Consumer<Zombie> startCast = caster -> {
            CasterRef ref = CasterRef.entity(caster);
            CastContext context = SkillcastingManager.buildCastContext(ref, SkillRegistry.holder(SpellRegistry.CLOUD_OF_REGENERATION_SPELL.get()), 1, CastSource.of("test", ""));
            context.set(SkillcastingComponentTypes.CAST_TIME, 30);
            starts.put(caster, helper.getLevel().getGameTime());
            helper.assertTrue(SkillcastingManager.initiateCast(ref, context), "continuous cast should start");
        };
        startCast.accept(inTick);
        MinecraftServer server = helper.getLevel().getServer();
        server.tell(new TickTask(server.getTickCount(), () -> startCast.accept(betweenTicks)));
        helper.runAfterDelay(45, () -> {
            NeoForge.EVENT_BUS.unregister(onPulse);
            pulses.forEach((caster, times) -> {
                helper.assertTrue(times.size() == 4, "30 ticks at interval 10 should cast 4 times, got " + times);
                helper.assertTrue(times.get(0).equals(starts.get(caster)), "first pulse should read the start game time, started " + starts.get(caster) + ", pulsed " + times);
                for (int i = 1; i < times.size(); i++) {
                    helper.assertTrue(times.get(i) - times.get(i - 1) == 10, "pulses should be 10 ticks apart, got " + times);
                }
            });
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void spellRarityMatchesLevelBrackets(GameTestHelper helper) {
        List<String> failures = new ArrayList<>();
        for (AbstractSpell spell : SpellRegistry.getEnabledSpells()) {
            String name = spell.getSkillId() + " (" + spell.getMinRarity() + ", levels " + spell.getMinLevel() + "-" + spell.getMaxLevel() + ")";
            for (int level = spell.getMinLevel(); level <= spell.getMaxLevel(); level++) {
                SpellRarity expected = bracketRarity(spell, level);
                if (spell.getRarity(level) != expected) {
                    failures.add(name + " level " + level + " is " + spell.getRarity(level) + ", expected " + expected);
                }
            }
            for (SpellRarity rarity : SpellRarity.values()) {
                int level = spell.getMinLevelForRarity(rarity);
                if (rarity.compareRarity(spell.getMinRarity()) < 0) {
                    if (level != 0) {
                        failures.add(name + " " + rarity + " ink gives level " + level + " below its min rarity");
                    }
                    continue;
                }
                boolean reaches = spell.getRarity(level).compareRarity(rarity) >= 0;
                boolean lowest = level == spell.getMinLevel() || spell.getRarity(level - 1).compareRarity(rarity) < 0;
                boolean noLevelReaches = level == spell.getMaxLevel() && !reaches;
                if (!(reaches && lowest) && !noLevelReaches) {
                    failures.add(name + " " + rarity + " ink gives level " + level + " (" + spell.getRarity(level) + ")");
                }
                boolean enoughLevels = spell.getMaxLevel() - spell.getMinLevel() >= SpellRarity.LEGENDARY.getValue() - spell.getMinRarity().getValue();
                if (enoughLevels && spell.getRarity(level) != rarity) {
                    failures.add(name + " has no " + rarity + " level");
                }
            }
        }
        helper.assertTrue(failures.isEmpty(), failures.size() + " rarity mismatches, first: " + String.join("; ", failures.subList(0, Math.min(3, failures.size()))));
        helper.succeed();
    }

    // a level's share of the max level falls in the brackets of the rarity config, from the spell's min rarity up
    private static SpellRarity bracketRarity(AbstractSpell spell, int level) {
        int minLevel = spell.getMinLevel();
        int maxLevel = spell.getMaxLevel();
        if (maxLevel <= minLevel || level <= minLevel) {
            return spell.getMinRarity();
        }
        if (level >= maxLevel) {
            return SpellRarity.LEGENDARY;
        }
        double progress = level / (double) maxLevel;
        List<Double> brackets = SpellRarity.getRawRarityConfig().subList(spell.getMinRarity().getValue(), SpellRarity.LEGENDARY.getValue() + 1);
        double total = brackets.stream().mapToDouble(Double::doubleValue).sum();
        double reached = 0;
        for (int i = 0; i < brackets.size(); i++) {
            reached += brackets.get(i) / total;
            if (progress <= reached) {
                return SpellRarity.values()[spell.getMinRarity().getValue() + i];
            }
        }
        return SpellRarity.LEGENDARY;
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void mobCastAimsAtTargetNotFacing(GameTestHelper helper) {
        Zombie caster = stillZombie(helper);
        Zombie target = stillZombie(helper);
        target.moveTo(helper.absoluteVec(new Vec3(4.5, 2, 1.5)));
        caster.setYRot(90);
        caster.setTarget(target);
        CasterRef ref = CasterRef.entity(caster);
        boolean started = SkillcastingManager.initiateMobCast(caster, fireball(), 1, context -> context.set(SkillcastingComponentTypes.CAST_TIME, 200));
        helper.assertTrue(started, "mob cast should start");
        assertAimsAt(helper, ref.skillcastingData().getActiveCast().context(), target, "cast should aim at the target, not where the mob faces");
        target.moveTo(helper.absoluteVec(new Vec3(1.5, 2, 4.5)));
        helper.runAfterDelay(30, () -> {
            assertAimsAt(helper, ref.skillcastingData().getActiveCast().context(), target, "aim should follow a moving target");
            SkillcastingManager.cancelCast(ref, CastEndReason.INTERRUPTED);
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void castingMobLooksAtItsAim(GameTestHelper helper) {
        Zombie caster = helper.spawn(EntityType.ZOMBIE, 1, 2, 1);
        caster.setInvulnerable(true);
        caster.goalSelector.removeAllGoals(goal -> true);
        caster.targetSelector.removeAllGoals(goal -> true);
        Zombie target = stillZombie(helper);
        target.moveTo(helper.absoluteVec(new Vec3(4.5, 2, 1.5)));
        caster.setYRot(180);
        caster.setYHeadRot(180);
        caster.setYBodyRot(180);
        caster.setTarget(target);
        CasterRef ref = CasterRef.entity(caster);
        helper.assertTrue(SkillcastingManager.initiateMobCast(caster, fireball(), 1, context -> context.set(SkillcastingComponentTypes.CAST_TIME, 200)), "mob cast should start");
        helper.runAfterDelay(10, () -> {
            Vec3 toTarget = target.position().subtract(caster.position());
            float wantedYaw = (float) (Mth.atan2(toTarget.z, toTarget.x) * Mth.RAD_TO_DEG) - 90;
            float headError = Math.abs(Mth.wrapDegrees(caster.getYHeadRot() - wantedYaw));
            helper.assertTrue(headError < 10, "casting mob's head should face its aim, off by " + headError);
            SkillcastingManager.cancelCast(ref, CastEndReason.INTERRUPTED);
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void closeHitsBreakWizardCast(GameTestHelper helper) {
        PyromancerEntity pressured = castingWizard(helper, 1.5);
        PyromancerEntity hitOnce = castingWizard(helper, 5.5);
        helper.runAfterDelay(5, () -> {
            hitForShareOfHealth(pressured, .15f);
            hitForShareOfHealth(hitOnce, .15f);
        });
        helper.runAfterDelay(16, () -> hitForShareOfHealth(pressured, .15f));
        helper.runAfterDelay(20, () -> {
            helper.assertFalse(SkillcastingData.get(pressured).isCasting(), "two close hits should break the cast");
            helper.assertTrue(SkillcastingData.get(hitOnce).isCasting(), "one close hit should not break the cast");
            SkillcastingManager.cancelCast(CasterRef.entity(hitOnce), CastEndReason.INTERRUPTED);
            helper.succeed();
        });
    }

    private static PyromancerEntity castingWizard(GameTestHelper helper, double z) {
        PyromancerEntity wizard = helper.spawn(EntityRegistry.PYROMANCER.get(), new Vec3(1.5, 2, z));
        wizard.getAttribute(Attributes.ARMOR).setBaseValue(0);
        wizard.goalSelector.removeAllGoals(goal -> true);
        wizard.targetSelector.removeAllGoals(goal -> true);
        wizard.goalSelector.addGoal(0, new WizardAttackGoal<>(wizard, 1.25f, 200, 200));
        // an invulnerable target is never an enemy, so the attack goal would not run
        Zombie attacker = helper.spawn(EntityType.ZOMBIE, new Vec3(3.5, 2, z));
        attacker.setNoAi(true);
        wizard.setTarget(attacker);
        SkillcastingManager.initiateMobCast(wizard, fireball(), 1, context -> context.set(SkillcastingComponentTypes.CAST_TIME, 200));
        return wizard;
    }

    private static void hitForShareOfHealth(PyromancerEntity wizard, float share) {
        wizard.hurt(wizard.damageSources().mobAttack(wizard.getTarget()), wizard.getMaxHealth() * share);
    }

    private static void assertAimsAt(GameTestHelper helper, CastContext context, Entity target, String message) {
        Vec3 wanted = target.getBoundingBox().getCenter().subtract(context.position(PositionAnchor.CASTING_POSITION)).normalize();
        double alignment = context.direction().dot(wanted);
        helper.assertTrue(alignment > 0.99, message + ", alignment " + alignment);
    }

    @GameTest(template = "empty")
    public static void cancelledDispenserCastReturnsScroll(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, Blocks.DISPENSER);
        DispenserBlockEntity dispenser = helper.getBlockEntity(pos);
        ItemStack scroll = new ItemStack(ItemRegistry.SCROLL.get());
        ScrollContainer.set(scroll, SpellRegistry.FIREBALL_SPELL.get(), 1);
        dispenser.setItem(0, scroll.copy());
        ServerLevel level = helper.getLevel();
        BlockPos absolute = helper.absolutePos(pos);

        level.getBlockState(absolute).tick(level, absolute, level.random);
        helper.assertTrue(SkillcastingData.get(dispenser).isCasting() && dispenser.isEmpty(), "the first pulse should cast the scroll");
        level.getBlockState(absolute).tick(level, absolute, level.random);
        helper.assertTrue(!SkillcastingData.get(dispenser).isCasting() && ItemStack.matches(dispenser.getItem(0), scroll), "the second pulse should give the scroll back, was " + dispenser.getItem(0));
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void coneHitsWhatItTouches(GameTestHelper helper) {
        Mob edge = helper.spawnWithNoFreeWill(EntityType.COW, 3.85f, 2, 0.5f);
        Mob behind = helper.spawnWithNoFreeWill(EntityType.COW, 2.5f, 2, 3.25f);
        Vec3 origin = helper.absoluteVec(new Vec3(2.5, 2.7, 2.5));
        var hit = SkillcastingUtils.collectConeTargets(helper.getLevel(), null, origin, new Vec3(0, 0, -1), 8, entity -> entity == edge || entity == behind);
        helper.assertTrue(hit.contains(edge), "a target whose side is in the cone should be hit");
        helper.assertTrue(!hit.contains(behind), "a target behind the cone's origin should not be hit");
        helper.succeed();
    }

    // its own batch because the breath reaches past the 5x5 floor
    @GameTest(template = "floor_5x5", batch = "dispenserBreath")
    public static void dispenserBreathHurtsTargets(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 2, 4);
        helper.setBlock(pos, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.NORTH));
        BlockPos.betweenClosed(1, 2, 1, 3, 4, 1).forEach(wall -> helper.setBlock(wall, Blocks.STONE));
        Mob cow = helper.spawnWithNoFreeWill(EntityType.COW, 2, 2, 2);
        ItemStack scroll = new ItemStack(ItemRegistry.SCROLL.get());
        ScrollContainer.set(scroll, SpellRegistry.FIRE_BREATH_SPELL.get(), 5);
        DispenserBlockEntity dispenser = helper.getBlockEntity(pos);
        dispenser.setItem(0, scroll);
        ServerLevel level = helper.getLevel();
        BlockPos absolute = helper.absolutePos(pos);

        level.getBlockState(absolute).tick(level, absolute, level.random);
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(cow.getHealth() < cow.getMaxHealth(), "the breath should hurt what stands in front of the dispenser");
            helper.setBlock(pos, Blocks.AIR);
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void brokenDispenserEndsCast(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, Blocks.DISPENSER);
        BlockEntity dispenser = helper.getBlockEntity(pos);
        CasterRef caster = CasterRef.block(dispenser);
        CastContext context = SkillcastingManager.buildCastContext(caster, SkillRegistry.holder(SpellRegistry.FIREBALL_SPELL.get()), 1, CastSource.of(SpellCastSources.DISPENSER, ""));
        context.set(SkillcastingComponentTypes.IGNORE_COOLDOWN, Unit.INSTANCE);
        context.set(SpellcastingComponentTypes.IGNORE_MANA, Unit.INSTANCE);
        List<CastEndReason> reasons = new ArrayList<>();
        Consumer<SkillCastEvent.Complete> onComplete = event -> {
            if (event.getCastContext().caster() instanceof BlockCasterRef block && block.blockEntity() == dispenser) {
                reasons.add(event.getCastEndReason());
            }
        };
        NeoForge.EVENT_BUS.addListener(SkillCastEvent.Complete.class, onComplete);
        helper.assertTrue(SkillcastingManager.initiateCast(caster, context), "dispenser cast should start");
        helper.setBlock(pos, Blocks.AIR);
        helper.runAfterDelay(2, () -> {
            NeoForge.EVENT_BUS.unregister(onComplete);
            helper.assertTrue(reasons.equals(List.of(CastEndReason.INTERRUPTED)), "broken dispenser cast should end interrupted, got " + reasons);
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void enderChestCastEndsOnce(GameTestHelper helper) {
        ServerPlayer player = MockPlayers.inLevel(helper);
        assertCastEndsOnce(helper, player, SpellRegistry.SUMMON_ENDER_CHEST_SPELL.get(), () -> player.containerMenu instanceof ChestMenu);
    }

    @GameTest(template = "empty")
    public static void recallAcrossDimensionsCastEndsOnce(GameTestHelper helper) {
        ServerPlayer player = MockPlayers.inLevel(helper);
        ServerLevel nether = player.server.getLevel(Level.NETHER);
        player.changeDimension(new DimensionTransition(nether, player.position(), Vec3.ZERO, 0, 0, DimensionTransition.DO_NOTHING));
        assertCastEndsOnce(helper, player, SpellRegistry.RECALL_SPELL.get(), () -> player.level().dimension() == Level.OVERWORLD);
    }

    @GameTest(template = "empty")
    public static void castWhileFiringIsRefused(GameTestHelper helper) {
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 1, 2, 1);
        CasterRef caster = CasterRef.entity(zombie);
        List<Boolean> started = new ArrayList<>();
        Consumer<SkillCastEvent.PostCast> castFireball = event -> {
            if (event.getCastContext().entityOwner() == zombie) {
                started.add(SkillcastingManager.initiateCast(caster, SkillcastingManager.buildCastContext(caster, fireball(), 1, CastSource.EMPTY)));
            }
        };
        NeoForge.EVENT_BUS.addListener(SkillCastEvent.PostCast.class, castFireball);
        SkillcastingManager.initiateCast(caster, fireboltContext(caster, SkillRegistry.holder(SpellRegistry.FIREBOLT_SPELL.get())));
        helper.runAfterDelay(3, () -> {
            NeoForge.EVENT_BUS.unregister(castFireball);
            zombie.discard();
            helper.assertTrue(started.equals(List.of(false)), "a cast should not start while another fires, got " + started);
            helper.succeed();
        });
    }

    // opening a menu and leaving the level both cancel casts
    private static void assertCastEndsOnce(GameTestHelper helper, ServerPlayer player, AbstractSpell spell, BooleanSupplier hasWorked) {
        CasterRef caster = CasterRef.entity(player);
        CastContext context = SkillcastingManager.buildCastContext(caster, SkillRegistry.holder(spell), 1, CastSource.of("test", ""));
        context.set(SkillcastingComponentTypes.CAST_TIME, 1);
        List<CastEndReason> reasons = new ArrayList<>();
        Consumer<SkillCastEvent.Complete> onComplete = event -> {
            if (event.getCastContext().entityOwner() == player) {
                reasons.add(event.getCastEndReason());
            }
        };
        NeoForge.EVENT_BUS.addListener(SkillCastEvent.Complete.class, onComplete);
        SkillcastingManager.initiateCast(caster, context);
        helper.runAfterDelay(4, () -> {
            NeoForge.EVENT_BUS.unregister(onComplete);
            boolean worked = hasWorked.getAsBoolean();
            player.discard();
            helper.assertTrue(worked, "the spell should take effect");
            helper.assertTrue(reasons.equals(List.of(CastEndReason.COMPLETED)), "the cast should end once, completed, got " + reasons);
            helper.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void castAtFireballOwnedByOwner(GameTestHelper helper) {
        Zombie owner = stillZombie(helper);
        Vec3 point = helper.absoluteVec(new Vec3(4, 5, 4));
        VirtualCasterRef ref = SkillcastingManager.castAt(helper.getLevel(), point, DOWN, fireball(), 1, CastSource.of("test", ""), owner, null).orElseThrow();
        helper.succeedWhen(() -> {
            helper.assertFalse(fireballsNear(helper, point, owner).isEmpty(), "no owned fireball yet");
            helper.assertTrue(VirtualCasterManager.get(helper.getLevel(), ref.caster().id()) == null, "virtual caster should be discarded after its cast");
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void castAtSameTickBothRun(GameTestHelper helper) {
        Zombie owner = stillZombie(helper);
        Vec3 point = helper.absoluteVec(new Vec3(4, 5, 4));
        List<MagicFireball> spawned = new ArrayList<>();
        Consumer<EntityJoinLevelEvent> onJoin = event -> {
            if (event.getEntity() instanceof MagicFireball fireball && fireball.getOwner() == owner) {
                spawned.add(fireball);
            }
        };
        NeoForge.EVENT_BUS.addListener(EntityJoinLevelEvent.class, onJoin);
        SkillcastingManager.castAt(helper.getLevel(), point, DOWN, fireball(), 1, CastSource.of("test", ""), owner, null);
        SkillcastingManager.castAt(helper.getLevel(), point.add(0, 0, 2), DOWN, fireball(), 1, CastSource.of("test", ""), owner, null);
        helper.succeedWhen(() -> {
            helper.assertTrue(spawned.size() == 2, "expected two owned fireballs, got " + spawned.size());
            NeoForge.EVENT_BUS.unregister(onJoin);
        });
    }

    @GameTest(template = "empty")
    public static void castAtKeepsOwnerCast(GameTestHelper helper) {
        Zombie owner = stillZombie(helper);
        CasterRef ownerCaster = CasterRef.entity(owner);
        CastContext ownCast = SkillcastingManager.buildCastContext(ownerCaster, fireball(), 1, CastSource.of("test", ""));
        ownCast.set(SpellcastingComponentTypes.IGNORE_MANA, Unit.INSTANCE);
        helper.assertTrue(SkillcastingManager.initiateCast(ownerCaster, ownCast), "owner cast should start");
        SkillcastingManager.castAt(helper.getLevel(), helper.absoluteVec(new Vec3(4, 5, 4)), DOWN, fireball(), 1, CastSource.of("test", ""), owner, null);
        helper.runAfterDelay(1, () -> {
            helper.assertTrue(ownerCaster.skillcastingData().getActiveCast() != null, "virtual cast should not interrupt the owner's cast");
            owner.discard();
            helper.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void castAtHasteBuffsOwner(GameTestHelper helper) {
        Zombie owner = stillZombie(helper);
        SkillcastingManager.castAt(helper.getLevel(), helper.absoluteVec(new Vec3(4, 5, 4)), new Vec3(1, 0, 0),
                SkillRegistry.holder(SpellRegistry.HASTE_SPELL.get()), 1, CastSource.of("test", ""), owner, null);
        helper.succeedWhen(() -> helper.assertTrue(owner.hasEffect(MobEffectRegistry.HASTENED), "owner should be hastened"));
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void castAtWithoutOwner(GameTestHelper helper) {
        Vec3 point = helper.absoluteVec(new Vec3(4, 5, 4));
        helper.assertTrue(SkillcastingManager.castAt(helper.getLevel(), point, DOWN, fireball(), 1, CastSource.of("test", ""), null, null).isPresent(), "ownerless cast should start");
        helper.succeedWhen(() -> helper.assertFalse(fireballsNear(helper, point, null).isEmpty(), "no ownerless fireball yet"));
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void castAtOwnerRemovedMidCast(GameTestHelper helper) {
        Zombie owner = stillZombie(helper);
        Vec3 point = helper.absoluteVec(new Vec3(4, 5, 4));
        SkillcastingManager.castAt(helper.getLevel(), point, DOWN, fireball(), 1, CastSource.of("test", ""), owner, null);
        owner.discard();
        helper.succeedWhen(() -> helper.assertFalse(fireballsNear(helper, point, null).isEmpty(), "cast should finish without its owner"));
    }

    @GameTest(template = "empty")
    public static void castAtPreCastCancelled(GameTestHelper helper) {
        List<UUID> seen = new ArrayList<>();
        Consumer<SkillCastEvent.PreCast> cancel = event -> {
            if (event.getCastContext().caster() instanceof VirtualCasterRef ref && ref.level() == helper.getLevel()) {
                seen.add(ref.caster().id());
                event.setCanceled(true);
            }
        };
        NeoForge.EVENT_BUS.addListener(SkillCastEvent.PreCast.class, cancel);
        try {
            var result = SkillcastingManager.castAt(helper.getLevel(), helper.absoluteVec(new Vec3(4, 5, 4)), DOWN, fireball(), 1, CastSource.of("test", ""), null, null);
            helper.assertTrue(result.isEmpty(), "cancelled cast should return empty");
        } finally {
            NeoForge.EVENT_BUS.unregister(cancel);
        }
        helper.assertTrue(seen.size() == 1, "PreCast should have seen the virtual cast");
        helper.assertTrue(VirtualCasterManager.get(helper.getLevel(), seen.get(0)) == null, "cancelled virtual caster should be discarded");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void failedAttemptKeepsRunningCast(GameTestHelper helper) {
        Zombie zombie = stillZombie(helper);
        CasterRef caster = CasterRef.entity(zombie);
        Holder<AbstractSkill> running = SkillRegistry.holder(SpellRegistry.CLOUD_OF_REGENERATION_SPELL.get());
        CastContext context = SkillcastingManager.buildCastContext(caster, running, 1, CastSource.of("test", ""));
        context.set(SkillcastingComponentTypes.CAST_TIME, 100);
        helper.assertTrue(SkillcastingManager.initiateCast(caster, context), "continuous cast should start");

        Consumer<SkillCastEvent.Check> failCheck = event -> {
            if (event.getCastContext().caster().equals(caster)) {
                event.setResult(CastResult.failure(Component.literal("test")));
            }
        };
        NeoForge.EVENT_BUS.addListener(SkillCastEvent.Check.class, failCheck);
        try {
            helper.assertFalse(SkillcastingManager.attemptInitiateCast(caster, fireball(), 1, CastSource.of("test", "")), "failed check should not start a cast");
        } finally {
            NeoForge.EVENT_BUS.unregister(failCheck);
        }
        helper.assertTrue(caster.skillcastingData().getActiveCast() != null, "failed check should keep the running cast");

        Consumer<SkillCastEvent.PreCast> cancel = event -> {
            if (event.getCastContext().caster().equals(caster)) {
                event.setCanceled(true);
            }
        };
        NeoForge.EVENT_BUS.addListener(SkillCastEvent.PreCast.class, cancel);
        try {
            helper.assertFalse(SkillcastingManager.initiateCast(caster, SkillcastingManager.buildCastContext(caster, fireball(), 1, CastSource.of("test", ""))), "cancelled cast should not start");
        } finally {
            NeoForge.EVENT_BUS.unregister(cancel);
        }
        helper.assertTrue(caster.skillcastingData().getActiveCast() != null, "cancelled cast should keep the running cast");

        helper.assertFalse(SkillcastingManager.attemptInitiateCast(caster, running, 1, CastSource.of("test", "")), "pressing the running skill should not start a cast");
        helper.assertTrue(caster.skillcastingData().getActiveCast() == null, "pressing the running skill should stop it");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void castSpendPostsChangeManaEvent(GameTestHelper helper) {
        ServerPlayer player = MockPlayers.inLevel(helper);
        MagicData magicData = MagicData.get(player);
        magicData.setMana(100);
        addModifier(helper, player, AttributeRegistry.MANA_REGEN, modifier("no_regen", -1, AttributeModifier.Operation.ADD_VALUE));
        player.moveTo(helper.absoluteVec(new Vec3(1.5, 2, 1.5)), 0, 90);
        Holder<AbstractSkill> firebolt = SkillRegistry.holder(SpellRegistry.FIREBOLT_SPELL.get());
        CasterRef caster = CasterRef.entity(player);
        CastContext context = SkillcastingManager.buildCastContext(caster, firebolt, 1, CastSource.of("test", EquipmentSlot.MAINHAND));
        int manaCost = context.getOrDefault(SpellcastingComponentTypes.MANA_COST, 0);
        Consumer<ChangeManaEvent> halveCastSpend = event -> {
            if (event.getSource() == ManaChangeSource.SPELL_CAST) {
                event.setAmount(event.getAmount() / 2);
            }
        };
        NeoForge.EVENT_BUS.addListener(ChangeManaEvent.class, halveCastSpend);
        helper.assertTrue(SkillcastingManager.initiateCast(caster, context), "firebolt cast should start");
        helper.runAfterDelay(2, () -> {
            try {
                helper.assertTrue(Math.abs(magicData.getMana() - (100 - manaCost / 2f)) < 1e-5,
                        "halved cast should leave " + (100 - manaCost / 2f) + " mana, left " + magicData.getMana());
            } finally {
                NeoForge.EVENT_BUS.unregister(halveCastSpend);
                player.discard();
            }
            helper.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void spinAttackTypeFollowsDashAndTrident(GameTestHelper helper) {
        ServerPlayer player = MockPlayers.inLevel(helper);
        MagicData.get(player).setMana(100);
        CasterRef caster = CasterRef.entity(player);
        Holder<AbstractSkill> burningDash = SkillRegistry.holder(SpellRegistry.BURNING_DASH_SPELL.get());
        helper.assertTrue(SkillcastingManager.initiateCast(caster, SkillcastingManager.buildCastContext(caster, burningDash, 1, CastSource.of("test", EquipmentSlot.MAINHAND))), "burning dash cast should start");
        helper.runAfterDelay(2, () -> {
            assertSyncsSpinAttackType(helper, player, SpinAttackType.FIRE);
            ItemStack trident = new ItemStack(Items.TRIDENT);
            trident.releaseUsing(player.level(), player, trident.getUseDuration(player));
            assertSyncsSpinAttackType(helper, player, SpinAttackType.RIPTIDE);
            player.discard();
            helper.succeed();
        });
    }

    private static void assertSyncsSpinAttackType(GameTestHelper helper, ServerPlayer player, SpinAttackType expected) {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), player.registryAccess(), ConnectionType.NEOFORGE);
        MagicData.STREAM_CODEC.encode(buffer, MagicData.get(player));
        SpinAttackType synced = MagicData.STREAM_CODEC.decode(buffer).getSpinAttackType();
        helper.assertTrue(synced.equals(expected), "synced spin attack type should be " + expected + ", was " + synced);
    }

    @GameTest(template = "empty")
    public static void dropInChunkForgetsVirtualCasters(GameTestHelper helper) {
        // far from the other tests: dropping a shared chunk would discard their casters too
        Vec3 point = helper.absoluteVec(new Vec3(4, 5, 4)).add(4096, 0, 4096);
        VirtualCasterRef ref = VirtualCasterManager.create(helper.getLevel(), point, new Vec3(1, 0, 0), null);
        VirtualCasterManager.dropInChunk(helper.getLevel(), new ChunkPos(BlockPos.containing(point)));
        helper.assertTrue(VirtualCasterManager.get(helper.getLevel(), ref.caster().id()) == null, "casters in a dropped chunk should be forgotten");
        helper.assertFalse(ref.isValid(), "a dropped caster should be invalid");
        helper.succeed();
    }

    private static Zombie stillZombie(GameTestHelper helper) {
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 1, 2, 1);
        zombie.setNoAi(true);
        // stray explosions from neighbouring tests must not kill an owner mid-cast
        zombie.setInvulnerable(true);
        return zombie;
    }

    // fired straight down, test fireballs explode in their own test area
    private static final Vec3 DOWN = new Vec3(0, -1, 0);

    private static Holder<AbstractSkill> fireball() {
        return SkillRegistry.holder(SpellRegistry.FIREBALL_SPELL.get());
    }

    private static List<MagicFireball> fireballsNear(GameTestHelper helper, Vec3 point, @Nullable Entity owner) {
        return helper.getLevel().getEntitiesOfClass(MagicFireball.class, new AABB(point, point).inflate(24), fireball -> fireball.getOwner() == owner);
    }

    private static CastContext fireboltContext(CasterRef caster, Holder<AbstractSkill> firebolt) {
        return SkillcastingManager.buildCastContext(caster, firebolt, 1, CastSource.of("test", EquipmentSlot.MAINHAND));
    }

    private static AttributeModifier modifier(String name, double amount, AttributeModifier.Operation operation) {
        return new AttributeModifier(IronsSpellbooks.id("test_" + name), amount, operation);
    }

    private static void addModifier(GameTestHelper helper, LivingEntity entity, DeferredHolder<Attribute, Attribute> attribute, AttributeModifier modifier) {
        attribute(helper, entity, attribute).addTransientModifier(modifier);
    }

    private static AttributeInstance attribute(GameTestHelper helper, LivingEntity entity, DeferredHolder<Attribute, Attribute> attribute) {
        Holder<Attribute> holder = helper.getLevel().registryAccess().registryOrThrow(Registries.ATTRIBUTE).getHolderOrThrow(attribute.getKey());
        return entity.getAttribute(holder);
    }

    private static void assertRecastFinishCooldownOnce(GameTestHelper helper, BiConsumer<CasterRef, Holder<AbstractSkill>> finishRecast) {
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 1, 1, 1);
        try {
            assertRecastFinishCooldownOnce(helper, finishRecast, zombie);
        } finally {
            zombie.discard();
        }
    }

    private static void assertRecastFinishCooldownOnce(GameTestHelper helper, BiConsumer<CasterRef, Holder<AbstractSkill>> finishRecast, Zombie zombie) {
        CasterRef caster = CasterRef.entity(zombie);
        Holder<AbstractSkill> skill = SkillRegistry.holder(SpellRegistry.SUMMON_VEX_SPELL.get());
        RecastManager recasts = caster.skillcastingData().recasts();

        AtomicInteger cooldowns = new AtomicInteger();
        List<Boolean> recastPresentOnPost = new ArrayList<>();
        Consumer<BuildCooldownEvent> onCooldown = event -> {
            if (event.context().entityOwner() == zombie) {
                cooldowns.incrementAndGet();
            }
        };
        Consumer<SkillRecastEvent.Finish> onRecastPost = event -> {
            if (event.getCastContext().entityOwner() == zombie) {
                recastPresentOnPost.add(recasts.hasRecast(skill));
            }
        };
        NeoForge.EVENT_BUS.addListener(BuildCooldownEvent.class, onCooldown);
        NeoForge.EVENT_BUS.addListener(SkillRecastEvent.Finish.class, onRecastPost);
        try {
            finishRecast.accept(caster, skill);
        } finally {
            NeoForge.EVENT_BUS.unregister(onCooldown);
            NeoForge.EVENT_BUS.unregister(onRecastPost);
        }

        helper.assertFalse(recasts.hasRecast(skill), "recast still active");
        helper.assertTrue(cooldowns.get() == 1, "expected one cooldown, got " + cooldowns.get());
        helper.assertTrue(recastPresentOnPost.equals(List.of(false)), "Recast.Post saw hasRecast " + recastPresentOnPost);
        helper.succeed();
    }

    private static void startRecast(CasterRef caster, Holder<AbstractSkill> skill) {
        CastContext context = recastableContext(caster, skill);
        caster.skillcastingData().recasts().addRecast(new RecastInstance(context.getOrNull(SkillcastingComponentTypes.RECAST_CONFIG), context));
    }

    private static CastContext recastableContext(CasterRef caster, Holder<AbstractSkill> skill) {
        CastContext context = SkillcastingManager.buildCastContext(caster, skill, 1, CastSource.of("test", EquipmentSlot.MAINHAND));
        if (context.has(SkillcastingComponentTypes.IGNORE_COOLDOWN) || context.getOrDefault(SkillcastingComponentTypes.COOLDOWN_TICKS, 0) <= 0
                || !context.has(SkillcastingComponentTypes.RECAST_CONFIG)) {
            throw new IllegalStateException("test spell must be recastable with a cooldown");
        }
        return context;
    }
}
