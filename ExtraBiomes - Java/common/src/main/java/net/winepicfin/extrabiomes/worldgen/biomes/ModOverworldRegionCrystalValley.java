package net.winepicfin.extrabiomes.worldgen.biomes;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.ParameterUtils;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

// A Region of its own: editing an existing Region's boxes moves that Region's other biomes around.
public class ModOverworldRegionCrystalValley extends Region {
    // Rivers run where weirdness is near 0 (within 0.05); the rest of this band is the ground on either side of them.
    private static final Climate.Parameter RIVER_BANKS = Climate.Parameter.span(-0.4F, 0.4F);

    public ModOverworldRegionCrystalValley(ResourceLocation name, int weight) {
        super(name, RegionType.OVERWORLD, weight);
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        List<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> points = new ArrayList<>();

        new ParameterUtils.ParameterPointListBuilder()
                .temperature(ParameterUtils.Temperature.span(ParameterUtils.Temperature.COOL, ParameterUtils.Temperature.WARM))
                .humidity(ParameterUtils.Humidity.span(ParameterUtils.Humidity.NEUTRAL, ParameterUtils.Humidity.HUMID))
                .continentalness(ParameterUtils.Continentalness.span(ParameterUtils.Continentalness.NEAR_INLAND, ParameterUtils.Continentalness.FAR_INLAND))
                .erosion(ParameterUtils.Erosion.span(ParameterUtils.Erosion.EROSION_2, ParameterUtils.Erosion.EROSION_5))
                .depth(ParameterUtils.Depth.FULL_RANGE)
                .weirdness(RIVER_BANKS)
                .build().forEach(point -> points.add(Pair.of(point, ModBiomes.CRYSTAL_VALLEY)));

        // VanillaParameterOverlayBuilder would let the biome spill far from its rivers, so vanilla fills the rest directly.
        Climate.Parameter everywhere = Climate.Parameter.span(-2F, 2F);
        points.add(Pair.of(new Climate.ParameterPoint(everywhere, everywhere, everywhere, everywhere, everywhere, everywhere, 0L),
                DEFERRED_PLACEHOLDER));

        ModOverworldRegion.mapRiversAndPriorities(points, mapper);
    }
}
