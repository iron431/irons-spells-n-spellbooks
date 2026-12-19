package io.redspace.ironsspellbooks.entity.mobs;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationProcessor;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.builtin.BlockAndItemGeoLayer;
import com.geckolib.renderer.layer.builtin.ItemArmorGeoLayer;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobRenderer;
import io.redspace.ironsspellbooks.util.DefaultBipedBoneIdents;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HumanoidRenderer<T extends Mob & GeoAnimatable> extends GeoEntityRenderer<T, HumanoidGeoRenderState> {
    private static final String LEFT_HAND = DefaultBipedBoneIdents.LEFT_HAND_BONE_IDENT;
    private static final String RIGHT_HAND = DefaultBipedBoneIdents.RIGHT_HAND_BONE_IDENT;
    private static final String LEFT_BOOT = DefaultBipedBoneIdents.LEFT_FOOT_ARMOR_BONE_IDENT;
    private static final String RIGHT_BOOT = DefaultBipedBoneIdents.RIGHT_FOOT_ARMOR_BONE_IDENT;
    private static final String LEFT_BOOT_2 = DefaultBipedBoneIdents.LEFT_FOOT_ARMOR_BONE_2_IDENT;
    private static final String RIGHT_BOOT_2 = DefaultBipedBoneIdents.RIGHT_FOOT_ARMOR_BONE_2_IDENT;
    private static final String LEFT_ARMOR_LEG = DefaultBipedBoneIdents.LEFT_LEG_ARMOR_BONE_IDENT;
    private static final String RIGHT_ARMOR_LEG = DefaultBipedBoneIdents.RIGHT_LEG_ARMOR_BONE_IDENT;
    private static final String LEFT_ARMOR_LEG_2 = DefaultBipedBoneIdents.LEFT_LEG_ARMOR_BONE_2_IDENT;
    private static final String RIGHT_ARMOR_LEG_2 = DefaultBipedBoneIdents.RIGHT_LEG_ARMOR_BONE_2_IDENT;
    private static final String CHESTPLATE = DefaultBipedBoneIdents.BODY_ARMOR_BONE_IDENT;
    private static final String RIGHT_SLEEVE = DefaultBipedBoneIdents.RIGHT_ARM_ARMOR_BONE_IDENT;
    private static final String LEFT_SLEEVE = DefaultBipedBoneIdents.LEFT_ARM_ARMOR_BONE_IDENT;
    private static final String HELMET = DefaultBipedBoneIdents.HEAD_ARMOR_BONE_IDENT;

    private record HeldItemData(ItemStack stack, boolean offhand) {}
    private static final DataTicket<Map> HELD_ITEMS = DataTicket.create("irons_spellbooks:held_items", Map.class);
    private static final DataTicket<Mob> ANIMATABLE = DataTicket.create("irons_spellbooks:humanoid_entity", Mob.class);
    private static final DataTicket<Float> PARTIAL_TICK = DataTicket.create("irons_spellbooks:partial_tick", Float.class);

    @Override
    public HumanoidGeoRenderState createRenderState(T animatable, Void instance) { return new HumanoidGeoRenderState(); }

    // GeckoLib's generic default uses hashCode(), but entity caches use Entity#getId().
    @Override
    public long getInstanceId(T animatable, Void instance) {
        return animatable.getId();
    }

    public HumanoidRenderer(EntityRendererProvider.Context context, GeoModel<T> model) {
        this(context, model, true);
    }

    protected HumanoidRenderer(EntityRendererProvider.Context context, GeoModel<T> model, boolean renderArmorLayer) {
        super(context, model);

        if (renderArmorLayer) {
            getRenderLayers().add(new ItemArmorGeoLayer<T, Void, HumanoidGeoRenderState>(this, context) {
            @Override
            protected List<RenderData> getRelevantBones(RenderPassInfo<HumanoidGeoRenderState> info) {
                return List.of(
                        RenderData.head(HELMET),
                        RenderData.body(CHESTPLATE),
                        RenderData.leftArm(LEFT_SLEEVE),
                        RenderData.rightArm(RIGHT_SLEEVE),
                        RenderData.leftLeg(LEFT_ARMOR_LEG),
                        RenderData.rightLeg(RIGHT_ARMOR_LEG),
                        RenderData.leftFoot(LEFT_BOOT),
                        RenderData.rightFoot(RIGHT_BOOT),
                        RenderData.leftFoot(LEFT_BOOT_2),
                        RenderData.rightFoot(RIGHT_BOOT_2),
                        RenderData.leftLeg(LEFT_ARMOR_LEG_2),
                        RenderData.rightLeg(RIGHT_ARMOR_LEG_2)
                );
            }
            });
        }

        getRenderLayers().add(new BlockAndItemGeoLayer<T, Void, HumanoidGeoRenderState>(context, this) {
            @Override
            protected List<RenderData> getRelevantBones(T animatable, Void instance, HumanoidGeoRenderState state, float partialTick) {
                List<RenderData> result = new ArrayList<>();
                Map<String, HeldItemData> heldItems = new HashMap<>();
                addHeldItem(animatable, state, result, heldItems, LEFT_HAND, animatable.isLeftHanded() ? animatable.getMainHandItem() : animatable.getOffhandItem(), ItemDisplayContext.THIRD_PERSON_LEFT_HAND, !animatable.isLeftHanded());
                addHeldItem(animatable, state, result, heldItems, RIGHT_HAND, animatable.isLeftHanded() ? animatable.getOffhandItem() : animatable.getMainHandItem(), ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, animatable.isLeftHanded());

                if (animatable instanceof AbstractSpellCastingMob castingMob && shouldWeaponBeSheathed(castingMob)
                        && animatable.getMainHandItem().has(DataComponents.WEAPON)) {
                    addHeldItem(animatable, state, result, heldItems, "torso", animatable.getMainHandItem(),
                            ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, false);
                }
                state.addGeckolibData(HELD_ITEMS, heldItems);
                state.addGeckolibData(ANIMATABLE, animatable);
                state.addGeckolibData(PARTIAL_TICK, partialTick);
                return result;
            }

            private void addHeldItem(T animatable, HumanoidGeoRenderState state, List<RenderData> result,
                                     Map<String, HeldItemData> heldItems, String boneName, ItemStack original,
                                     ItemDisplayContext context, boolean offhand) {
                ItemStack stack = original;
                if (animatable instanceof AbstractSpellCastingMob castingMob && isBoneMainHand(castingMob, boneName)) {
                    if (castingMob.isDrinkingPotion()) {
                        stack = AbstractSpellCastingMobRenderer.makePotion(castingMob);
                    } else if (shouldWeaponBeSheathed(castingMob) && castingMob.getMainHandItem().has(DataComponents.WEAPON)) {
                        stack = ItemStack.EMPTY;
                    }
                }
                if (stack.isEmpty()) return;
                ItemStackRenderState itemState = new ItemStackRenderState();
                itemModelResolver.updateForTopItem(itemState, stack, context, animatable.level(), null, animatable.getId());
                result.add(RenderData.item(boneName, context, itemState));
                heldItems.put(boneName, new HeldItemData(stack, offhand));
            }

            @Override
            public void addRenderData(T animatable, Void instance, HumanoidGeoRenderState state, float partialTick) {
                state.addGeckolibData(CONTENTS, getRelevantBones(animatable, instance, state, partialTick));
            }

            @Override
            protected void submitItemStackRender(PoseStack poseStack, GeoBone bone, ItemStackRenderState item,
                                                 ItemDisplayContext displayContext, HumanoidGeoRenderState state,
                                                 SubmitNodeCollector collector, int packedLight) {
                String boneName = bone.name();
                Map<String, HeldItemData> heldItems = state.getOrDefaultGeckolibData(HELD_ITEMS, Map.of());
                HeldItemData data = heldItems.get(boneName);
                Mob mob = state.getGeckolibData(ANIMATABLE);
                float partialTick = state.getOrDefaultGeckolibData(PARTIAL_TICK, 0f);
                poseStack.translate(0, 0, -0.0625);
                poseStack.translate(0, -0.0625, 0);
                boolean offhand = data != null && data.offhand();
                poseStack.rotateDegrees(Axis.XP, -90f);
                if (data != null && data.stack().getItem() instanceof ShieldItem) {
                    if (offhand) {
                        poseStack.translate(0, 0.125, 0.25);
                        poseStack.rotateDegrees(Axis.YP, 180);
                    } else {
                        poseStack.translate(0, 0.125, -0.25);
                    }
                }
                if (mob instanceof AbstractSpellCastingMob castingMob && boneName.equals("torso") && data != null) {
                    float hipOffset = castingMob.getItemBySlot(EquipmentSlot.CHEST).isEmpty() ? .25f : .325f;
                    poseStack.translate(castingMob.isLeftHanded() ? hipOffset : -hipOffset, 0, -.4);
                    poseStack.rotateDegrees(Axis.XP, 215f);
                    poseStack.scale(.85f, .85f, .85f);
                }
                if (mob != null && data != null) {
                    adjustHandItemRendering(poseStack, data.stack(), (T) mob, partialTick, offhand);
                }
                super.submitItemStackRender(poseStack, bone, item, displayContext, state, collector, packedLight);
            }
        });
    }

    protected boolean isBoneMainHand(AbstractSpellCastingMob entity, String boneName) {
        return entity.isLeftHanded() && boneName.equals(LEFT_HAND) || !entity.isLeftHanded() && boneName.equals(RIGHT_HAND);
    }

    protected boolean shouldWeaponBeSheathed(AbstractSpellCastingMob entity) {
        return entity.shouldSheathSword() && !entity.isAggressive();
    }

    protected void adjustHandItemRendering(PoseStack poseStack, ItemStack stack, T animatable, float partialTick, boolean offhand) {
    }

    @Override
    public void addRenderData(T animatable, Void instance, HumanoidGeoRenderState state, float partialTick) {
        super.addRenderData(animatable, instance, state, partialTick);

        // 26.3 can leave walkAnimation.speed() at zero while AI navigation is moving the mob.
        // Preserve GeckoLib's default signal, but fall back to the actual horizontal velocity.
        boolean moving = animatable.walkAnimation.speed() > 0.015f
                || animatable.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4;
        state.addGeckolibData(DataTickets.IS_MOVING, moving);

        // Resolve the controller manager from the actual entity before GeckoLib extracts controller states.
        AnimatableManager<?> entityManager = animatable.getAnimatableInstanceCache().getManagerForId(animatable.getId());
        state.addGeckolibData(DataTickets.ANIMATABLE_MANAGER, entityManager);
    }
    @Override
    public void submit(HumanoidGeoRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        Mob diagnosticMob = state.getGeckolibData(ANIMATABLE);
        if (diagnosticMob instanceof AbstractSpellCastingMob castingMob) {
            // Rebind the final MC 26.3 submitted state to the entity's actual GeckoLib manager.
            long entityInstanceId = castingMob.getId();
            AnimatableManager<?> entityManager = castingMob.getAnimatableInstanceCache().getManagerForId(entityInstanceId);
            state.addGeckolibData(DataTickets.ANIMATABLE_INSTANCE_ID, entityInstanceId);
            state.addGeckolibData(DataTickets.ANIMATABLE_MANAGER, entityManager);
            AnimationProcessor.extractControllerStates(castingMob, state, (GeoModel) getGeoModel());
        }
        super.submit(state, poseStack, collector, camera);
    }

    @Override
    public RenderType getRenderType(HumanoidGeoRenderState state, Identifier texture) {
        return state.isInvisible ? RenderTypes.entityTranslucent(texture) : RenderTypes.entityCutout(texture);
    }
}
