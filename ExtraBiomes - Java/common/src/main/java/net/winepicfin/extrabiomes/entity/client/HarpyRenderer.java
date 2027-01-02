package net.winepicfin.extrabiomes.entity.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.entity.client.state.WitchHatRenderState;
import net.winepicfin.extrabiomes.entity.custom.HarpyEntity;
import org.jetbrains.annotations.NotNull;

public class HarpyRenderer extends WitchHatMobRenderer<HarpyEntity, WitchHatRenderState, HarpyModel<WitchHatRenderState>> {
    public HarpyRenderer(EntityRendererProvider.Context context) {
        super(context, new HarpyModel<>(context.bakeLayer(ModModelLayers.HARPY)), 0.5f,
                WitchHatShapes.harpy(), "root", "waist", "body", "head");
    }

    @Override
    public WitchHatRenderState createRenderState() {
        return new WitchHatRenderState();
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(WitchHatRenderState state) {
        return ResourceLocation.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "textures/entity/harpy.png");
    }
}
