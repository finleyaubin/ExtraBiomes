package net.winepicfin.extrabiomes.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;

/** Renders a part scaled about its pivot, as ModelPart's own scale fields do from 1.19. */
final class ScaledPart {
    private ScaledPart() {
    }

    static void render(ModelPart part, float xScale, float yScale, float zScale, PoseStack poseStack, VertexConsumer consumer,
                       int light, int overlay, float red, float green, float blue, float alpha) {
        PartPose pose = part.storePose();
        poseStack.pushPose();
        part.translateAndRotate(poseStack);
        poseStack.scale(xScale, yScale, zScale);
        part.loadPose(PartPose.ZERO);
        part.render(poseStack, consumer, light, overlay, red, green, blue, alpha);
        part.loadPose(pose);
        poseStack.popPose();
    }
}
