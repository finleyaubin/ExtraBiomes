package net.winepicfin.extrabiomes.worldgen.structure.windmill;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.winepicfin.extrabiomes.ExtraBiomes;

/**
 * Converts the old {@code NetherlandsWindmillFeature} scatter-feature placement into a real jigsaw
 * Structure (shows up under {@code /locate}, has its own structure/structure_set/template_pool datapack
 * files - see this class's three bootstrap methods, wired into the RegistrySetBuilder in
 * forge/datagen/ModWorldGenProvider and fabric/datagen/FabricDataGenerators exactly like every other
 * dynamic registry in this mod). Two templates: "the_netherlands/windmill" (the converted-from-Bedrock
 * original) and "the_netherlands/windmill_create" (a hand-built variant with a real Create windmill
 * bearing/kinetic contraption baked in, captured via structure block - see WindmillStructure#findGenerationPoint
 * for how the choice between them is made at worldgen time). Both are one-piece {@link StructureTemplatePool}s
 * placed via {@link WindmillStructure} (this mod's own thin re-implementation of vanilla's JigsawStructure,
 * needed for its fixed-rotation + pool-choice + afterPlace behaviour - see that class's javadoc).
 * <p>
 * Two independent Structures/StructureSets (netherlands + plains) rather than one, mirroring the old
 * two-PlacedFeature split exactly: a Structure's biome list can't vary placement odds per biome, so
 * matching the old differentiated rarity between "the netherlands" biomes and Moorlands needs two
 * separate StructureSets, each with only its own biomes and its own spacing/separation.
 */
public class WindmillStructures {

    public static final ResourceKey<StructureTemplatePool> WINDMILL_POOL_KEY = poolKey("windmill");
    public static final ResourceKey<StructureTemplatePool> WINDMILL_CREATE_POOL_KEY = poolKey("windmill_create");
    public static final ResourceKey<Structure> WINDMILL_NETHERLANDS_KEY = structureKey("windmill_netherlands");
    public static final ResourceKey<Structure> WINDMILL_PLAINS_KEY = structureKey("windmill_plains");
    public static final ResourceKey<StructureSet> WINDMILL_NETHERLANDS_SET_KEY = setKey("windmill_netherlands");
    public static final ResourceKey<StructureSet> WINDMILL_PLAINS_SET_KEY = setKey("windmill_plains");

    private static ResourceKey<StructureTemplatePool> poolKey(String name) {
        return ResourceKey.create(net.minecraft.core.Registry.TEMPLATE_POOL_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }

    private static ResourceKey<Structure> structureKey(String name) {
        return ResourceKey.create(net.minecraft.core.Registry.STRUCTURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }

    private static ResourceKey<StructureSet> setKey(String name) {
        return ResourceKey.create(net.minecraft.core.Registry.STRUCTURE_SET_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }
}
