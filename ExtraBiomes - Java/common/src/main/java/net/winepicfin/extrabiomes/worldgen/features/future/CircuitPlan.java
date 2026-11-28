package net.winepicfin.extrabiomes.worldgen.features.future;

import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Flat layout of one circuit-board motif: a chip with pins down its long sides, and copper traces
 * that leave from the pins, turn at right angles and end in a pad. Keys are (dx, dz) offsets from
 * the feature origin.
 */
public final class CircuitPlan {
    public enum Part { CHIP, PIN, TRACE, PAD }

    // Features may only write into the 3x3 chunks around their own, so stay within one chunk of the origin.
    public static final int WINDOW_REACH = 15;

    private static final int MIN_CHIP_HALF_LENGTH = 1;
    private static final int MAX_CHIP_HALF_LENGTH = 2;
    private static final int CHIP_WIDTH = 2;
    private static final float TRACE_FROM_PIN_CHANCE = 0.75F;
    private static final int MIN_TRACE_LENGTH = 6;
    private static final int MAX_TRACE_LENGTH = 18;
    private static final int MIN_SEGMENT_LENGTH = 2;
    private static final int MAX_SEGMENT_LENGTH = 6;

    private final Map<Cell, Part> parts = new LinkedHashMap<>();

    public record Cell(int dx, int dz) {
        Cell step(Direction direction) {
            return new Cell(dx + direction.getStepX(), dz + direction.getStepZ());
        }

        boolean isInsideWindow() {
            return Math.abs(dx) <= WINDOW_REACH && Math.abs(dz) <= WINDOW_REACH;
        }
    }

    private CircuitPlan() {
    }

    public static CircuitPlan plan(RandomSource random) {
        CircuitPlan plan = new CircuitPlan();
        Direction along = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
        Direction outward = along.getClockWise();
        int halfLength = Mth.nextInt(random, MIN_CHIP_HALF_LENGTH, MAX_CHIP_HALF_LENGTH);

        plan.layChip(along, outward, halfLength);
        Map<Cell, Direction> pinHeadings = new LinkedHashMap<>();
        for (int a = -halfLength; a <= halfLength; a += 2) {
            Cell spine = offset(new Cell(0, 0), along, a);
            pinHeadings.put(offset(spine, outward, CHIP_WIDTH), outward);
            pinHeadings.put(offset(spine, outward.getOpposite(), 1), outward.getOpposite());
        }
        // Every pin is laid before any trace so a trace can't wander over a pin that hasn't been placed yet.
        pinHeadings.keySet().forEach(pin -> plan.parts.put(pin, Part.PIN));
        pinHeadings.forEach((pin, heading) -> plan.layTrace(random, pin, heading));
        return plan;
    }

    public Map<Cell, Part> parts() {
        return Collections.unmodifiableMap(parts);
    }

    private void layChip(Direction along, Direction outward, int halfLength) {
        for (int a = -halfLength; a <= halfLength; a++) {
            for (int w = 0; w < CHIP_WIDTH; w++) {
                parts.put(offset(offset(new Cell(0, 0), along, a), outward, w), Part.CHIP);
            }
        }
    }

    private void layTrace(RandomSource random, Cell pin, Direction heading) {
        if (random.nextFloat() >= TRACE_FROM_PIN_CHANCE) return;

        Cell current = pin.step(heading);
        Cell lastLaid = null;
        int remaining = Mth.nextInt(random, MIN_TRACE_LENGTH, MAX_TRACE_LENGTH);
        int untilTurn = Mth.nextInt(random, MIN_SEGMENT_LENGTH, MAX_SEGMENT_LENGTH);

        while (remaining-- > 0 && current.isInsideWindow() && !parts.containsKey(current) && !touchesOtherWork(current, heading)) {
            parts.put(current, Part.TRACE);
            lastLaid = current;
            if (--untilTurn == 0) {
                heading = random.nextBoolean() ? heading.getClockWise() : heading.getCounterClockWise();
                untilTurn = Mth.nextInt(random, MIN_SEGMENT_LENGTH, MAX_SEGMENT_LENGTH);
            }
            current = current.step(heading);
        }
        if (lastLaid != null) parts.put(lastLaid, Part.PAD);
    }

    // Traces keep a one-block gap from everything else so they read as separate lines, not a smeared band.
    private boolean touchesOtherWork(Cell candidate, Direction heading) {
        for (Direction side : new Direction[]{heading.getClockWise(), heading.getCounterClockWise(), heading}) {
            Cell neighbour = candidate.step(side);
            if (parts.containsKey(neighbour)) return true;
        }
        return false;
    }

    private static Cell offset(Cell cell, Direction direction, int distance) {
        return new Cell(cell.dx() + direction.getStepX() * distance, cell.dz() + direction.getStepZ() * distance);
    }
}
