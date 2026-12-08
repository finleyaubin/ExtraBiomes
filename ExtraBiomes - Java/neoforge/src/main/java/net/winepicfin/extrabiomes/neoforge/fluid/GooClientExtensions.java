package net.winepicfin.extrabiomes.neoforge.fluid;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.extensions.common.IClientFluidExtensions;
import net.winepicfin.extrabiomes.ExtraBiomes;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class GooClientExtensions implements IClientFluidExtensions {
    public static final Identifier STILL_TEXTURE = Identifier.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "misc/goo_still");
    public static final Identifier FLOWING_TEXTURE = Identifier.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "misc/goo_flow");
    public static final Identifier OVERLAY_TEXTURE = Identifier.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "misc/goo");
    public static final int TINT_COLOUR = 0xFFFFFFFF;
    private static final Vector3f FOG_COLOUR = new Vector3f(224f / 255f, 56f / 255f, 208f / 255f);

    @Override
    public void modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f fluidFogColor) {
        fluidFogColor.set(FOG_COLOUR.x, FOG_COLOUR.y, FOG_COLOUR.z, fluidFogColor.w());
    }

    @Override
    public void modifyFogRender(Camera camera, @Nullable FogEnvironment environment, float renderDistance, float partialTick, FogData fogData) {
        fogData.environmentalStart = 0.6f;
        fogData.environmentalEnd = 3f;
    }
}
