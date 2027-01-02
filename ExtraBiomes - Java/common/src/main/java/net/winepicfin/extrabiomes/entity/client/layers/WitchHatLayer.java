package net.winepicfin.extrabiomes.entity.client.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.entity.client.state.WitchHatRenderState;

import java.util.ArrayList;
import java.util.List;

public class WitchHatLayer<S extends WitchHatRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    private final ModelPart hat;
    private final List<ModelPart> wearingParts;

    public WitchHatLayer(RenderLayerParent<S, M> renderer, ModelPart hat, String... pathBelowModelRoot) {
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

    private static ResourceLocation hatTexture(EntityRenderState state) {
        String mobId = BuiltInRegistries.ENTITY_TYPE.getKey(state.entityType).getPath();
        return ResourceLocation.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "textures/entity/witch_hats/" + mobId + ".png");
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
        if (!state.wearsWitchHat || state.isInvisible) {
            return;
        }
        poseStack.pushPose();
        wearingParts.forEach(part -> part.translateAndRotate(poseStack));
        collector.submitModelPart(hat, poseStack, RenderType.entityCutoutNoCull(hatTexture(state)), light,
                LivingEntityRenderer.getOverlayCoords(state, 0.0F), null, false, false, -1, null, state.outlineColor);
        poseStack.popPose();
    }
}
