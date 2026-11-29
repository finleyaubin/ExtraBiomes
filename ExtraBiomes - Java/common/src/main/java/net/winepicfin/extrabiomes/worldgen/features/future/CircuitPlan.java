package net.winepicfin.extrabiomes.worldgen.features.future;

import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Flat layout of one circuit-board motif: a row of chips with pins down their long sides. Facing pins of
 * neighbouring chips are wired by a bundle of parallel copper traces; the outer pins grow loose traces that
 * end in a pad. Keys are (dx, dz) offsets from the feature origin.
 */
public final class CircuitPlan {
    public enum Part {
        HOUSING, CORE, PIN, TRACE, PAD;

        boolean isPartOfChip() {
            return this != TRACE && this != PAD;
        }
    }

    // Features may only write into the 3x3 chunks around their own, so stay within one chunk of the origin.
    public static final int WINDOW_REACH = 15;

    private static final int MIN_CHIP_HALF_LENGTH = 1;
    private static final int MAX_CHIP_HALF_LENGTH = 2;
    private static final int CHIP_WIDTH = 2;
    private static final int PIN_SPACING = 2;
    private static final int PIN_DEPTH = 1;
    private static final int MIN_CHIPS = 2;
    private static final int MAX_CHIPS = 3;
    private static final int MAX_CHIP_SHIFT = 4;
    private static final int BUNDLE_STRAIGHT_RUN = 2;
    // Long enough for each line of the widest bundle to bend in its own column, with a straight run at both ends.
    private static final int BUNDLE_LENGTH = 2 * BUNDLE_STRAIGHT_RUN + 2 * MAX_CHIP_HALF_LENGTH;
    private static final int CHIP_PITCH = PIN_DEPTH + CHIP_WIDTH + PIN_DEPTH + BUNDLE_LENGTH;
    private static final float TRACE_FROM_PIN_CHANCE = 0.75F;
    private static final int MIN_TRACE_LENGTH = 6;
    private static final int MAX_TRACE_LENGTH = 18;
    private static final int MIN_SEGMENT_LENGTH = 2;
    private static final int MAX_SEGMENT_LENGTH = 6;

    private final Map<Cell, Part> parts = new LinkedHashMap<>();
    private final Map<Cell, Direction> pinHeadings = new LinkedHashMap<>();
    private final List<List<Cell>> coreRows = new ArrayList<>();
    private final List<List<Cell>> chips = new ArrayList<>();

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
        int chipCount = Mth.nextInt(random, MIN_CHIPS, MAX_CHIPS);

