package net.winepicfin.extrabiomes.fabric.mixin;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.WoodType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 1.18.2 crashes on a namespaced wood type; this is the same handling Forge patches in. */
@Mixin(Sheets.class)
public class SheetsMixin {
    @Inject(method = "createSignMaterial", at = @At("HEAD"), cancellable = true)
    private static void extrabiomes$createNamespacedSignMaterial(WoodType woodType, CallbackInfoReturnable<Material> info) {
        ResourceLocation name = new ResourceLocation(woodType.name());
        info.setReturnValue(new Material(Sheets.SIGN_SHEET, new ResourceLocation(name.getNamespace(), "entity/signs/" + name.getPath())));
    }
}
