package net.winepicfin.extrabiomes.worldgen.features.crystalvalley;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** One tall crystal with shorter ones leaning out around its foot. */
public class CrystalClusterFeature extends Feature<CrystalClusterFeature.Configuration> {

    public CrystalClusterFeature(Codec<Configuration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Configuration> context) {
        return context.config().place(context.level(), context.random(), context.origin());
    }

    public record Configuration(BlockState core, BlockState light, List<BlockState> faces, BlockState bud,
                                     int minLength, int maxLength, float radius,
                                     int minSideShards, int maxSideShards, int buds) implements FeatureConfiguration {


        // Longest crystal whose leaning side shards still stay inside the 16 blocks a feature may write past its chunk.
        private static final int MAX_LENGTH = 24;
        private static final double LIT_ABOVE = 0.5;
        private static final float GLOW_CHANCE = 0.15F;

        public static final Codec<Configuration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockState.CODEC.fieldOf("core").forGetter(Configuration::core),
                BlockState.CODEC.fieldOf("light").forGetter(Configuration::light),
                ExtraCodecs.nonEmptyList(BlockState.CODEC.listOf()).fieldOf("faces").forGetter(Configuration::faces),
                BlockState.CODEC.fieldOf("bud").forGetter(Configuration::bud),
                Codec.intRange(1, MAX_LENGTH).fieldOf("min_length").forGetter(Configuration::minLength),
                Codec.intRange(1, MAX_LENGTH).fieldOf("max_length").forGetter(Configuration::maxLength),
                Codec.floatRange(0.5F, 4.0F).fieldOf("radius").forGetter(Configuration::radius),
                Codec.intRange(0, 8).fieldOf("min_side_shards").forGetter(Configuration::minSideShards),
                Codec.intRange(0, 8).fieldOf("max_side_shards").forGetter(Configuration::maxSideShards),
                Codec.intRange(0, 32).fieldOf("buds").forGetter(Configuration::buds)
        ).apply(instance, Configuration::new));

        private boolean place(WorldGenLevel level, RandomSource random, BlockPos origin) {
            if (!CrystalValleyGround.canRootAt(level, origin, Mth.ceil(radius))) {
                return false;
            }
            for (CrystalShard shard : planShards(random, origin)) {
                grow(level, random, shard);
            }
            scatterBuds(level, random, origin);
            return true;
        }

        private void grow(WorldGenLevel level, RandomSource random, CrystalShard shard) {
            BlockPos.MutableBlockPos highest = BlockPos.containing(shard.base()).mutable();
            shard.forEachCell((pos, face, depthBelowFace, heightFraction) -> {
                if (CrystalValleyGround.canGrowInto(level, pos)) {
                    level.setBlock(pos, crystalAt(random, face, depthBelowFace, heightFraction), 2);
                    if (pos.getY() > highest.getY()) {
                        highest.set(pos);
                    }
                }
            });
            // A bud on top hides the blunt end a block-wide crystal would otherwise have.
            BlockPos tip = highest.above();
            if (level.getBlockState(tip).isAir() && faces.contains(level.getBlockState(highest))) {
                level.setBlock(tip, bud, 2);
            }
        }

        private List<CrystalShard> planShards(RandomSource random, BlockPos origin) {
            Vec3 foot = Vec3.atBottomCenterOf(origin);
            double length = Mth.nextInt(random, minLength, maxLength);
            List<CrystalShard> shards = new ArrayList<>();
            shards.add(CrystalShard.leaning(foot, random.nextDouble() * Mth.TWO_PI, Math.toRadians(random.nextDouble() * 14), length, radius));

            int sideShards = Mth.nextInt(random, minSideShards, maxSideShards);
            double firstAzimuth = random.nextDouble() * Mth.TWO_PI;
            for (int i = 0; i < sideShards; i++) {
                double azimuth = firstAzimuth + (i + random.nextDouble() * 0.5) * Mth.TWO_PI / sideShards;
                Vec3 sideFoot = foot.add(Math.cos(azimuth) * radius, 0, Math.sin(azimuth) * radius);
                double lean = Math.toRadians(Mth.nextDouble(random, 22, 42));
                double sideLength = length * Mth.nextDouble(random, 0.3, 0.6);
                shards.add(CrystalShard.leaning(sideFoot, azimuth, lean, sideLength, radius * Mth.nextDouble(random, 0.45, 0.7)));
            }
            return shards;
        }

        private BlockState crystalAt(RandomSource random, int face, double depthBelowFace, double heightFraction) {
            if (depthBelowFace < 1) {
                return faces.get(face % faces.size());
            }
            boolean glows = heightFraction > LIT_ABOVE && random.nextFloat() < GLOW_CHANCE;
            return glows ? light : core;
        }

        private void scatterBuds(WorldGenLevel level, RandomSource random, BlockPos origin) {
            int reach = Mth.ceil(radius) + 3;
            for (int i = 0; i < buds; i++) {
                BlockPos top = origin.offset(Mth.nextInt(random, -reach, reach), 2, Mth.nextInt(random, -reach, reach));
                for (BlockPos pos = top; pos.getY() >= origin.getY() - 3; pos = pos.below()) {
                    if (level.getBlockState(pos).isAir() && CrystalValleyGround.isGround(level, pos.below())) {
                        level.setBlock(pos, bud, 2);
                        break;
                    }
                }
            }
        }
    }
}
