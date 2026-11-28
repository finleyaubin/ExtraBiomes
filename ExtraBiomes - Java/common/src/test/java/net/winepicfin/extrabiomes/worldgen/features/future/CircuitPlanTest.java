package net.winepicfin.extrabiomes.worldgen.features.future;

import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CircuitPlanTest {
    private static final int SEEDS = 500;

    private static Map<CircuitPlan.Cell, CircuitPlan.Part> parts(int seed) {
        return CircuitPlan.plan(RandomSource.create(seed)).parts();
    }

    @Test
    void neverStraysOutsideTheWriteWindow() {
        for (int seed = 0; seed < SEEDS; seed++) {
            for (CircuitPlan.Cell cell : parts(seed).keySet()) {
                assertTrue(Math.abs(cell.dx()) <= CircuitPlan.WINDOW_REACH && Math.abs(cell.dz()) <= CircuitPlan.WINDOW_REACH, "seed " + seed + " " + cell);
            }
        }
    }

    @Test
    void alwaysHasAChipWithPins() {
        for (int seed = 0; seed < SEEDS; seed++) {
            Map<CircuitPlan.Cell, CircuitPlan.Part> parts = parts(seed);
            assertTrue(parts.containsValue(CircuitPlan.Part.CHIP), "seed " + seed);
            assertTrue(parts.containsValue(CircuitPlan.Part.PIN), "seed " + seed);
        }
    }

    @Test
    void everyTraceRunsFromAPinToAPad() {
        for (int seed = 0; seed < SEEDS; seed++) {
            Map<CircuitPlan.Cell, CircuitPlan.Part> parts = parts(seed);
            for (Map.Entry<CircuitPlan.Cell, CircuitPlan.Part> entry : parts.entrySet()) {
                if (entry.getValue() != CircuitPlan.Part.PAD) continue;
                assertTrue(neighbourCount(parts, entry.getKey()) >= 1, "seed " + seed + " pad stranded at " + entry.getKey());
            }
            for (Map.Entry<CircuitPlan.Cell, CircuitPlan.Part> entry : parts.entrySet()) {
                if (entry.getValue() != CircuitPlan.Part.TRACE) continue;
                assertTrue(neighbourCount(parts, entry.getKey()) == 2, "seed " + seed + " trace dead-ends or branches at " + entry.getKey());
            }
        }
    }

    private static int neighbourCount(Map<CircuitPlan.Cell, CircuitPlan.Part> parts, CircuitPlan.Cell cell) {
        int count = 0;
        for (int[] step : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            CircuitPlan.Part neighbour = parts.get(new CircuitPlan.Cell(cell.dx() + step[0], cell.dz() + step[1]));
            if (neighbour == CircuitPlan.Part.TRACE || neighbour == CircuitPlan.Part.PAD || neighbour == CircuitPlan.Part.PIN) count++;
        }
        return count;
    }
}
