package net.winepicfin.extrabiomes.entity.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;

import java.util.Map;
import java.util.stream.Collectors;

/** The baked pose of every part, so additive animations start fresh each frame (1.19 added resetPose for this). */
final class InitialPose {
    private final Map<ModelPart, PartPose> poses;

    InitialPose(ModelPart root) {
        this.poses = root.getAllParts().collect(Collectors.toMap(part -> part, ModelPart::storePose));
    }

    void restore() {
        poses.forEach(ModelPart::loadPose);
    }
}
