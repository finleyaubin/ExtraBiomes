package net.winepicfin.extrabiomes.worldgen.features.sculk;

import java.util.BitSet;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.attribute.EnvironmentAttributeReader;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.LevelTickAccess;

/** Remembers block states for one sculk patch, which reads each position dozens of times. */
final class BlockStateMemoLevel implements WorldGenLevel {
    private static final int SLOTS = 16 * 16 * 16;
    // Reused, and validity kept in a small bit set: clearing these for every attempt cost a tenth of the feature.
    private static final ThreadLocal<long[]> KEYS = ThreadLocal.withInitial(() -> new long[SLOTS]);
    private static final ThreadLocal<BlockState[]> STATES = ThreadLocal.withInitial(() -> new BlockState[SLOTS]);

    private final WorldGenLevel real;
    private final long[] keys = KEYS.get();
    private final BlockState[] states = STATES.get();
    private final BitSet known = new BitSet(SLOTS);

    BlockStateMemoLevel(WorldGenLevel real) {
        this.real = real;
    }

    private static int slot(BlockPos pos) {
        return pos.getX() & 15 | (pos.getZ() & 15) << 4 | (pos.getY() & 15) << 8;
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        int slot = slot(pos);
        long key = pos.asLong();
        if (known.get(slot) && keys[slot] == key) {
            return states[slot];
        }
        BlockState state = real.getBlockState(pos);
        states[slot] = state;
        keys[slot] = key;
        known.set(slot);
        return state;
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return getBlockState(pos).getFluidState();
    }

    @Override
    public boolean isStateAtPosition(BlockPos pos, Predicate<BlockState> predicate) {
        return predicate.test(getBlockState(pos));
    }

    // Every write is forgotten rather than stored, because the region may refuse it.
    @Override
    public boolean setBlock(BlockPos pos, BlockState state, int flags, int limit) {
        known.clear(slot(pos));
        return real.setBlock(pos, state, flags, limit);
    }

    @Override
    public boolean destroyBlock(BlockPos pos, boolean dropResources, Entity breaker, int limit) {
        known.clear(slot(pos));
        return real.destroyBlock(pos, dropResources, breaker, limit);
    }

    @Override
    public boolean removeBlock(BlockPos pos, boolean movedByPiston) {
        known.clear(slot(pos));
        return real.removeBlock(pos, movedByPiston);
    }

    @Override
    public long getSeed() {
        return real.getSeed();
    }

    @Override
    public boolean ensureCanWrite(BlockPos a0) {
        return real.ensureCanWrite(a0);
    }

    @Override
    public void setCurrentlyGenerating(Supplier<String> a0) {
        real.setCurrentlyGenerating(a0);
    }

    @Override
    public ServerLevel getLevel() {
        return real.getLevel();
    }

    @Override
    public DifficultyInstance getCurrentDifficultyAt(BlockPos a0) {
        return real.getCurrentDifficultyAt(a0);
    }

    @Override
    public boolean hasChunk(int a0, int a1) {
        return real.hasChunk(a0, a1);
    }

    @Override
    public void playSound(Entity a0, BlockPos a1, SoundEvent a2, SoundSource a3, float a4, float a5) {
        real.playSound(a0, a1, a2, a3, a4, a5);
    }

    @Override
    public long nextSubTickCount() {
        return real.nextSubTickCount();
    }

    @Override
    public LevelData getLevelData() {
        return real.getLevelData();
    }

    @Override
    public ChunkSource getChunkSource() {
        return real.getChunkSource();
    }

    @Override
    public void levelEvent(Entity a0, int a1, BlockPos a2, int a3) {
        real.levelEvent(a0, a1, a2, a3);
    }

    @Override
    public void gameEvent(Holder<GameEvent> a0, Vec3 a1, GameEvent.Context a2) {
        real.gameEvent(a0, a1, a2);
    }

    @Override
    public MinecraftServer getServer() {
        return real.getServer();
    }

    @Override
    public RandomSource getRandom() {
        return real.getRandom();
    }

