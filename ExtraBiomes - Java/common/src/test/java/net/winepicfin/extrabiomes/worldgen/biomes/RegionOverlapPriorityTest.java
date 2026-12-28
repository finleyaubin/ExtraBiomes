package net.winepicfin.extrabiomes.worldgen.biomes;

import com.mojang.datafixers.util.Pair;
import net.minecraft.SharedConstants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.winepicfin.extrabiomes.ExtraBiomes;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import terrablender.api.Region;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotEquals;

// Overlapping points of different biomes with equal offsets tie, which generates chunk-sized checkerboards.
// ModOverworldRegionFrozen is not covered: its vanilla Grove lookup needs access widening that plain JUnit lacks.
class RegionOverlapPriorityTest {
    @BeforeAll
    static void bootstrapMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void overlappingBiomesNeverTie() {
        ResourceLocation name = ResourceLocation.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "test");
        for (Region region : List.of(new ModOverworldRegion(name, 1), new ModOverworldRegionSecondary(name, 1),
                new ModOverworldRegionRare(name, 1), new ModOverworldRegionCrystalValley(name, 1))) {
            List<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> points = new ArrayList<>();
            region.addBiomes(null, points::add);
            for (int i = 0; i < points.size(); i++) {
                for (int j = i + 1; j < points.size(); j++) {
                    Climate.ParameterPoint a = points.get(i).getFirst();
                    Climate.ParameterPoint b = points.get(j).getFirst();
                    ResourceKey<Biome> first = points.get(i).getSecond();
                    ResourceKey<Biome> second = points.get(j).getSecond();
                    if (first != second && overlap(a, b)) {
                        assertNotEquals(a.offset(), b.offset(),
                                () -> region.getClass().getSimpleName() + ": " + first + " ties with " + second);
                    }
                }
            }
        }
    }

    private static boolean overlap(Climate.ParameterPoint a, Climate.ParameterPoint b) {
        return overlap(a.temperature(), b.temperature()) && overlap(a.humidity(), b.humidity())
                && overlap(a.continentalness(), b.continentalness()) && overlap(a.erosion(), b.erosion())
                && overlap(a.depth(), b.depth()) && overlap(a.weirdness(), b.weirdness());
    }

    private static boolean overlap(Climate.Parameter a, Climate.Parameter b) {
        return a.min() <= b.max() && b.min() <= a.max();
    }
}
