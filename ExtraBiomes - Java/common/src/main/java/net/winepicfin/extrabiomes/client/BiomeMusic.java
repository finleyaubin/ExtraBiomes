package net.winepicfin.extrabiomes.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.MusicInfo;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.world.entity.player.Abilities;
import net.winepicfin.extrabiomes.Config;
import net.winepicfin.extrabiomes.ExtraBiomes;

import javax.annotation.Nullable;

public final class BiomeMusic {
    private BiomeMusic() {
    }

    @Nullable
    public static MusicInfo applyConfig(@Nullable MusicInfo selected) {
        if (Config.biomeMusic || selected == null || selected.music() == null || !isFromThisMod(selected.music())) {
            return selected;
        }
        Abilities abilities = Minecraft.getInstance().player.getAbilities();
        return new MusicInfo(abilities.instabuild && abilities.mayfly ? Musics.CREATIVE : Musics.GAME, selected.volume());
    }

    private static boolean isFromThisMod(Music music) {
        return music.getEvent().value().location().getNamespace().equals(ExtraBiomes.MOD_ID);
    }
}
