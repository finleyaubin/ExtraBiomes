package net.winepicfin.extrabiomes.forge;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.gametest.ForgeGameTestHooks;
import net.winepicfin.extrabiomes.Config;

// Forge's own config file/GUI backing for the loader-agnostic net.winepicfin.extrabiomes.Config
// values - ForgeConfigSpec has no Fabric equivalent, so this class (and its registration in
// ExtraBiomesForge) stays forge-only. See fabric/.../ExtraBiomesFabric for Fabric's own
// plain-properties-file equivalent.
public class ForgeConfig
{
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.IntValue BIOMEWEIGHT = BUILDER
            .comment("The Weight of ExtraBiomes' primary biomes (ModOverworldRegion), the default value is " + Config.DEFAULT_BIOME_WEIGHT)
            .defineInRange("Biome Weight", Config.DEFAULT_BIOME_WEIGHT, 0, Integer.MAX_VALUE);

    // Weight for ModOverworldRegionSecondary, the other half of the primary-frequency biomes,
    // split into its own Region to keep climatically-similar biomes (bryce/spire siblings, etc.)
    // from competing for the same Region's climate space - see that class's javadoc.
    private static final ForgeConfigSpec.IntValue SECONDARYBIOMEWEIGHT = BUILDER
            .comment("The Weight of ExtraBiomes' secondary biomes (ModOverworldRegionSecondary), the default value is " + Config.DEFAULT_SECONDARY_BIOME_WEIGHT)
            .defineInRange("Secondary Biome Weight", Config.DEFAULT_SECONDARY_BIOME_WEIGHT, 0, Integer.MAX_VALUE);

    // Weight for ModOverworldRegionRare, the small set of biomes that are genuinely low-frequency
    // in the Bedrock source data (replace_biomes amount <= 0.10 - see that class's javadoc).
    private static final ForgeConfigSpec.IntValue RAREBIOMEWEIGHT = BUILDER
            .comment("The Weight of ExtraBiomes' rarest biomes (Mystic Forest, Jellyfish Fields, " +
                    "Future Desert, The Netherlands, The Netherlands Mutated), the default value is " + Config.DEFAULT_RARE_BIOME_WEIGHT)
            .defineInRange("Rare Biome Weight", Config.DEFAULT_RARE_BIOME_WEIGHT, 0, Integer.MAX_VALUE);

    // Weight for ModOverworldRegionFrozen (Glacier, Volcanic Moss Tundra), separate from the rare weight so the vast frozen biomes can be tuned on their own.
    private static final ForgeConfigSpec.IntValue FROZENBIOMEWEIGHT = BUILDER
            .comment("The Weight of ExtraBiomes' frozen biomes (Glacier, Volcanic Moss Tundra), the default value is " + Config.DEFAULT_FROZEN_BIOME_WEIGHT)
            .defineInRange("Frozen Biome Weight", Config.DEFAULT_FROZEN_BIOME_WEIGHT, 0, Integer.MAX_VALUE);

    private static final ForgeConfigSpec.BooleanValue WEAKERPIRANHAS = BUILDER
            .comment("When true, piranhas deal less attack damage and spawn less frequently, the default value is " + Config.DEFAULT_WEAKER_PIRANHAS)
            .define("Weaker Piranhas", Config.DEFAULT_WEAKER_PIRANHAS);

    private static final ForgeConfigSpec.BooleanValue BIOMEMUSIC = BUILDER
            .comment("When false, Minecraft's own music plays in place of the music this mod adds to its biomes, the default value is " + Config.DEFAULT_BIOME_MUSIC)
            .define("Biome Music", Config.DEFAULT_BIOME_MUSIC);

    private static final ForgeConfigSpec.BooleanValue HARPYSPAWNING = BUILDER
            .comment("When false, harpies no longer spawn naturally, the default value is " + Config.DEFAULT_HARPY_SPAWNING)
            .define("Harpy Spawning", Config.DEFAULT_HARPY_SPAWNING);

    private static final ForgeConfigSpec.BooleanValue GLACIERSNOWGOLEMS = BUILDER
            .comment("When false, snow golems no longer spawn underground in glaciers, the default value is " + Config.DEFAULT_GLACIER_SNOW_GOLEMS)
            .define("Glacier Snow Golems", Config.DEFAULT_GLACIER_SNOW_GOLEMS);

    private static final ForgeConfigSpec.BooleanValue DENSECLOUDSTEAM = BUILDER
            .comment("When false, the steam particles rising towards dense clouds are hidden, the default value is " + Config.DEFAULT_DENSE_CLOUD_STEAM)
            .define("Dense Cloud Steam", Config.DEFAULT_DENSE_CLOUD_STEAM);

    // On the gametest server, a low weight makes narrow/rare biomes impractically hard to find
    // within a reasonable search radius (see BiomeGenerationGameTests), so force it high there
    // regardless of the configured value - real players never see this override.
    private static final int GAMETEST_BIOME_WEIGHT = 100;

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    public static void load()
    {
        boolean isGametest = ForgeGameTestHooks.isGametestServer();
        Config.biomeWeight = isGametest ? GAMETEST_BIOME_WEIGHT : BIOMEWEIGHT.get();
        Config.secondaryBiomeWeight = isGametest ? GAMETEST_BIOME_WEIGHT : SECONDARYBIOMEWEIGHT.get();
        Config.rareBiomeWeight = isGametest ? GAMETEST_BIOME_WEIGHT : RAREBIOMEWEIGHT.get();
        Config.frozenBiomeWeight = isGametest ? GAMETEST_BIOME_WEIGHT : FROZENBIOMEWEIGHT.get();
        Config.weakerPiranhas = WEAKERPIRANHAS.get();
        Config.biomeMusic = BIOMEMUSIC.get();
        Config.harpySpawning = HARPYSPAWNING.get();
        Config.glacierSnowGolems = GLACIERSNOWGOLEMS.get();
        Config.denseCloudSteam = DENSECLOUDSTEAM.get();
    }
}
