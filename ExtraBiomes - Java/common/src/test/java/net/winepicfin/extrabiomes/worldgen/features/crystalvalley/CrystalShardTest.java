package net.winepicfin.extrabiomes.worldgen.features.crystalvalley;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CrystalShardTest {
    private static final int GROUND_Y = 64;

    @Test
    void nothingAboveGroundIsDetachedFromTheRoot() {
        RandomSource random = RandomSource.create(35);
        for (int i = 0; i < 2000; i++) {
            CrystalShard shard = CrystalShard.leaning(new Vec3(0.5, GROUND_Y, 0.5), random.nextDouble() * Mth.TWO_PI,
                    Math.toRadians(random.nextDouble() * 42), Mth.nextDouble(random, 1, 22), Mth.nextDouble(random, 0.45, 2.8));
            Set<BlockPos> cells = new HashSet<>();
            shard.forEachCell((pos, face, depth, height) -> cells.add(pos.immutable()));
            cells.removeAll(attachedTo(BlockPos.containing(shard.base()), cells));
            assertEquals(Set.of(), cells.stream().filter(pos -> pos.getY() >= GROUND_Y).collect(Collectors.toSet()), shard.toString());
        }
    }

    private static Set<BlockPos> attachedTo(BlockPos start, Set<BlockPos> cells) {
        Set<BlockPos> attached = new HashSet<>(Set.of(start));
        Deque<BlockPos> open = new ArrayDeque<>(attached);
        while (!open.isEmpty()) {
            BlockPos pos = open.pop();
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (cells.contains(next) && attached.add(next)) {
                    open.push(next);
                }
            }
        }
        return attached;
    }
}
