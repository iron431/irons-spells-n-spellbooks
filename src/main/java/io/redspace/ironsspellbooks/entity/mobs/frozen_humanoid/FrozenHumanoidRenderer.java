package io.redspace.ironsspellbooks.entity.mobs.frozen_humanoid;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.render.IExtendedSimpleTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

public class FrozenHumanoidRenderer extends LivingEntityRenderer<LivingEntity, FrozenHumanoidRenderer.State, HumanoidModel<FrozenHumanoidRenderer.State>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "textures/entity/frozen_humanoid.png");
    private static final Identifier TEXTURE_ALT = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "textures/entity/frozen_humanoid_alt.png");

    public static class State extends HumanoidRenderState {
        public boolean rectangular;
        public @Nullable Identifier copiedTexture;
    }

    public FrozenHumanoidRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.36f);
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(LivingEntity entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.rectangular = false;
        state.copiedTexture = null;
        if (entity instanceof FrozenHumanoid frozen && frozen.entityToCopy != null) {
            EntityRenderer<?, ?> renderer = Minecraft.getInstance().getEntityRenderDispatcher().renderers.get(frozen.entityToCopy);
            Entity fakeEntity = frozen.entityToCopy.create(Minecraft.getInstance().level, EntitySpawnReason.COMMAND);
            if (renderer instanceof LivingEntityRenderer<?, ?, ?> livingRenderer && fakeEntity instanceof LivingEntity fakeLiving) {
                try {
                    EntityRenderState copiedState = renderer.createRenderState();
                    ((EntityRenderer) renderer).extractRenderState(fakeLiving, copiedState, partialTicks);
                    Identifier texture = ((LivingEntityRenderer) livingRenderer).getTextureLocation((net.minecraft.client.renderer.entity.state.LivingEntityRenderState) copiedState);
                    state.copiedTexture = texture;
                    var loadedTexture = Minecraft.getInstance().getTextureManager().getTexture(texture);
                    if (loadedTexture instanceof SimpleTexture simpleTexture) {
                        state.rectangular = ((IExtendedSimpleTexture) simpleTexture).irons_spellbooks$isRectangular();
                    }
                } catch (Exception exception) {
                    IronsSpellbooks.LOGGER.warn("Could not extract copied frozen entity appearance: {}", exception.getMessage());
                }
            }
        }
    }

    @Override
    public Identifier getTextureLocation(State state) {
        if (state.copiedTexture != null) return state.rectangular ? TEXTURE_ALT : state.copiedTexture;
        return state.rectangular ? TEXTURE_ALT : TEXTURE;
    }

    @Override
    protected boolean shouldShowName(LivingEntity entity, double distanceToCameraSq) {
        double maxDistance = entity.isCrouching() ? 32.0 : 64.0;
        return distanceToCameraSq < maxDistance * maxDistance && entity.isCustomNameVisible();
    }
}
