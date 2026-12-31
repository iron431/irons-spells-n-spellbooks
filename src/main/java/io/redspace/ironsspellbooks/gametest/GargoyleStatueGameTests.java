package io.redspace.ironsspellbooks.gametest;

import io.redspace.ironslib.statue.block.statue_block.decorative.DecorativeStatueBlockEntity;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.block.statue.gargoyle_statue.GargoyleStatueBlock;
import io.redspace.ironsspellbooks.registries.BlockRegistry;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.skillcasting.cast.CastContext;
import io.redspace.skillcasting.cast.CastEndReason;
import io.redspace.skillcasting.cast.CasterRef;
import io.redspace.skillcasting.cast.SkillcastingData;
import io.redspace.skillcasting.cast.SkillcastingManager;
import io.redspace.skillcasting.cooldown.CooldownInstance;
import io.redspace.skillcasting.registry.SkillRegistry;
import io.redspace.skillcasting.skill.AbstractSkill;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Map;

// each test has its own batch because the breath reaches past the 5x5 floor
@GameTestHolder(IronsSpellbooks.MODID)
@PrefixGameTestTemplate(false)
public class GargoyleStatueGameTests {
    private static final BlockPos LOWER = new BlockPos(2, 2, 4);
    private static final BlockPos UPPER = LOWER.above();
    private static final BlockPos BESIDE_LOWER = LOWER.west();
    private static final BlockPos BESIDE_UPPER = UPPER.west();

    @GameTest(template = "floor_5x5", batch = "gargoylePulse")
    public static void gargoyleCastsOnPulse(GameTestHelper helper) {
        DecorativeStatueBlockEntity statue = placeStatue(helper, 0);
        BlockPos.betweenClosed(1, 2, 1, 3, 4, 1).forEach(pos -> helper.setBlock(pos, Blocks.STONE));
        Mob cow = helper.spawnWithNoFreeWill(EntityType.COW, 2, 2, 2);
        SkillcastingData data = SkillcastingData.get(statue);
        Holder<AbstractSkill> fireBreath = SkillRegistry.holder(SpellRegistry.FIRE_BREATH_SPELL.get());

        pulse(helper);
        helper.assertTrue(data.isCasting(), "a pulse to the upper half starts the breath");
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(cow.getHealth() <= cow.getMaxHealth() - 4, "the breath hits what stands in front, health was " + cow.getHealth());

            SkillcastingManager.cancelCast(CasterRef.block(statue), CastEndReason.INTERRUPTED);
            data.cooldowns().removeCooldown(fireBreath);
            helper.setBlock(LOWER.east(), Blocks.STONE);
            helper.assertTrue(!data.isCasting(), "a signal that stays on does not start a second breath");

            pulse(helper);
            helper.assertTrue(data.isCasting(), "the next pulse starts a breath");
            pulse(helper);
            helper.assertTrue(!data.isCasting() && data.cooldowns().isOnCooldown(fireBreath), "a pulse during the breath stops it and starts the cooldown");
            pulse(helper);
            helper.assertTrue(!data.isCasting(), "a pulse during the cooldown does not cast");

            data.cooldowns().addCooldown(fireBreath, CooldownInstance.of(5));
        });
        helper.runAfterDelay(12, () -> {
            pulse(helper);
            helper.assertTrue(data.isCasting(), "the cooldown runs out and a pulse casts again");
            helper.setBlock(LOWER, Blocks.AIR);
        });
        helper.runAfterDelay(14, () -> {
            helper.assertTrue(!data.isCasting(), "breaking the statue ends the breath");
            helper.succeed();
        });
    }

    @GameTest(template = "floor_5x5", batch = "gargoyleFacing")
    public static void gargoyleBreathesWhereItFaces(GameTestHelper helper) {
        helper.setBlock(BESIDE_LOWER, Blocks.REDSTONE_BLOCK);
        Map<Integer, Direction> facings = Map.of(0, Direction.NORTH, 4, Direction.EAST, 8, Direction.SOUTH, 12, Direction.WEST);
        facings.forEach((rotation, facing) -> {
            SkillcastingData data = SkillcastingData.get(placeStatue(helper, rotation));
            helper.assertTrue(data.isCasting(), "a statue built beside power breathes at once");

            CastContext context = data.getActiveCast().context();
            Vec3 forward = Vec3.atLowerCornerOf(facing.getNormal());
            Vec3 mouth = Vec3.atBottomCenterOf(helper.absolutePos(LOWER)).add(0, 27 / 16d, 0).add(forward.scale(9.5 / 16));
            helper.assertTrue(context.direction().closerThan(forward, 0.01), "rotation " + rotation + " should breathe " + facing + ", was " + context.direction());
            helper.assertTrue(context.position().closerThan(mouth, 0.01), "rotation " + rotation + " should breathe from " + mouth + ", was " + context.position());

            helper.setBlock(UPPER, Blocks.AIR);
            helper.setBlock(LOWER, Blocks.AIR);
        });
        helper.succeed();
    }

    private static DecorativeStatueBlockEntity placeStatue(GameTestHelper helper, int rotation) {
        BlockState lower = BlockRegistry.GARGOYLE_STATUE_BLOCK.get().defaultBlockState().setValue(GargoyleStatueBlock.ROTATION, rotation);
        helper.setBlock(LOWER, lower);
        helper.setBlock(UPPER, lower.setValue(GargoyleStatueBlock.Y_POS, 1));
        return helper.getBlockEntity(LOWER);
    }

    private static void pulse(GameTestHelper helper) {
        helper.setBlock(BESIDE_UPPER, Blocks.AIR);
        helper.setBlock(BESIDE_UPPER, Blocks.REDSTONE_BLOCK);
    }
}
