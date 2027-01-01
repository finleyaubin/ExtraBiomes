package net.winepicfin.extrabiomes.fabric.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.winepicfin.extrabiomes.ExtraBiomes;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Dev tool, not a real test: grows examples of trees and other features with the real generators and saves
// them as .nbt for the wiki to render. No-op unless EXTRABIOMES_EXAMPLES_OUT is set (see docs/wiki/README.md).
public class TreeExampleGameTests {
    private static final int EXAMPLES_PER_TREE = 3;
    private static final List<String> TREES = List.of(
            "charred", "larch", "tall_larch", "young_larch", "young_spruce", "mystic", "mystic_large");
    private static final List<String> MUSHROOMS = List.of(
            "huge_black_mushroom", "huge_blue_mushroom", "huge_brown_mushroom1", "huge_cyan_mushroom",
            "huge_glow_mushroom", "huge_green_mushroom", "huge_orange_mushroom", "huge_purple_mushroom",
            "huge_red_mushroom1", "huge_white_mushroom", "huge_yellow_mushroom",
            "vanilla_huge_brown_mushroom", "vanilla_huge_red_mushroom");

    // Room for the largest canopy plus its branches.
    private static final int RADIUS = 24;
    private static final int HEIGHT = 64;
    private static final int HEIGHT_ABOVE_TEST = 100;

    @GameTest(structure = ExtraBiomes.MOD_ID + ":empty")
    public void growExamples(GameTestHelper helper) {
        String out = System.getenv("EXTRABIOMES_EXAMPLES_OUT");
        if (out != null) {
            Path dir = Path.of(out);
            TREES.forEach(id -> {
                for (int n = 1; n <= EXAMPLES_PER_TREE; n++) grow(helper, id, n, dir.resolve(id + "-" + n + ".nbt"));
            });
            MUSHROOMS.forEach(id -> grow(helper, id, 1, dir.resolve(id + ".nbt")));
            List<String> failures = new FeatureExampleScenes(helper.getLevel(), dir).growAll();
            if (!failures.isEmpty()) throw new IllegalStateException("Scenes that failed:\n" + String.join("\n", failures));
        }
        helper.succeed();
    }

    private static void grow(GameTestHelper helper, String id, long seed, Path file) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(BlockPos.ZERO).above(HEIGHT_ABOVE_TEST);
        BlockPos min = origin.offset(-RADIUS, 0, -RADIUS);
        BlockPos max = origin.offset(RADIUS, HEIGHT, RADIUS);
        for (BlockPos pos : BlockPos.betweenClosed(min.below(), max)) {
            var state = pos.getY() < origin.getY() ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.AIR.defaultBlockState();
            level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }

        Feature feature = level.registryAccess().lookupOrThrow(Registries.FEATURE).getValueOrThrow(
                ResourceKey.create(Registries.FEATURE, Identifier.fromNamespaceAndPath(ExtraBiomes.MOD_ID, id)));
        if (!feature.place(level, level.getChunkSource().getGenerator(), RandomSource.create(seed), origin)) {
            throw new IllegalStateException(id + " did not generate with seed " + seed);
        }

        BlockPos low = null, high = null;
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (level.getBlockState(pos).isAir()) continue;
            low = low == null ? pos.immutable() : BlockPos.min(low, pos);
            high = high == null ? pos.immutable() : BlockPos.max(high, pos);
        }
        if (low == null) throw new IllegalStateException(id + " placed no blocks with seed " + seed);

        Vec3i size = high.subtract(low).offset(1, 1, 1);
        StructureTemplate template = StructureTemplate.createFromWorld(level, low, size, "", false, List.of());
        try {
            Files.createDirectories(file.getParent());
            NbtIo.writeCompressed(template.save(new CompoundTag()), file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
