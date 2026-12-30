package net.winepicfin.extrabiomes.fabric.mixin;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;

@Mixin(WorldCarver.class)
public interface WorldCarverAccessor {
    @Accessor("replaceableBlocks")
    Set<Block> getReplaceableBlocks();

    @Mutable
    @Accessor("replaceableBlocks")
    void setReplaceableBlocks(Set<Block> blocks);
}
