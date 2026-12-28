package net.winepicfin.extrabiomes.fabric.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.MusicInfo;
import net.winepicfin.extrabiomes.client.BiomeMusic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMusicMixin {
    @Inject(method = "getSituationalMusic", at = @At("RETURN"), cancellable = true)
    private void extrabiomes$applyMusicConfig(CallbackInfoReturnable<MusicInfo> cir) {
        cir.setReturnValue(BiomeMusic.applyConfig(cir.getReturnValue()));
    }
}
