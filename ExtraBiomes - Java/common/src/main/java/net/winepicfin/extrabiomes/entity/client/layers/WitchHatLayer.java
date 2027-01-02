package net.winepicfin.extrabiomes.entity.client.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.entity.client.JellyfishModel;
import net.winepicfin.extrabiomes.entity.WitchHatSeason;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class WitchHatLayer<T extends LivingEntity, M extends HierarchicalModel<T>> extends RenderLayer<T, M> {
    private final ModelPart hat;
    private final List<ModelPart> wearingParts;

    public WitchHatLayer(RenderLayerParent<T, M> renderer, ModelPart hat, String... pathBelowModelRoot) {
        super(renderer);
        this.hat = hat;
        this.wearingParts = findParts(renderer.getModel().root(), pathBelowModelRoot);
    }

    private static List<ModelPart> findParts(ModelPart root, String[] path) {
        ModelPart part = root;
        List<ModelPart> parts = new ArrayList<>(List.of(root));
        for (String name : path) {
            part = part.getChild(name);
            parts.add(part);
        }
        return parts;
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(T entity) {
        String mobId = Registry.ENTITY_TYPE.getKey(entity.getType()).getPath();
        return new ResourceLocation(ExtraBiomes.MOD_ID, "textures/entity/witch_hats/" + mobId + ".png");
    }

    @Override
    public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isInvisible() || !WitchHatSeason.wearsWitchHat(entity.getName().getString(), LocalDate.now())) {
            return;
        }
        poseStack.pushPose();
        for (ModelPart part : wearingParts) {
            part.translateAndRotate(poseStack);
            if (getParentModel() instanceof JellyfishModel<?> jellyfish) {
                jellyfish.scaleWornPart(part, poseStack);
            }
        }
        hat.render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(entity))), packedLight,
                LivingEntityRenderer.getOverlayCoords(entity, 0.0F));
        poseStack.popPose();
    }
}
