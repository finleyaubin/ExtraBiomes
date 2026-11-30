package net.winepicfin.extrabiomes.worldgen.features.future;

import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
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
            assertTrue(parts.containsValue(CircuitPlan.Part.HOUSING), "seed " + seed);
            assertTrue(parts.containsValue(CircuitPlan.Part.CORE), "seed " + seed);
            assertTrue(parts.containsValue(CircuitPlan.Part.PIN), "seed " + seed);
        }
    }

    @Test
    void everyPinLeadsOutFromAHousingRow() {
        for (int seed = 0; seed < SEEDS; seed++) {
            CircuitPlan plan = CircuitPlan.plan(RandomSource.create(seed));
            for (Map.Entry<CircuitPlan.Cell, CircuitPlan.Part> entry : plan.parts().entrySet()) {
                if (entry.getValue() != CircuitPlan.Part.PIN) continue;
                CircuitPlan.Part behind = plan.parts().get(entry.getKey().step(plan.pinHeading(entry.getKey()).getOpposite()));
                assertTrue(behind == CircuitPlan.Part.HOUSING, "seed " + seed + " pin at " + entry.getKey());
            }
        }
    }

    @Test
    void everyTraceRunsUnbrokenAndUnbranched() {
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

    @Test
    void tracesLeaveStraightFromThePinAndNeverDoubleBack() {
        for (int seed = 0; seed < SEEDS; seed++) {
            CircuitPlan plan = CircuitPlan.plan(RandomSource.create(seed));
            for (Map.Entry<CircuitPlan.Cell, CircuitPlan.Part> entry : plan.parts().entrySet()) {
                if (entry.getValue() != CircuitPlan.Part.PIN) continue;
                assertTraceRunsOutward(plan, entry.getKey(), "seed " + seed + " trace from " + entry.getKey());
            }
        }
    }

    @Test
    void neighbouringChipsAreWiredPinToPin() {
        for (int seed = 0; seed < SEEDS; seed++) {
            CircuitPlan plan = CircuitPlan.plan(RandomSource.create(seed));
            int pinsPerSide = (int) plan.chips().getFirst().stream().filter(cell -> plan.parts().get(cell) == CircuitPlan.Part.PIN).count() / 2;
            String context = "seed " + seed;
            long wiredPins = plan.parts().keySet().stream()
                    .filter(cell -> plan.parts().get(cell) == CircuitPlan.Part.PIN)
                    // A loose trace ends in a pad; a wired one is copper trace right up to the other chip's pin.
                    .filter(pin -> plan.parts().get(assertTraceRunsOutward(plan, pin, context)) == CircuitPlan.Part.TRACE)
                    .count();
            assertTrue(plan.chips().size() >= 2, "seed " + seed);
            assertEquals(2L * (plan.chips().size() - 1) * pinsPerSide, wiredPins, "seed " + seed);
        }
    }

    private static CircuitPlan.Cell assertTraceRunsOutward(CircuitPlan plan, CircuitPlan.Cell pin, String context) {
        Direction outward = plan.pinHeading(pin);
        CircuitPlan.Cell previous = pin;
        CircuitPlan.Cell current = pin.step(outward);
        while (isTraceOrPad(plan.parts().get(current))) {
            CircuitPlan.Cell next = null;
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                CircuitPlan.Cell neighbour = current.step(direction);
                if (neighbour.equals(previous) || !isTraceOrPad(plan.parts().get(neighbour))) continue;
                assertNotEquals(outward.getOpposite(), direction, context);
                next = neighbour;
            }
            if (next == null) return current;
            previous = current;
            current = next;
        }
        return previous;
    }

    private static boolean isTraceOrPad(CircuitPlan.Part part) {
        return part != null && !part.isPartOfChip();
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
