package io.redspace.ironsspellbooks.entity.armor.priest;

import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import io.redspace.ironsspellbooks.entity.armor.GenericCustomArmorRenderer;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.item.armor.PriestArmorItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.EquipmentSlot;

public class PriestArmorRenderer extends GenericCustomArmorRenderer<PriestArmorItem> {
    public PriestArmorRenderer(GeoModel<PriestArmorItem> model) {
        super(model);
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<HumanoidGeoRenderState> info, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(info, snapshots);
        if (info.getGeckolibData(GeoArmorRenderer.CURRENT_SLOT) != EquipmentSlot.HEAD) return;
        HumanoidModel<?> baseModel = info.getGeckolibData(GeoArmorRenderer.BASE_MODEL);
        snapshots.ifPresent("altArmorHood", bone -> {
            bone.skipRender(false);
            if (baseModel != null) {
                ModelPart head = baseModel.head;
                bone.setRotation(head.xRot, head.yRot, head.zRot);
                bone.setTranslation(head.x, -head.y, head.z);
            }
        });
    }
}