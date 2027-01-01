package net.winepicfin.extrabiomes.worldgen.features.structurescatter;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.Fluids;

import javax.annotation.Nullable;
import java.util.function.Predicate;

// Runtime-only like PreserveBedrockProcessor: STRUCTURE_PROCESSOR is frozen before mod init, so getType() only has to return something non-throwing.
public final class OnlyReplaceAirProcessor extends StructureProcessor {
    public static final OnlyReplaceAirProcessor INSTANCE = new OnlyReplaceAirProcessor(BlockState::isAir);
    public static final OnlyReplaceAirProcessor ALSO_PLANTS = new OnlyReplaceAirProcessor(OnlyReplaceAirProcessor::isAirOrPlant);

    private final Predicate<BlockState> replaceable;

    private OnlyReplaceAirProcessor(Predicate<BlockState> replaceable) {
        this.replaceable = replaceable;
    }

    static boolean isAirOrPlant(BlockState state) {
        return state.canBeReplaced() || state.is(BlockTags.REPLACEABLE_BY_TREES) || isWildPlant(state.getBlock());
    }

    private static boolean isWildPlant(Block block) {
        boolean planted = block instanceof CropBlock || block instanceof StemBlock
                || block instanceof AttachedStemBlock || block instanceof SaplingBlock;
        return block instanceof BushBlock && !planted;
    }

    @Nullable
    @Override
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader level, BlockPos offset, BlockPos pos, StructureTemplate.StructureBlockInfo blockInfo, StructureTemplate.StructureBlockInfo relativeBlockInfo, StructurePlaceSettings settings) {
        BlockState existing = level.getBlockState(relativeBlockInfo.pos());
        if (!replaceable.test(existing) && !(existing.getBlock() instanceof LiquidBlock)) {
            return null;
        }
        BlockState state = relativeBlockInfo.state();
        if (existing.getFluidState().getType() == Fluids.WATER && state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            state = state.setValue(BlockStateProperties.WATERLOGGED, true);
        }
        return new StructureTemplate.StructureBlockInfo(relativeBlockInfo.pos(), state, relativeBlockInfo.nbt());
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return StructureProcessorType.NOP;
    }
}
