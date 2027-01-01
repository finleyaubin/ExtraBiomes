// Minecraft's BoatModel.createBoatModel (26.4), with the paddles posed as on an idle boat. Read by mob_models.py.
PartDefinition bottom = partdefinition.addOrReplaceChild("bottom", CubeListBuilder.create().texOffs(0, 0).addBox(-14F, -9F, -3F, 28F, 16F, 3F), PartPose.offsetAndRotation(0F, 3F, 1F, 1.5708F, 0F, 0F));
PartDefinition back = partdefinition.addOrReplaceChild("back", CubeListBuilder.create().texOffs(0, 19).addBox(-13F, -7F, -1F, 18F, 6F, 2F), PartPose.offsetAndRotation(-15F, 4F, 4F, 0F, 4.71239F, 0F));
PartDefinition front = partdefinition.addOrReplaceChild("front", CubeListBuilder.create().texOffs(0, 27).addBox(-8F, -7F, -1F, 16F, 6F, 2F), PartPose.offsetAndRotation(15F, 4F, 0F, 0F, 1.5708F, 0F));
PartDefinition right = partdefinition.addOrReplaceChild("right", CubeListBuilder.create().texOffs(0, 35).addBox(-14F, -7F, -1F, 28F, 6F, 2F), PartPose.offsetAndRotation(0F, 4F, -9F, 0F, 3.14159F, 0F));
PartDefinition left = partdefinition.addOrReplaceChild("left", CubeListBuilder.create().texOffs(0, 43).addBox(-14F, -7F, -1F, 28F, 6F, 2F), PartPose.offset(0F, 4F, 9F));
PartDefinition left_paddle = partdefinition.addOrReplaceChild("left_paddle", CubeListBuilder.create().texOffs(62, 0).addBox(-1F, 0F, -5F, 2F, 2F, 18F).addBox(-1.001F, -3F, 8F, 1F, 6F, 7F), PartPose.offsetAndRotation(3F, -5F, 9F, -0.654498F, 0.66089F, 0.19635F));
PartDefinition right_paddle = partdefinition.addOrReplaceChild("right_paddle", CubeListBuilder.create().texOffs(62, 20).addBox(-1F, 0F, -5F, 2F, 2F, 18F).addBox(0.001F, -3F, 8F, 1F, 6F, 7F), PartPose.offsetAndRotation(3F, -5F, -9F, -0.654498F, 2.4807F, 0.19635F));
LayerDefinition.create(meshdefinition, 128, 64);
