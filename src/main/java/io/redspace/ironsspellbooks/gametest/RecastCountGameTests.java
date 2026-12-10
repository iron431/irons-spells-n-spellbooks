package io.redspace.ironsspellbooks.gametest;

import com.mojang.authlib.GameProfile;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.spells.fire.RaiseHellSpell;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@GameTestHolder(IronsSpellbooks.MODID)
@PrefixGameTestTemplate(false)
public class RecastCountGameTests {
    @GameTest(template = "floor_5x5")
    public static void recastCountDuringAndAfterCast(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "RecastTest"));
        var position = helper.absolutePos(new BlockPos(2, 1, 2));
        player.setPos(position.getX() + 0.5, position.getY(), position.getZ() + 0.5);

        var duringCast = new ArrayList<Integer>();
        var instanceDuringCast = new ArrayList<Integer>();
        var activeDuringCast = new ArrayList<Boolean>();
        var afterCast = new ArrayList<Integer>();
        var spell = new RaiseHellSpell() {
            @Override
            public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource source, MagicData magicData) {
                super.onCast(level, spellLevel, entity, source, magicData);
                duringCast.add(magicData.getPlayerRecasts().getRemainingRecastsForSpell(this));
                instanceDuringCast.add(magicData.getPlayerRecasts().getRecastInstance(getSpellId()).getRemainingRecasts());
                activeDuringCast.add(magicData.getPlayerRecasts().hasRecastForSpell(this));
            }
        };

        var recasts = MagicData.getPlayerMagicData(player).getPlayerRecasts();
        for (int cast = 0; cast < 3; cast++) {
            spell.castSpell(level, 3, player, CastSource.COMMAND, true);
            afterCast.add(recasts.getRemainingRecastsForSpell(spell));
        }

        helper.assertTrue(duringCast.equals(List.of(2, 1, 0)), "unexpected onCast counts: " + duringCast);
        helper.assertTrue(instanceDuringCast.equals(duringCast), "recast instance disagrees with getter: " + instanceDuringCast);
        helper.assertTrue(activeDuringCast.equals(List.of(true, true, true)), "recast must stay active during onCast: " + activeDuringCast);
        helper.assertTrue(afterCast.equals(List.of(2, 1, 0)), "unexpected post-cast counts: " + afterCast);
        helper.succeed();
    }
}
