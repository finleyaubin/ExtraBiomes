package net.winepicfin.extrabiomes.event;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderBlockOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.forge.fluid.ModFluids;

// 1.18.2 fluids cannot set their own fog, and goo is tagged as water (for swimming), so both are overridden here.
@Mod.EventBusSubscriber(modid = ExtraBiomes.MOD_ID, value = Dist.CLIENT)
public class GooViewHandler {
    @SubscribeEvent
    public static void colourFog(EntityViewRenderEvent.FogColors event) {
        if (!isInGoo(event.getCamera())) return;
        event.setRed(224f / 255f);
        event.setGreen(56f / 255f);
        event.setBlue(208f / 255f);
    }

    @SubscribeEvent
    public static void thickenFog(EntityViewRenderEvent.RenderFogEvent event) {
        if (!isInGoo(event.getCamera())) return;
        event.setNearPlaneDistance(0.6f);
        event.setFarPlaneDistance(3f);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void hideWaterOverlay(RenderBlockOverlayEvent event) {
        if (event.getOverlayType() == RenderBlockOverlayEvent.OverlayType.WATER
                && isInGoo(Minecraft.getInstance().gameRenderer.getMainCamera())) {
            event.setCanceled(true);
        }
    }

    private static boolean isInGoo(Camera camera) {
        Level level = Minecraft.getInstance().level;
        BlockPos pos = camera.getBlockPosition();
        FluidState fluid = level.getFluidState(pos);
        return fluid.getType().isSame(ModFluids.SOURCE_GOO.get())
                && camera.getPosition().y < pos.getY() + fluid.getHeight(level, pos);
    }
}
