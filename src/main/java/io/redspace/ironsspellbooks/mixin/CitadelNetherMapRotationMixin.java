package io.redspace.ironsspellbooks.mixin;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

/**
 * Vanilla deliberately randomizes player-marker rotation on Nether maps.
 * The Citadel map is explicitly intended for the Nether, so only its player
 * marker uses the player's real facing direction.
 */
@Mixin(MapItemSavedData.class)
public abstract class CitadelNetherMapRotationMixin {
    private static final String CITADEL_TARGET_MARKER = "irons_spellbooks_citadel_target";

    @Shadow
    @Final
    public ResourceKey<Level> dimension;

    @Shadow
    @Final
    private Map<String, MapDecoration> decorations;

    @Shadow
    private static boolean isInsideMap(float xDelta, float zDelta) {
        throw new AssertionError();
    }

    @Shadow
    private Holder<MapDecorationType> decorationTypeForPlayerOutsideMap(float xDelta, float zDelta) {
        throw new AssertionError();
    }

    @Inject(method = "playerDecorationTypeAndRotation", at = @At("HEAD"), cancellable = true)
    private void irons_spellbooks$useRealPlayerRotationForCitadelMap(
            Holder<MapDecorationType> type,
            @Nullable LevelAccessor level,
            double yRot,
            float xDeltaFromCenter,
            float yDeltaFromCenter,
            CallbackInfoReturnable<Pair<Holder<MapDecorationType>, Byte>> cir
    ) {
        if (this.dimension != Level.NETHER
                || (!this.decorations.containsKey(CITADEL_TARGET_MARKER) && !this.decorations.containsKey("red_x"))) {
            return;
        }

        Holder<MapDecorationType> markerType = isInsideMap(xDeltaFromCenter, yDeltaFromCenter)
                ? type : this.decorationTypeForPlayerOutsideMap(xDeltaFromCenter, yDeltaFromCenter);
        if (markerType == null) {
            cir.setReturnValue(null);
            return;
        }

        double adjustedYRot = yRot < 0.0 ? yRot - 8.0 : yRot + 8.0;
        byte rotation = (byte) (adjustedYRot * 16.0 / 360.0);
        cir.setReturnValue(Pair.of(markerType, rotation));
    }
}
