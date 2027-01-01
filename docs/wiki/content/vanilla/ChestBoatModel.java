// Minecraft's BoatModel.createChestBoatModel, chest parts only (26.4), with the paddles posed as on an idle boat. Read by mob_models.py.
PartDefinition chest_bottom = partdefinition.addOrReplaceChild("chest_bottom", CubeListBuilder.create().texOffs(0, 76).addBox(0F, 0F, 0F, 12F, 8F, 12F), PartPose.offsetAndRotation(-2F, -5F, -6F, 0F, -1.5708F, 0F));
PartDefinition chest_lid = partdefinition.addOrReplaceChild("chest_lid", CubeListBuilder.create().texOffs(0, 59).addBox(0F, 0F, 0F, 12F, 4F, 12F), PartPose.offsetAndRotation(-2F, -9F, -6F, 0F, -1.5708F, 0F));
PartDefinition chest_lock = partdefinition.addOrReplaceChild("chest_lock", CubeListBuilder.create().texOffs(0, 59).addBox(0F, 0F, 0F, 2F, 4F, 1F), PartPose.offsetAndRotation(-1F, -6F, -1F, 0F, -1.5708F, 0F));
LayerDefinition.create(meshdefinition, 128, 128);