    @Override
    public void addParticle(ParticleOptions a0, double a1, double a2, double a3, double a4, double a5, double a6) {
        real.addParticle(a0, a1, a2, a3, a4, a5, a6);
    }

    @Override
    public RegistryAccess registryAccess() {
        return real.registryAccess();
    }

    @Override
    public int getHeight(Heightmap.Types a0, int a1, int a2) {
        return real.getHeight(a0, a1, a2);
    }

    @Override
    public int getHeight() {
        return real.getHeight();
    }

    @Override
    public ChunkAccess getChunk(int a0, int a1, ChunkStatus a2, boolean a3) {
        return real.getChunk(a0, a1, a2, a3);
    }

    @Override
    public ChunkAccess getChunk(int a0, int a1) {
        return real.getChunk(a0, a1);
    }

    @Override
    public Holder<Biome> getUncachedNoiseBiome(int a0, int a1, int a2) {
        return real.getUncachedNoiseBiome(a0, a1, a2);
    }

    @Override
    public BiomeManager getBiomeManager() {
        return real.getBiomeManager();
    }

    @Override
    public DimensionType dimensionType() {
        return real.dimensionType();
    }

    @Override
    public int getSeaLevel() {
        return real.getSeaLevel();
    }

    @Override
    public int getSkyDarken() {
        return real.getSkyDarken();
    }

    @Override
    public int getMinY() {
        return real.getMinY();
    }

    @Override
    public EnvironmentAttributeReader environmentAttributes() {
        return real.environmentAttributes();
    }

    @Override
    public FeatureFlagSet enabledFeatures() {
        return real.enabledFeatures();
    }

    @Override
    public boolean isClientSide() {
        return real.isClientSide();
    }

    @Override
    public LevelLightEngine getLightEngine() {
        return real.getLightEngine();
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos a0) {
        return real.getBlockEntity(a0);
    }

    @Override
    public WorldBorder getWorldBorder() {
        return real.getWorldBorder();
    }

    @Override
    public boolean isFluidAtPosition(BlockPos a0, Predicate<FluidState> a1) {
        return real.isFluidAtPosition(a0, a1);
    }

    @Override
    public boolean addFreshEntity(Entity a0) {
        return real.addFreshEntity(a0);
    }

    @Override
    public List<Entity> getEntities(Entity a0, AABB a1, Predicate<? super Entity> a2) {
        return real.getEntities(a0, a1, a2);
    }

    @Override
    public <T extends Entity> List<T> getEntities(EntityTypeTest<Entity, T> a0, AABB a1, Predicate<? super T> a2) {
        return real.getEntities(a0, a1, a2);
    }

    @Override
    public List<? extends Player> players() {
        return real.players();
    }

    @Override
    public Player getNearestPlayer(double a0, double a1, double a2, double a3, Predicate<Entity> a4) {
        return real.getNearestPlayer(a0, a1, a2, a3, a4);
    }

    @Override
    public float getShade(Direction a0, boolean a1) {
        return real.getShade(a0, a1);
    }

    @Override
    public int getBlockTint(BlockPos a0, ColorResolver a1) {
        return real.getBlockTint(a0, a1);
    }

    @Override
    public List<VoxelShape> getEntityCollisions(Entity a0, AABB a1) {
        return real.getEntityCollisions(a0, a1);
    }

    @Override
    public BlockGetter getChunkForCollisions(int a0, int a1) {
        return real.getChunkForCollisions(a0, a1);
    }

    @Override
    public <T extends BlockEntity> Optional<T> getBlockEntity(BlockPos a0, BlockEntityType<T> a1) {
        return real.getBlockEntity(a0, a1);
    }

    @Override
    public BlockPos getHeightmapPos(Heightmap.Types a0, BlockPos a1) {
        return real.getHeightmapPos(a0, a1);
    }

    @Override
    public LevelTickAccess<Fluid> getFluidTicks() {
        return real.getFluidTicks();
    }

    @Override
    public LevelTickAccess<Block> getBlockTicks() {
        return real.getBlockTicks();
    }
}
