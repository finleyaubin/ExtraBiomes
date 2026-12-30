package net.winepicfin.extrabiomes.fabric.entity.client.armour;

import net.minecraft.resources.ResourceLocation;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.fabric.item.custom.FrogHelmetItem;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class FrogHelmetModel extends AnimatedGeoModel<FrogHelmetItem> {
    @Override
    public ResourceLocation getModelLocation(FrogHelmetItem item) {
        return new ResourceLocation(ExtraBiomes.MOD_ID, "geo/item/armour/frog_helmet.geo.json");
    }

    @Override
    public ResourceLocation getTextureLocation(FrogHelmetItem item) {
        return new ResourceLocation(ExtraBiomes.MOD_ID, "textures/item/armour/frog_helmet.png");
    }

    // The helmet has no animation controllers, so GeckoLib never loads this file.
    @Override
    public ResourceLocation getAnimationFileLocation(FrogHelmetItem item) {
        return new ResourceLocation(ExtraBiomes.MOD_ID, "animations/item/armour/frog_helmet.animation.json");
    }
}
