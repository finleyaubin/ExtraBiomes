package net.winepicfin.extrabiomes.entity.client;
// Generated from the Bedrock mob models by tools/build_java_witch_hats.py

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

final class WitchHatShapes {
    private static final int TEXTURE_WIDTH = 64;
    private static final int TEXTURE_HEIGHT = 128;

    private WitchHatShapes() {
    }

    static LayerDefinition giantTortoise() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();
        part = part.addOrReplaceChild("witch_hat", CubeListBuilder.create()
                        .texOffs(0, 64).addBox(3.0785F, -2.646F, 3.0785F, 10.0F, 2.0F, 10.0F,
                        new CubeDeformation(3.0785F, 0.6157F, 3.0785F)),
                PartPose.offsetAndRotation(-8.0F, 4.9688F, 4.0F, -1.5708F, 0.0F, 0.0F));
        part = part.addOrReplaceChild("witch_hat2", CubeListBuilder.create()
                        .texOffs(0, 76).addBox(-5.9235F, -7.6549F, -5.9235F, 7.0F, 4.0F, 7.0F,
                        new CubeDeformation(2.155F, 1.2314F, 2.155F)),
                PartPose.offsetAndRotation(10.906F, 0.0505F, 11.3099F, -0.0524F, 0.0F, 0.0262F));
        part = part.addOrReplaceChild("witch_hat3", CubeListBuilder.create()
                        .texOffs(0, 87).addBox(-4.0196F, -7.655F, -3.6157F, 4.0F, 4.0F, 4.0F,
                        new CubeDeformation(1.2314F, 1.2314F, 1.2314F)),
                PartPose.offsetAndRotation(0.0F, -4.8471F, 0.0F, -0.1047F, 0.0F, 0.0524F));
        part = part.addOrReplaceChild("witch_hat4", CubeListBuilder.create()
                        .texOffs(0, 95).addBox(-2.1157F, -5.8471F, -1.3079F, 1.0F, 2.0F, 1.0F,
                        new CubeDeformation(0.7118F, 1.0196F, 0.7118F)),
                PartPose.offsetAndRotation(0.0F, -4.8471F, 0.0F, -0.2094F, 0.0F, 0.1047F));
        return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    static LayerDefinition harpy() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();
        part = part.addOrReplaceChild("witch_hat", CubeListBuilder.create()
                        .texOffs(0, 64).addBox(0.0F, -2.0187F, 0.0F, 10.0F, 2.0F, 10.0F,
                        new CubeDeformation(0.0F, 0.0F, 0.0F)),
                PartPose.offsetAndRotation(-4.0F, -8.0312F, -6.0F, 0.0F, -0.1309F, 0.0F));
        part = part.addOrReplaceChild("witch_hat2", CubeListBuilder.create()
                        .texOffs(0, 76).addBox(-5.0F, -5.5F, -5.0F, 7.0F, 4.0F, 7.0F,
                        new CubeDeformation(0.0F, 0.0F, 0.0F)),
                PartPose.offsetAndRotation(6.75F, 0.0312F, 7.0F, -0.0524F, 0.0F, 0.0262F));
        part = part.addOrReplaceChild("witch_hat3", CubeListBuilder.create()
                        .texOffs(0, 87).addBox(-3.25F, -5.5F, -3.0F, 4.0F, 4.0F, 4.0F,
                        new CubeDeformation(0.0F, 0.0F, 0.0F)),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, -0.1047F, 0.0F, 0.0524F));
        part = part.addOrReplaceChild("witch_hat4", CubeListBuilder.create()
                        .texOffs(0, 95).addBox(-1.5F, -4.0F, -1.0F, 1.0F, 2.0F, 1.0F,
                        new CubeDeformation(0.25F, 0.25F, 0.25F)),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, -0.2094F, 0.0F, 0.1047F));
        return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    static LayerDefinition hoppleshroom() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();
        part = part.addOrReplaceChild("witch_hat", CubeListBuilder.create()
                        .texOffs(0, 64).addBox(2.15F, -2.4568F, 2.15F, 10.0F, 2.0F, 10.0F,
                        new CubeDeformation(2.15F, 0.43F, 2.15F)),
                PartPose.offset(-7.0F, -4.0312F, -7.0F));
        part = part.addOrReplaceChild("witch_hat2", CubeListBuilder.create()
                        .texOffs(0, 76).addBox(-5.645F, -7.005F, -5.645F, 7.0F, 4.0F, 7.0F,
                        new CubeDeformation(1.505F, 0.86F, 1.505F)),
                PartPose.offsetAndRotation(9.6525F, 0.0447F, 10.01F, -0.0524F, 0.0F, 0.0262F));
        part = part.addOrReplaceChild("witch_hat3", CubeListBuilder.create()
                        .texOffs(0, 87).addBox(-3.7875F, -7.005F, -3.43F, 4.0F, 4.0F, 4.0F,
                        new CubeDeformation(0.86F, 0.86F, 0.86F)),
                PartPose.offsetAndRotation(0.0F, -4.29F, 0.0F, -0.1047F, 0.0F, 0.0524F));
        part = part.addOrReplaceChild("witch_hat4", CubeListBuilder.create()
                        .texOffs(0, 95).addBox(-1.93F, -5.29F, -1.215F, 1.0F, 2.0F, 1.0F,
                        new CubeDeformation(0.5725F, 0.7875F, 0.5725F)),
                PartPose.offsetAndRotation(0.0F, -4.29F, 0.0F, -0.2094F, 0.0F, 0.1047F));
        return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    static LayerDefinition jellyfish() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();
        part = part.addOrReplaceChild("witch_hat", CubeListBuilder.create()
                        .texOffs(0, 64).addBox(0.0F, -2.0188F, 0.0F, 10.0F, 2.0F, 10.0F,
                        new CubeDeformation(0.0F, 0.0F, 0.0F)),
                PartPose.offset(-5.0F, -5.0312F, -5.0F));
        part = part.addOrReplaceChild("witch_hat2", CubeListBuilder.create()
                        .texOffs(0, 76).addBox(-5.0F, -5.5F, -5.0F, 7.0F, 4.0F, 7.0F,
                        new CubeDeformation(0.0F, 0.0F, 0.0F)),
                PartPose.offsetAndRotation(6.75F, 0.0312F, 7.0F, -0.0524F, 0.0F, 0.0262F));
        part = part.addOrReplaceChild("witch_hat3", CubeListBuilder.create()
                        .texOffs(0, 87).addBox(-3.25F, -5.5F, -3.0F, 4.0F, 4.0F, 4.0F,
                        new CubeDeformation(0.0F, 0.0F, 0.0F)),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, -0.1047F, 0.0F, 0.0524F));
        part = part.addOrReplaceChild("witch_hat4", CubeListBuilder.create()
                        .texOffs(0, 95).addBox(-1.5F, -4.0F, -1.0F, 1.0F, 2.0F, 1.0F,
                        new CubeDeformation(0.25F, 0.25F, 0.25F)),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, -0.2094F, 0.0F, 0.1047F));
        return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    static LayerDefinition piranha() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();
        part = part.addOrReplaceChild("witch_hat", CubeListBuilder.create()
                        .texOffs(0, 64).addBox(-3.35F, -1.3362F, -3.35F, 10.0F, 2.0F, 10.0F,
                        new CubeDeformation(-3.35F, -0.67F, -3.35F)),
                PartPose.offset(-1.6F, -2.0312F, -4.0F));
        part = part.addOrReplaceChild("witch_hat2", CubeListBuilder.create()
                        .texOffs(0, 76).addBox(-3.995F, -3.155F, -3.995F, 7.0F, 4.0F, 7.0F,
                        new CubeDeformation(-2.345F, -1.34F, -2.345F)),
                PartPose.offsetAndRotation(2.2275F, 0.0103F, 2.31F, -0.0524F, 0.0F, 0.0262F));
        part = part.addOrReplaceChild("witch_hat3", CubeListBuilder.create()
                        .texOffs(0, 87).addBox(-2.4125F, -3.155F, -2.33F, 4.0F, 4.0F, 4.0F,
                        new CubeDeformation(-1.34F, -1.34F, -1.34F)),
                PartPose.offsetAndRotation(0.0F, -0.99F, 0.0F, -0.1047F, 0.0F, 0.0524F));
        part = part.addOrReplaceChild("witch_hat4", CubeListBuilder.create()
                        .texOffs(0, 95).addBox(-0.83F, -1.99F, -0.665F, 1.0F, 2.0F, 1.0F,
                        new CubeDeformation(-0.2525F, -0.5875F, -0.2525F)),
                PartPose.offsetAndRotation(0.0F, -0.99F, 0.0F, -0.2094F, 0.0F, 0.1047F));
        return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    static LayerDefinition puckoo() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();
        part = part.addOrReplaceChild("witch_hat", CubeListBuilder.create()
                        .texOffs(0, 64).addBox(0.0F, -2.0188F, 0.0F, 10.0F, 2.0F, 10.0F,
                        new CubeDeformation(0.0F, 0.0F, 0.0F)),
                PartPose.offsetAndRotation(-5.0F, -3.0312F, -7.0F, -0.1745F, -0.0873F, 0.0F));
        part = part.addOrReplaceChild("witch_hat2", CubeListBuilder.create()
                        .texOffs(0, 76).addBox(-5.0F, -5.5F, -5.0F, 7.0F, 4.0F, 7.0F,
                        new CubeDeformation(0.0F, 0.0F, 0.0F)),
                PartPose.offsetAndRotation(6.75F, 0.0312F, 7.0F, -0.0524F, 0.0F, 0.0262F));
        part = part.addOrReplaceChild("witch_hat3", CubeListBuilder.create()
                        .texOffs(0, 87).addBox(-3.25F, -5.5F, -3.0F, 4.0F, 4.0F, 4.0F,
                        new CubeDeformation(0.0F, 0.0F, 0.0F)),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, -0.1047F, 0.0F, 0.0524F));
        part = part.addOrReplaceChild("witch_hat4", CubeListBuilder.create()
                        .texOffs(0, 95).addBox(-1.5F, -4.0F, -1.0F, 1.0F, 2.0F, 1.0F,
                        new CubeDeformation(0.25F, 0.25F, 0.25F)),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, -0.2094F, 0.0F, 0.1047F));
        return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    static LayerDefinition treefrog() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();
        part = part.addOrReplaceChild("witch_hat", CubeListBuilder.create()
                        .texOffs(0, 64).addBox(-2.35F, -1.5399F, -2.35F, 10.0F, 2.0F, 10.0F,
                        new CubeDeformation(-2.35F, -0.47F, -2.35F)),
                PartPose.offsetAndRotation(-2.5F, -0.0312F, -3.0F, -0.1745F, 0.0F, 0.0F));
        part = part.addOrReplaceChild("witch_hat2", CubeListBuilder.create()
                        .texOffs(0, 76).addBox(-4.295F, -3.855F, -4.295F, 7.0F, 4.0F, 7.0F,
                        new CubeDeformation(-1.645F, -0.94F, -1.645F)),
                PartPose.offsetAndRotation(3.5775F, 0.0166F, 3.71F, -0.0524F, 0.0F, 0.0262F));
        part = part.addOrReplaceChild("witch_hat3", CubeListBuilder.create()
                        .texOffs(0, 87).addBox(-2.6625F, -3.855F, -2.53F, 4.0F, 4.0F, 4.0F,
                        new CubeDeformation(-0.94F, -0.94F, -0.94F)),
                PartPose.offsetAndRotation(0.0F, -1.59F, 0.0F, -0.1047F, 0.0F, 0.0524F));
        part = part.addOrReplaceChild("witch_hat4", CubeListBuilder.create()
                        .texOffs(0, 95).addBox(-1.03F, -2.59F, -0.765F, 1.0F, 2.0F, 1.0F,
                        new CubeDeformation(-0.1025F, -0.3375F, -0.1025F)),
                PartPose.offsetAndRotation(0.0F, -1.59F, 0.0F, -0.2094F, 0.0F, 0.1047F));
        return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    static LayerDefinition worm() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();
        part = part.addOrReplaceChild("witch_hat", CubeListBuilder.create()
                        .texOffs(0, 64).addBox(-3.4F, -1.326F, -3.4F, 10.0F, 2.0F, 10.0F,
                        new CubeDeformation(-3.4F, -0.68F, -3.4F)),
                PartPose.offset(-2.0F, -1.0312F, -4.0F));
        part = part.addOrReplaceChild("witch_hat2", CubeListBuilder.create()
                        .texOffs(0, 76).addBox(-3.98F, -3.12F, -3.98F, 7.0F, 4.0F, 7.0F,
                        new CubeDeformation(-2.38F, -1.36F, -2.38F)),
                PartPose.offsetAndRotation(2.16F, 0.01F, 2.24F, -0.0524F, 0.0F, 0.0262F));
        part = part.addOrReplaceChild("witch_hat3", CubeListBuilder.create()
                        .texOffs(0, 87).addBox(-2.4F, -3.12F, -2.32F, 4.0F, 4.0F, 4.0F,
                        new CubeDeformation(-1.36F, -1.36F, -1.36F)),
                PartPose.offsetAndRotation(0.0F, -0.96F, 0.0F, -0.1047F, 0.0F, 0.0524F));
        part = part.addOrReplaceChild("witch_hat4", CubeListBuilder.create()
                        .texOffs(0, 95).addBox(-0.82F, -1.96F, -0.66F, 1.0F, 2.0F, 1.0F,
                        new CubeDeformation(-0.26F, -0.6F, -0.26F)),
                PartPose.offsetAndRotation(0.0F, -0.96F, 0.0F, -0.2094F, 0.0F, 0.1047F));
        return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }
}
