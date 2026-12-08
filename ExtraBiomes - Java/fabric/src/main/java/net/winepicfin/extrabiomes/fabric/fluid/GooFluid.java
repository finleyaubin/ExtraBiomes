package net.winepicfin.extrabiomes.fabric.fluid;

import net.fabricmc.fabric.api.block.v1.fluid.FabricFluid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.block.ModBlocks;

// Tuning mirrors neoforge's goo fluid. Vanilla only treats minecraft:water itself as water, so the
// water-like physics are opted into here and in data/minecraft/tags/fluid.
public class GooFluid extends FlowingFluid {
    public static final Identifier STILL_TEXTURE = Identifier.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "misc/goo_still");
    public static final Identifier FLOWING_TEXTURE = Identifier.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "misc/goo_flow");
    public static final Identifier OVERLAY_TEXTURE = Identifier.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "misc/goo");

    public GooFluid() {
        super(Fluid.Properties.of()
                // Not ModItems.BUCKET_OF_GOO: fluids register before items.
                .bucketItem(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "bucket_of_goo")))
                .soundEvent(SoundEvents.BUCKET_FILL)
                .dripParticle(ParticleTypes.DRIPPING_HONEY)
                .explosionResistance(100.0F)
                .drag(0.8F)
                .fogType(FogType.WATER)
                .useCameraPositionForFogDetection()
                .pathfindable()
                .allowSprintingIn()
                .itemEntityMovementMultiplier(0.99));
    }

    @Override
    public boolean handleEntityTravelInFluid(LivingEntity entity, Vec3 input, double baseGravity, boolean isFalling, double oldY) {
        FabricFluid.travelLikeInWater(entity, this, input, baseGravity, isFalling, oldY);
        return true;
    }

    @Override
    public double getFlowScale(Level level) {
        return 0.014;
    }

    @Override
    protected void entityInside(Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier) {
        effectApplier.apply(InsideBlockEffectType.EXTINGUISH);
    }

    @Override
    protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, FluidState other, Direction direction) {
        return false;
    }

    @Override
    public int getTickDelay(LevelReader level) {
        return 20;
    }

    @Override
    protected int getSlopeFindDistance(LevelReader level) {
        return 1;
    }

    @Override
    protected int getDropOff(LevelReader level) {
        return 5;
    }

    @Override
    protected boolean canConvertToSource(ServerLevel level) {
        return false;
    }

    @Override
    protected BlockState createLegacyBlock(FluidState state) {
        return ModBlocks.GOO.get().defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
    }
}
