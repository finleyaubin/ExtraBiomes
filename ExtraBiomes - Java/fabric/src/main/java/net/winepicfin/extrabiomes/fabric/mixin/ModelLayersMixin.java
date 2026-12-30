package net.winepicfin.extrabiomes.fabric.mixin;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.WoodType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 1.18.2 crashes on a namespaced wood type; this is the same handling Forge patches in. */
@Mixin(ModelLayers.class)
public class ModelLayersMixin {
    @Inject(method = "createSignModelName", at = @At("HEAD"), cancellable = true)
    private static void extrabiomes$createNamespacedSignModelName(WoodType woodType, CallbackInfoReturnable<ModelLayerLocation> info) {
        ResourceLocation name = new ResourceLocation(woodType.name());
        info.setReturnValue(new ModelLayerLocation(new ResourceLocation(name.getNamespace(), "sign/" + name.getPath()), "main"));
    }
}