        int rowLength = (chipCount - 1) * CHIP_PITCH + CHIP_WIDTH - 1;
        Cell chipCorner = offset(new Cell(0, 0), outward, -rowLength / 2);
        plan.layChip(chipCorner, along, outward, halfLength);
        for (int chip = 1; chip < chipCount; chip++) {
            int shift = Mth.nextInt(random, -MAX_CHIP_SHIFT, MAX_CHIP_SHIFT);
            plan.layBundle(chipCorner, along, outward, halfLength, shift);
            chipCorner = offset(offset(chipCorner, outward, CHIP_PITCH), along, shift);
            plan.layChip(chipCorner, along, outward, halfLength);
        }
        // Wired pins are already occupied straight ahead, so only the free ones grow a loose trace.
        plan.pinHeadings.forEach((pin, heading) -> plan.layTrace(random, pin, heading));
        return plan;
    }

    public Map<Cell, Part> parts() {
        return Collections.unmodifiableMap(parts);
    }

    /** The direction pointing from the chip out through this pin. */
    public Direction pinHeading(Cell pin) {
        return pinHeadings.get(pin);
    }

    /** Every chip's body and pin cells; each chip stands level on its own. */
    public List<List<Cell>> chips() {
        return Collections.unmodifiableList(chips);
    }

    /** The gaps between pin rows, each filled with its own block. */
    public List<List<Cell>> coreRows() {
        return Collections.unmodifiableList(coreRows);
    }

    private void layChip(Cell corner, Direction along, Direction outward, int halfLength) {
        List<Cell> chip = new ArrayList<>();
        for (int a = -halfLength; a <= halfLength; a++) {
            boolean hasPins = (a + halfLength) % PIN_SPACING == 0;
            List<Cell> row = new ArrayList<>();
            for (int w = 0; w < CHIP_WIDTH; w++) {
                row.add(offset(offset(corner, along, a), outward, w));
            }
            row.forEach(cell -> parts.put(cell, hasPins ? Part.HOUSING : Part.CORE));
            chip.addAll(row);
            if (hasPins) {
                chip.add(layPin(row.get(0), outward.getOpposite()));
                chip.add(layPin(row.get(row.size() - 1), outward));
            } else {
                coreRows.add(List.copyOf(row));
            }
        }
        chips.add(List.copyOf(chip));
    }

    private Cell layPin(Cell housing, Direction heading) {
        Cell pin = offset(housing, heading, PIN_DEPTH);
        parts.put(pin, Part.PIN);
        pinHeadings.put(pin, heading);
        return pin;
    }

    // The line furthest towards the shift bends first, so the bundle stays evenly spaced through the jog.
    private void layBundle(Cell chipCorner, Direction along, Direction outward, int halfLength, int shift) {
        Direction sideways = shift < 0 ? along.getOpposite() : along;
        int bend = BUNDLE_STRAIGHT_RUN;
        for (int lead = halfLength; lead >= -halfLength; lead -= PIN_SPACING) {
            Cell pin = offset(offset(chipCorner, outward, CHIP_WIDTH - 1 + PIN_DEPTH), sideways, lead);
            layBundleLine(pin, outward, sideways, Math.abs(shift), bend);
            bend += PIN_SPACING;
        }
    }

    private void layBundleLine(Cell pin, Direction outward, Direction sideways, int jog, int bend) {
        Cell current = pin;
        for (int step = 1; step <= BUNDLE_LENGTH; step++) {
            current = current.step(outward);
            parts.put(current, Part.TRACE);
            if (step != bend) continue;
            for (int sidestep = 0; sidestep < jog; sidestep++) {
                current = current.step(sideways);
                parts.put(current, Part.TRACE);
            }
        }
    }

    // A trace steps sideways and then resumes its outward run, so it never doubles back towards the chip.
    private void layTrace(RandomSource random, Cell pin, Direction outward) {
        if (random.nextFloat() >= TRACE_FROM_PIN_CHANCE) return;

        Cell current = pin;
        Direction heading = outward;
        int untilTurn = nextSegmentLength(random);

        for (int remaining = Mth.nextInt(random, MIN_TRACE_LENGTH, MAX_TRACE_LENGTH); remaining > 0; remaining--) {
            Direction planned = untilTurn > 0 ? heading : turn(random, heading, outward);
            // The first step has to leave straight out of the pin's connector.
            List<Direction> options = current.equals(pin) ? List.of(outward) : preferredHeadings(random, planned, outward);
            Optional<Direction> open = firstOpenHeading(current, heading, options);
            if (open.isEmpty()) break;

            if (open.get() != heading) {
                heading = open.get();
                untilTurn = nextSegmentLength(random);
            }
            current = current.step(heading);
            parts.put(current, Part.TRACE);
            untilTurn--;
        }
        if (!current.equals(pin)) parts.put(current, Part.PAD);
    }

    private static int nextSegmentLength(RandomSource random) {
        return Mth.nextInt(random, MIN_SEGMENT_LENGTH, MAX_SEGMENT_LENGTH);
    }

    private static Direction turn(RandomSource random, Direction heading, Direction outward) {
        return heading == outward ? randomSide(random, outward) : outward;
    }

    private static Direction randomSide(RandomSource random, Direction outward) {
        return random.nextBoolean() ? outward.getClockWise() : outward.getCounterClockWise();
    }

    private static List<Direction> preferredHeadings(RandomSource random, Direction planned, Direction outward) {
        Direction side = randomSide(random, outward);
        return List.of(planned, outward, side, side.getOpposite());
    }

    private Optional<Direction> firstOpenHeading(Cell from, Direction heading, List<Direction> options) {
        return options.stream()
                .filter(option -> option != heading.getOpposite() && isOpen(from.step(option), option))
                .findFirst();
    }

    private boolean isOpen(Cell candidate, Direction heading) {
        return candidate.isInsideWindow() && !parts.containsKey(candidate) && !touchesOtherWork(candidate, heading);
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
