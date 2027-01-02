package net.winepicfin.extrabiomes.worldgen.features.crystalvalley;

import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** A six-sided crystal leaning along {@code axis}; {@code length} is measured from {@code base}, and it is rooted below that. */
record CrystalShard(Vec3 base, Vec3 axis, double length, double radius) {
    private static final double TAPER_START = 0.6;
    // Must exceed sqrt(3)/2, or a leaning tip breaks up into blocks that only touch at their corners.
    private static final double MIN_RADIUS = 0.9;
    private static final double HALF_SQRT_3 = Math.sqrt(3) / 2;

    @FunctionalInterface
    interface CellVisitor {
        void visit(BlockPos pos, int face, double depthBelowFace, double heightFraction);
    }

    static CrystalShard leaning(Vec3 base, double azimuth, double lean, double length, double radius) {
        Vec3 axis = new Vec3(Math.sin(lean) * Math.cos(azimuth), Math.cos(lean), Math.sin(lean) * Math.sin(azimuth));
        return new CrystalShard(base, axis, length, radius);
    }

    void forEachCell(CellVisitor visitor) {
        Vec3 root = base.subtract(axis.scale(CrystalValleyGround.ROOT_DEPTH));
        Vec3 tip = base.add(axis.scale(length));
        double margin = Math.max(radius, MIN_RADIUS) / HALF_SQRT_3;
        BlockPos low = BlockPos.containing(Math.min(root.x, tip.x) - margin, root.y - margin, Math.min(root.z, tip.z) - margin);
        BlockPos high = BlockPos.containing(Math.max(root.x, tip.x) + margin, tip.y + margin, Math.max(root.z, tip.z) + margin);
        Vec3 side = axis.cross(new Vec3(1, 0, 0)).normalize();
        Vec3 front = axis.cross(side);
        for (BlockPos pos : BlockPos.betweenClosed(low, high)) {
            visitIfInside(pos, side, front, visitor);
        }
    }

    private void visitIfInside(BlockPos pos, Vec3 side, Vec3 front, CellVisitor visitor) {
        Vec3 offset = Vec3.atCenterOf(pos).subtract(base);
        double along = offset.dot(axis);
        if (along < -CrystalValleyGround.ROOT_DEPTH) {
            return;
        }
        double u = offset.dot(side);
        double v = offset.dot(front);
        double[] faceDistances = {Math.abs(u), Math.abs(u / 2 + v * HALF_SQRT_3), Math.abs(u / 2 - v * HALF_SQRT_3)};

        int face = 0;
        for (int i = 1; i < faceDistances.length; i++) {
            if (faceDistances[i] > faceDistances[face]) {
                face = i;
            }
        }
        double radiusHere = radiusAt(along);
        double distance = radiusHere > MIN_RADIUS ? faceDistances[face] : Math.hypot(Math.hypot(u, v), Math.max(0, along - length));
        double depthBelowFace = radiusHere - distance;
        if (depthBelowFace >= 0) {
            visitor.visit(pos, face, depthBelowFace, along / length);
        }
    }

    private double radiusAt(double along) {
        double taper = Mth.clamp((along / length - TAPER_START) / (1 - TAPER_START), 0.0, 1.0);
        return Math.max(MIN_RADIUS, radius * (1 - taper));
    }
}
