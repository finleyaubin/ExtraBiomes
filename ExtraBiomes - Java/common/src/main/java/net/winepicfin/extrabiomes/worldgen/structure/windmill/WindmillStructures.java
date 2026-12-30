package net.winepicfin.extrabiomes.worldgen.structure.windmill;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.winepicfin.extrabiomes.ExtraBiomes;

// Netherlands and Moorlands windmills are separate structure sets because rarity cannot vary by biome within one.
public class WindmillStructures {

    public static final ResourceKey<StructureTemplatePool> WINDMILL_POOL_KEY = poolKey("windmill");
    public static final ResourceKey<StructureTemplatePool> WINDMILL_CREATE_POOL_KEY = poolKey("windmill_create");
    public static final ResourceKey<ConfiguredStructureFeature<?, ?>> WINDMILL_NETHERLANDS_KEY = structureKey("windmill_netherlands");
    public static final ResourceKey<ConfiguredStructureFeature<?, ?>> WINDMILL_PLAINS_KEY = structureKey("windmill_plains");
    public static final ResourceKey<StructureSet> WINDMILL_NETHERLANDS_SET_KEY = setKey("windmill_netherlands");
    public static final ResourceKey<StructureSet> WINDMILL_PLAINS_SET_KEY = setKey("windmill_plains");

    private static ResourceKey<StructureTemplatePool> poolKey(String name) {
        return ResourceKey.create(net.minecraft.core.Registry.TEMPLATE_POOL_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }

    private static ResourceKey<ConfiguredStructureFeature<?, ?>> structureKey(String name) {
        return ResourceKey.create(net.minecraft.core.Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }

    private static ResourceKey<StructureSet> setKey(String name) {
        return ResourceKey.create(net.minecraft.core.Registry.STRUCTURE_SET_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }
}
