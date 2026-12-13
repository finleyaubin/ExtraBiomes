package net.winepicfin.extrabiomes.neoforge.fluid;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.WaterFluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

import java.util.function.Supplier;

public class GooFluid extends BaseFlowingFluid {
    private static final int SLOPE_FIND_DISTANCE = 1;
    private static final int LEVEL_DECREASE_PER_BLOCK = 5;

    public GooFluid(Fluid.Properties properties, Supplier<? extends LiquidBlock> block) {
        super(properties, block);
    }

    @Override
    protected int getSlopeFindDistance(LevelReader level) {
        return SLOPE_FIND_DISTANCE;
    }

    @Override
    protected int getDropOff(LevelReader level) {
        return LEVEL_DECREASE_PER_BLOCK;
    }

    // Fluids don't push entities unless they override this.
    @Override
    public double getFlowScale(Level level) {
        return WaterFluid.FLOW_SCALE;
    }
}
