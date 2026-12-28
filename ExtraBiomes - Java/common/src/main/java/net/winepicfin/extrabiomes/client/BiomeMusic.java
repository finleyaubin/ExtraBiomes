package net.winepicfin.extrabiomes.client;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.Music;
import net.minecraft.world.attribute.BackgroundMusic;
import net.minecraft.world.entity.player.Abilities;
import net.winepicfin.extrabiomes.Config;
import net.winepicfin.extrabiomes.ExtraBiomes;

import javax.annotation.Nullable;

public final class BiomeMusic {
    private BiomeMusic() {
    }

    @Nullable
    public static Music applyConfig(@Nullable Music selected) {
        if (Config.biomeMusic || selected == null || !isFromThisMod(selected)) {
            return selected;
        }
        Abilities abilities = Minecraft.getInstance().player.getAbilities();
        return BackgroundMusic.OVERWORLD.select(abilities.instabuild && abilities.mayfly, false).orElseThrow();
    }

    private static boolean isFromThisMod(Music music) {
        return music.sound().value().location().getNamespace().equals(ExtraBiomes.MOD_ID);
    }
}
