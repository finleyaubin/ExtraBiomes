package net.winepicfin.extrabiomes.fabric.entity.client.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.WolfModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.item.ItemStack;
import net.winepicfin.extrabiomes.fabric.item.custom.FrogHelmetItem;
import net.winepicfin.extrabiomes.fabric.mixin.WolfModelAccessor;
import net.winepicfin.extrabiomes.item.ModItems;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib3.renderers.geo.GeoArmorRenderer;

// Fabric equivalent of forge/.../forge/entity/client/layers/WolfFrogHatLayer.java - same rendering
// approach, but reads WolfModel's private "head" field via the WolfModelAccessor mixin instead of
// Forge's access-transformer-widened field.
public class WolfFrogHatLayer extends RenderLayer<Wolf, WolfModel<Wolf>> {
    private HumanoidModel<?> baseModel;

    public WolfFrogHatLayer(RenderLayerParent<Wolf, WolfModel<Wolf>> parent) {
        super(parent);
    }

    @Override
    public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, @NotNull Wolf wolf,
                        float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack headItem = wolf.getItemBySlot(EquipmentSlot.HEAD);
        if (headItem.getItem() != ModItems.FROG_HELMET.get() || wolf.isInvisible()) return;

        if (this.baseModel == null)
            this.baseModel = new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER));

        poseStack.pushPose();
        ((WolfModelAccessor) this.getParentModel()).extrabiomes$getHead().translateAndRotate(poseStack);
        poseStack.translate(0.05D, -0.6D, -0.02D);
        GeoArmorRenderer<?> renderer = GeoArmorRenderer.getRenderer(FrogHelmetItem.class);
        renderer.setCurrentItem(wolf, headItem, EquipmentSlot.HEAD, this.baseModel);
        renderer.render(poseStack, buffer, packedLight);
        poseStack.popPose();
    }
}
