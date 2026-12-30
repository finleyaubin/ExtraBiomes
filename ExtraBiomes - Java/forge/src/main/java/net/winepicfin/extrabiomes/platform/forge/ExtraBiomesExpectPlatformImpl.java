package net.winepicfin.extrabiomes.platform.forge;

import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import com.mojang.serialization.Codec;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import java.util.Random;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.level.SaplingGrowTreeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.winepicfin.extrabiomes.forge.block.custom.ModLogs;
import net.winepicfin.extrabiomes.forge.block.custom.StickPileBlock;
import net.winepicfin.extrabiomes.forge.fluid.ModFluids;
import net.winepicfin.extrabiomes.forge.item.custom.FrogHelmetItem;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ExtraBiomesExpectPlatformImpl {
    public static Block createLogBlock(BlockBehaviour.Properties properties) {
        return new ModLogs(properties);
    }

    public static Block createStickPileBlock(BlockBehaviour.Properties properties) {
        return new StickPileBlock(properties);
    }

    public static WoodType registerWoodType(WoodType woodType) {
        return WoodType.register(woodType);
    }

    public static <P extends TreeDecorator> TreeDecoratorType<P> createTreeDecoratorType(Codec<P> codec) {
        return new TreeDecoratorType<>(codec);
    }

    public static <P extends TrunkPlacer> TrunkPlacerType<P> createTrunkPlacerType(Codec<P> codec) {
        return new TrunkPlacerType<>(codec);
    }

    public static <P extends FoliagePlacer> FoliagePlacerType<P> createFoliagePlacerType(Codec<P> codec) {
        return new FoliagePlacerType<>(codec);
    }

    public static LiquidBlock createGooLiquidBlock(BlockBehaviour.Properties properties) {
        return new LiquidBlock(ModFluids.SOURCE_GOO, properties);
    }

    public static Item createBucketOfGooItem(Item.Properties properties) {
        return new BucketItem(ModFluids.SOURCE_GOO, properties);
    }

    public static Item createFrogHelmetItem(ArmorMaterial material, EquipmentSlot slot, Item.Properties properties) {
        return new FrogHelmetItem(material, slot, properties);
    }

    // ForgeSpawnEggItem is Forge's own purpose-built replacement for exactly this Supplier-based
    // registration pattern - unlike the common module's ExtraBiomesSpawnEggItem, it registers itself
    // into ForgeSpawnEggItem's own type->egg lookup at FMLCommonSetupEvent, which is what
    // IForgeEntity#getPickedResult (the real pick-block entry point) falls back to whenever a mob's
    // vanilla getPickResult() misses. Fixes pick-block on every custom mob for free, no per-entity code.
    public static Item createSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> typeSupplier, int backgroundColor, int highlightColor, Item.Properties properties) {
        return new ForgeSpawnEggItem(typeSupplier, backgroundColor, highlightColor, properties);
    }

    public static NoiseGeneratorSettings getNoiseSettings(NoiseBasedChunkGenerator generator) {
        return generator.settings.value();
    }

    public static CreativeModeTab createCreativeModeTab(ResourceLocation id, Supplier<ItemStack> icon, Consumer<List<ItemStack>> contents) {
        return new CreativeModeTab(id.getNamespace() + "." + id.getPath()) {
            @Override
            public ItemStack makeIcon() {
                return icon.get();
            }

            @Override
            public void fillItemList(NonNullList<ItemStack> items) {
                contents.accept(items);
            }
        };
    }

    public static Holder<? extends ConfiguredFeature<?, ?>> fireGrowFeatureEvent(
            LevelAccessor level, Random random, BlockPos pos, Holder<? extends ConfiguredFeature<?, ?>> feature) {
        SaplingGrowTreeEvent event = ForgeEventFactory.blockGrowFeature(level, random, pos, feature);
        return event.getResult() == Event.Result.DENY ? null : event.getFeature();
    }

    // 2026-12-30: Create compat is not built for 1.19.2.
    public static boolean isCreateLoaded() {
        return false;
    }

    public static void applyWindmillCreateCompat(WorldGenLevel level, BoundingBox box) {
    }
}
