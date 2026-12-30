package net.winepicfin.extrabiomes.platform.fabric;

import com.mojang.serialization.Codec;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.fabricmc.fabric.api.client.itemgroup.FabricItemGroupBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.FlowingFluid;
import net.winepicfin.extrabiomes.fabric.fluid.ModFluids;
import net.winepicfin.extrabiomes.fabric.mixin.TreeDecoratorTypeAccessor;
import net.winepicfin.extrabiomes.fabric.mixin.TrunkPlacerTypeAccessor;
import net.winepicfin.extrabiomes.fabric.mixin.FoliagePlacerTypeAccessor;
import net.winepicfin.extrabiomes.fabric.mixin.WoodTypeAccessor;
import net.winepicfin.extrabiomes.item.custom.ExtraBiomesSpawnEggItem;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

// Fabric's counterpart to forge/.../platform/forge/ExtraBiomesExpectPlatformImpl.java. Unlike
// Forge, plain vanilla Minecraft (Fabric's compile target) never patches WoodType.register,
// TreeDecoratorType/TrunkPlacerType, or LiquidBlock/BucketItem to widen/add anything - they're
// already public/directly constructible, so most of these are simpler here than on Forge. Only
// the log/stick-pile block and the fluid need genuinely different (not just simpler) Fabric-side
// types - see fabric/.../fluid/GooFluid.java and this module's ModVanillaCompat-equivalent (task:
// axe stripping/flammability) for why.
public class ExtraBiomesExpectPlatformImpl {
    public static Block createLogBlock(BlockBehaviour.Properties properties) {
        return new RotatedPillarBlock(properties);
    }

    public static Block createStickPileBlock(BlockBehaviour.Properties properties) {
        return new RotatedPillarBlock(properties);
    }

    public static WoodType registerWoodType(WoodType woodType) {
        return WoodTypeAccessor.invokeRegister(woodType);
    }

    public static <P extends TreeDecorator> TreeDecoratorType<P> createTreeDecoratorType(Codec<P> codec) {
        return TreeDecoratorTypeAccessor.invokeNew(codec);
    }

    public static <P extends TrunkPlacer> TrunkPlacerType<P> createTrunkPlacerType(Codec<P> codec) {
        return TrunkPlacerTypeAccessor.invokeNew(codec);
    }

    public static <P extends FoliagePlacer> FoliagePlacerType<P> createFoliagePlacerType(Codec<P> codec) {
        return FoliagePlacerTypeAccessor.invokeNew(codec);
    }

    public static LiquidBlock createGooLiquidBlock(BlockBehaviour.Properties properties) {
        return new LiquidBlock((FlowingFluid) ModFluids.SOURCE_GOO.get(), properties);
    }

    public static Item createBucketOfGooItem(Item.Properties properties) {
        return new BucketItem(ModFluids.SOURCE_GOO.get(), properties);
    }

    public static Item createFrogHelmetItem(ArmorMaterial material, EquipmentSlot slot, Item.Properties properties) {
        return new net.winepicfin.extrabiomes.fabric.item.custom.FrogHelmetItem(material, slot, properties);
    }

    // Fabric has no Forge-style automatic pick-block fallback, so unlike the Forge counterpart this
    // stays on the common module's own ExtraBiomesSpawnEggItem - see MobPickResultMixin for how its
    // ALL/byType() lookup gets consulted at pick-block time.
    public static Item createSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> typeSupplier, int backgroundColor, int highlightColor, Item.Properties properties) {
        return new ExtraBiomesSpawnEggItem(typeSupplier, backgroundColor, highlightColor, properties);
    }

    public static CreativeModeTab createCreativeModeTab(ResourceLocation id, Supplier<ItemStack> icon, Consumer<List<ItemStack>> contents) {
        return FabricItemGroupBuilder.create(id).icon(icon).appendItems(contents::accept).build();
    }

    // 2026-12-30: Create compat is not built for 1.19.2.
    public static boolean isCreateLoaded() {
        return false;
    }

    public static void applyWindmillCreateCompat(WorldGenLevel level, BoundingBox box) {
    }

    public static net.minecraft.core.Holder<? extends net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> fireGrowFeatureEvent(
            net.minecraft.world.level.LevelAccessor level, net.minecraft.util.RandomSource random, net.minecraft.core.BlockPos pos,
            net.minecraft.core.Holder<? extends net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> feature) {
        return feature;
    }
}
