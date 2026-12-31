package net.winepicfin.extrabiomes.worldgen.features.brycepillars;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BrycePillarsBandSeedTest {
    @Test
    void bandSeedDependsOnlyOnWorldSeedAndBlockNames() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        BrycePillarsConfiguration config = new BrycePillarsConfiguration(
                Blocks.TERRACOTTA.defaultBlockState(), List.of(Blocks.TUFF.defaultBlockState()));

        long expected = 42L ^ "Block{minecraft:terracotta}[Block{minecraft:tuff}]".hashCode();

        assertEquals(expected, BrycePillarsFeature.bandSeed(42L, config));
    }
}
