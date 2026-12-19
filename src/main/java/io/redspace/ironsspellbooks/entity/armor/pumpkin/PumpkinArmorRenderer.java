package io.redspace.ironsspellbooks.entity.armor.pumpkin;

import io.redspace.ironsspellbooks.entity.armor.GenericCustomArmorRenderer;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.item.armor.PumpkinArmorItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.EquipmentSlot;
import com.geckolib.animation.state.BoneSnapshot;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;

/** Keeps the pumpkin armor's extra head overlay attached to the wearer's head on the 26.3 pipeline. */
public class PumpkinArmorRenderer extends GenericCustomArmorRenderer<PumpkinArmorItem> {
    public PumpkinArmorRenderer(GeoModel<PumpkinArmorItem> model) {
        super(model);
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<HumanoidGeoRenderState> info, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(info, snapshots);
        EquipmentSlot currentSlot = info.getGeckolibData(GeoArmorRenderer.CURRENT_SLOT);
        if (currentSlot != EquipmentSlot.CHEST) return;
        HumanoidModel<?> baseModel = info.getGeckolibData(GeoArmorRenderer.BASE_MODEL);
        snapshots.ifPresent("armorBodyHeadLayer", bone -> {
            bone.skipRender(false);
            if (baseModel != null) {
                ModelPart head = baseModel.head;
                bone.setRotation(head.xRot, head.yRot, head.zRot);
                bone.setTranslation(head.x, -head.y, head.z);
            }
        });
    }
}