package net.winepicfin.extrabiomes.worldgen;

import com.google.common.collect.ImmutableSet;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Set;

/** 1.18.2 carvers hold a hardcoded block set instead of the overworld_carver_replaceables tag. */
public final class CarverReplaceables {
    private CarverReplaceables() {
    }

    public static Set<Block> withModTerrain(Set<Block> vanilla) {
        return ImmutableSet.<Block>builder()
                .addAll(vanilla)
                // ModSurfaceRules' terracotta bands, and the Netherlands' netherrack ground.
                .add(Blocks.WHITE_GLAZED_TERRACOTTA, Blocks.ORANGE_GLAZED_TERRACOTTA, Blocks.RED_GLAZED_TERRACOTTA,
                        Blocks.BLACK_GLAZED_TERRACOTTA, Blocks.NETHERRACK,
                        // Part of #dirt, which the 1.19 tag includes.
                        Blocks.MOSS_BLOCK, Blocks.ROOTED_DIRT)
                .build();
    }
}
