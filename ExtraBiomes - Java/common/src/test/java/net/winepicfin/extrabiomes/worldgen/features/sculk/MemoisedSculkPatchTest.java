package net.winepicfin.extrabiomes.worldgen.features.sculk;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.data.worldgen.features.CaveFeatures;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MemoisedSculkPatchTest {
    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void everyWayOfWritingABlockIsSeenByTheNextRead() {
        BlockPos pos = new BlockPos(3, -20, 40);
        BlockState sculk = Blocks.SCULK.defaultBlockState();
        List<BiConsumer<WorldGenLevel, BlockPos>> writes = List.of(
                (level, at) -> level.setBlock(at, sculk, 2),
                (level, at) -> level.setBlock(at, sculk, 2, 512),
                (level, at) -> level.removeBlock(at, false),
                (level, at) -> level.destroyBlock(at, false),
                (level, at) -> level.destroyBlock(at, false, null),
                (level, at) -> level.destroyBlock(at, false, null, 512));
        for (BiConsumer<WorldGenLevel, BlockPos> write : writes) {
            Map<BlockPos, BlockState> blocks = new HashMap<>(Map.of(pos, Blocks.STONE.defaultBlockState()));
            WorldGenLevel memo = new BlockStateMemoLevel(level(blocks));
            memo.getBlockState(pos);

            write.accept(memo, pos);

            assertEquals(blocks.get(pos), memo.getBlockState(pos));
        }
    }

    @Test
    void positionsSharingASlotDoNotReadEachOther() {
        BlockPos pos = new BlockPos(1, 2, 3);
        Map<BlockPos, BlockState> blocks = Map.of(pos, Blocks.STONE.defaultBlockState(),
                pos.offset(16, 0, 0), Blocks.DIRT.defaultBlockState());
        WorldGenLevel memo = new BlockStateMemoLevel(level(blocks));

        blocks.forEach((at, state) -> assertEquals(state, memo.getBlockState(at)));
        blocks.forEach((at, state) -> assertEquals(state, memo.getBlockState(at)));
    }

    // The override replaces a vanilla feature, so a version bump that changes vanilla's numbers must fail here.
    @Test
    void overrideMatchesVanillaApartFromTheFeatureType() throws IOException {
        JsonElement vanilla = ConfiguredFeature.DIRECT_CODEC
                .encodeStart(JsonOps.INSTANCE, CaveFeatures.SCULK_PATCH_DEEP_DARK.value())
                .result().orElseThrow();
        try (InputStream in = getClass().getClassLoader()
                .getResourceAsStream("data/minecraft/worldgen/configured_feature/sculk_patch_deep_dark.json")) {
            String ours = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            assertEquals(vanilla, JsonParser.parseString(ours.replace("extrabiomes:memoised_sculk_patch", "minecraft:sculk_patch")));
        }
    }

    private static WorldGenLevel level(Map<BlockPos, BlockState> blocks) {
        InvocationHandler handler = (proxy, method, args) -> switch (method.getName()) {
            case "getBlockState" -> blocks.get((BlockPos) args[0]);
            case "setBlock" -> {
                blocks.put((BlockPos) args[0], (BlockState) args[1]);
                yield true;
            }
            case "removeBlock", "destroyBlock" -> {
                blocks.put((BlockPos) args[0], Blocks.AIR.defaultBlockState());
                yield true;
            }
            default -> throw new UnsupportedOperationException(method.getName());
        };
        return (WorldGenLevel) Proxy.newProxyInstance(WorldGenLevel.class.getClassLoader(),
                new Class<?>[]{WorldGenLevel.class}, handler);
    }
}
