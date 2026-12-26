package net.winepicfin.extrabiomes.neoforge;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.registries.RegisterEvent;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.winepicfin.extrabiomes.Config;
import net.winepicfin.extrabiomes.entity.client.ModModelLayers;
import net.neoforged.api.distmarker.Dist;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.advancements.ModCriteriaTriggers;
import net.winepicfin.extrabiomes.block.ModBlocks;
import net.winepicfin.extrabiomes.entity.ModBlockEntities;
import net.winepicfin.extrabiomes.entity.ModEntities;
import net.winepicfin.extrabiomes.gametest.ModGameTests;
import net.winepicfin.extrabiomes.particle.ModParticles;
import net.winepicfin.extrabiomes.sound.ModSounds;
import net.winepicfin.extrabiomes.entity.client.BaitRenderer;
import net.winepicfin.extrabiomes.entity.client.GiantTortoiseRenderer;
import net.winepicfin.extrabiomes.entity.client.HarpyRenderer;
import net.winepicfin.extrabiomes.entity.client.HoppleshroomRenderer;
import net.winepicfin.extrabiomes.entity.client.JellyfishRenderer;
import net.winepicfin.extrabiomes.entity.client.PiranhaRenderer;
import net.winepicfin.extrabiomes.entity.client.PuckooRenderer;
import net.winepicfin.extrabiomes.entity.client.RazorFeatherRenderer;
import net.winepicfin.extrabiomes.entity.client.TreefrogRenderer;
import net.winepicfin.extrabiomes.entity.client.WormRenderer;
import net.winepicfin.extrabiomes.neoforge.fluid.ModFluids;
import net.winepicfin.extrabiomes.item.ModCreativeModeTabs;
import net.winepicfin.extrabiomes.item.ModItems;
import net.winepicfin.extrabiomes.neoforge.util.ModVanillaCompat;
import net.winepicfin.extrabiomes.neoforge.worldgen.ModSpawnCaps;
import net.winepicfin.extrabiomes.worldgen.biomes.surface.ModSurfaceRules;
import net.winepicfin.extrabiomes.worldgen.features.crystalvalley.CrystalValleyFeatures;
import net.winepicfin.extrabiomes.worldgen.features.moorland.MoorlandFeatures;
import net.winepicfin.extrabiomes.worldgen.features.netherlands.NetherlandsWheatFeatures;
import net.winepicfin.extrabiomes.worldgen.features.mystic.MysticFeatures;
import net.winepicfin.extrabiomes.worldgen.features.structurescatter.ModStructureScatterFeatures;
import net.winepicfin.extrabiomes.worldgen.structure.windmill.ModStructureTypes;
import net.winepicfin.extrabiomes.entity.custom.GlacierSnowGolemSpawner;
import net.winepicfin.extrabiomes.worldgen.features.volcanicmosstundra.ModVolcanicPlacementModifiers;
import net.winepicfin.extrabiomes.worldgen.features.brycepillars.ModBrycePillarsFeatures;
import net.winepicfin.extrabiomes.worldgen.features.undergroundjungle.UndergroundJungleFeatures;
import net.winepicfin.extrabiomes.worldgen.tree.custom.ModFoliagePlacerTypes;
import net.winepicfin.extrabiomes.worldgen.tree.custom.ModTrunkPlacerTypes;
import net.winepicfin.extrabiomes.worldgen.features.larchforest.LarchForestFeatures;
import net.winepicfin.extrabiomes.worldgen.features.future.FutureDesertFeatures;
import net.winepicfin.extrabiomes.worldgen.tree.custom.ModTreeDecoratorTypes;
import org.slf4j.Logger;
import terrablender.api.MaterialRuleManager;

// The value here should match an entry in the META-INF/neoforge.mods.toml file. This is the Forge
// bootstrap entry point; ExtraBiomes (common) holds only the loader-agnostic MOD_ID constant.
@Mod(ExtraBiomes.MOD_ID)
public class ExtraBiomesForge
{
    private static final Logger LOGGER = LogUtils.getLogger();

    // NeoForge 21.1 (1.21.1) removed FMLJavaModLoadingContext entirely - FMLModContainer#constructMod
    // now injects the mod's IEventBus directly as a constructor argument instead.
    public ExtraBiomesForge(IEventBus modEventBus) {
        // Unlike forge/'s ExtraBiomesForge, no dev.architectury.platform.forge.EventBuses call
        // here - that class doesn't exist in architectury-neoforge at all (checked: only in
        // architectury-forge). NeoForge's own ModContainer already exposes a discoverable
        // per-mod-id event bus that architectury's RegistrarManager resolves on its own, so no
        // manual "register this mod's event bus" step is needed before DeferredRegister calls.

        startDatagenExitWatchdogIfRunningDataGen();
        startGameTestExitWatchdogIfRunningGameTestServer();

        ModGameTests.register(modEventBus);
        ModCreativeModeTabs.register();
        ModFluids.register();
        ModEntities.register();
        ModItems.register();
        ModBlocks.register();
        ModBlockEntities.register();
        ModSounds.register();
        ModParticles.register();
        ModCriteriaTriggers.register();
        ModTrunkPlacerTypes.register();
        ModFoliagePlacerTypes.register();
        ModTreeDecoratorTypes.register();
        ModStructureScatterFeatures.register();
        ModStructureTypes.register();
        ModVolcanicPlacementModifiers.register();
        GlacierSnowGolemSpawner.register();
        ModBrycePillarsFeatures.register();
        MoorlandFeatures.register();
        LarchForestFeatures.register();
        FutureDesertFeatures.register();
        NetherlandsWheatFeatures.register();
        MysticFeatures.register();
        UndergroundJungleFeatures.register();
        CrystalValleyFeatures.register();

        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener((BlockEntityTypeAddBlocksEvent event) -> event.modify(BlockEntityTypes.HANGING_SIGN, ModBlockEntities.hangingSignBlocks()));
        modEventBus.addListener((ModConfigEvent event) -> ForgeConfig.load());

        // Unlike forge/'s ExtraBiomesForge, no NeoForge.EVENT_BUS.register(this) call here -
        // this class declares no instance @SubscribeEvent methods, and NeoForge's stricter
        // EventBus (unlike Forge's) throws IllegalArgumentException registering a listener with
        // none. All actual event handling in this mod lives in @EventBusSubscriber static classes.

        // Register our mod's ModConfigSpec so that NeoForge can create and load the config file for
        // us. NeoForge 21.1 moved registerConfig off ModLoadingContext and onto ModContainer.
        ModLoadingContext.get().getActiveContainer().registerConfig(ModConfig.Type.LOCAL, ForgeConfig.SPEC);
    }

    // The pre-Loom (ForgeGradle) version of this project's runData exited on its own -
    // ForgeGradle's own dev launcher must call System.exit()/equivalent after the datagen JVM
    // finishes. Architectury Loom replaces that with its own
    // dev.architectury.transformer.TransformerRuntime wrapper, which doesn't, so whatever
    // background executors datagen leaves running (Forge/vanilla's own, not this mod's) keep
    // the JVM alive forever once GatherDataEvent's providers finish. The JVM's real "main"
    // thread runs that whole synchronous datagen pipeline and terminates the moment it's
    // genuinely done, so waiting on it (from a daemon thread, so this itself never blocks a
    // real exit) and then forcing the process down is a safe, deterministic way to get
    // :forge:runData to actually return control to Gradle under Loom's launcher.
    private void startDatagenExitWatchdogIfRunningDataGen() {
        if (!net.neoforged.neoforge.data.loading.DatagenModLoader.isRunningDataGen()) {
            return;
        }
        Thread mainThread = Thread.getAllStackTraces().keySet().stream()
                .filter(t -> t.getName().equals("main"))
                .findFirst().orElse(null);
        if (mainThread == null) {
            return;
        }
        Thread watchdog = new Thread(() -> {
            try {
                mainThread.join();
            } catch (InterruptedException ignored) {
            }
            Runtime.getRuntime().halt(0);
        }, "extrabiomes-datagen-exit-watchdog");
        watchdog.setDaemon(true);
        watchdog.start();
    }

    // Same root cause and fix as startDatagenExitWatchdogIfRunningDataGen() above (see its
    // comment) - Loom's TransformerRuntime wrapper doesn't call System.exit() after the JVM's
    // real work is done, so :forge:runGameTestServer's console "stop" command shuts the
    // DedicatedServer down cleanly (its "Server thread" - the non-daemon thread actually keeping
    // the JVM alive, unlike "main" which just launches it and returns - finishes and logs "All
    // dimensions are saved") but Gradle never gets control back, hanging until CI's outer
    // `timeout` wrapper kills it. neoforge.enabledGameTestNamespaces is the vmArg
    // forge/build.gradle's gameTestServer run sets, so this only applies there.
    //
    // This watchdog's only job is to make sure the JVM always exits - actual pass/fail is
    // determined by CI grepping the console log for TestCommand's "All required tests passed"/
    // "required tests failed" summary lines (see gradle-build.yml's "Run GameTests" step), not
    // by this process's exit code. Waiting for "Server thread" to appear used to be unbounded:
    // if the server crashed during startup (e.g. a registry/worldgen bootstrap exception) before
    // DedicatedServer's constructor ever created that thread, the loop spun forever and this
    // watchdog never fired - the JVM then hung until CI's outer `timeout` killed it 15 minutes
    // later with no diagnostics. Bounding the wait means a startup crash now exits promptly
    // instead of silently eating the whole timeout budget.
    private void startGameTestExitWatchdogIfRunningGameTestServer() {
        if (System.getProperty("neoforge.enabledGameTestNamespaces") == null) {
            return;
        }
        Thread watchdog = new Thread(() -> {
            Thread serverThread = null;
            long deadline = System.currentTimeMillis() + java.util.concurrent.TimeUnit.MINUTES.toMillis(2);
            while (serverThread == null && System.currentTimeMillis() < deadline) {
                serverThread = Thread.getAllStackTraces().keySet().stream()
                        .filter(t -> t.getName().equals("Server thread"))
                        .findFirst().orElse(null);
                if (serverThread == null) {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException ignored) {
                        return;
                    }
                }
            }
            if (serverThread == null) {
                LOGGER.error("extrabiomes-gametest-exit-watchdog: \"Server thread\" never appeared within 2 minutes - the server likely crashed during startup. Exiting.");
                Runtime.getRuntime().halt(1);
                return;
            }
            try {
                serverThread.join();
            } catch (InterruptedException ignored) {
            }
            Runtime.getRuntime().halt(0);
        }, "extrabiomes-gametest-exit-watchdog");
        watchdog.setDaemon(true);
        watchdog.start();
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
        event.enqueueWork(() ->
        {
            // TerraBlender's own config isn't loaded yet when our config event fires.
            Config.load();
            // Register our surface rules. TerraBlender's RuleBuilder is now a
            // Function<RegistryAccess, MaterialRule> - it calls this lazily during world load (when
            // a biome lookup actually exists), rather than taking a pre-built MaterialRule here.
            MaterialRuleManager.addRules(MaterialRuleManager.RuleCategory.OVERWORLD, ExtraBiomes.MOD_ID,
                    registries -> ModSurfaceRules.makeRules(registries.lookupOrThrow(Registries.BIOME)));
            // addRules above only reaches biomes namespaced "extrabiomes" - this instead
            // injects into the shared default ruleset every other namespace (including vanilla's
            // own badlands/eroded_badlands/wooded_badlands) falls back to, so those get the same
            // depth-banded terracotta too. See ModSurfaceRules.makeVanillaBadlandsAdditions() javadoc.
            MaterialRuleManager.addToDefaultRulesAtStage(MaterialRuleManager.RuleCategory.OVERWORLD,
                    MaterialRuleManager.RuleStage.BEFORE_BEDROCK, 0,
                    registries -> ModSurfaceRules.makeVanillaBadlandsAdditions(registries.lookupOrThrow(Registries.BIOME)));
            ModVanillaCompat.register();
            ModSpawnCaps.register();
        });
    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @EventBusSubscriber(modid = ExtraBiomes.MOD_ID, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void registerEntityRenderers(RegisterEvent event) {
            event.register(ClientRegistries.ENTITY_RENDERER, helper -> {
                registerEntityRenderer(helper, ModEntities.PUCKOO, PuckooRenderer::new);
                registerEntityRenderer(helper, ModEntities.WORM, WormRenderer::new);
                registerEntityRenderer(helper, ModEntities.TREEFROG, TreefrogRenderer::new);
                registerEntityRenderer(helper, ModEntities.HOPPLESHROOM, HoppleshroomRenderer::new);
                registerEntityRenderer(helper, ModEntities.GIANT_TORTOISE, GiantTortoiseRenderer::new);
                registerEntityRenderer(helper, ModEntities.JELLYFISH, JellyfishRenderer::new);
                registerEntityRenderer(helper, ModEntities.PIRANHA, PiranhaRenderer::new);
                registerEntityRenderer(helper, ModEntities.HARPY, HarpyRenderer::new);
                registerEntityRenderer(helper, ModEntities.PEBBLE_PROJECTILE, ThrownItemRenderer::new);
                registerEntityRenderer(helper, ModEntities.MOSSY_PEBBLE_PROJECTILE, ThrownItemRenderer::new);
                registerEntityRenderer(helper, ModEntities.RAZOR_FEATHER, RazorFeatherRenderer::new);
                registerEntityRenderer(helper, ModEntities.DIAMOND_RAZOR_FEATHER, RazorFeatherRenderer::new);
                registerEntityRenderer(helper, ModEntities.NETHERITE_RAZOR_FEATHER, RazorFeatherRenderer::new);
                registerEntityRenderer(helper, ModEntities.BAIT_PROJECTILE, BaitRenderer::new);
                registerEntityRenderer(helper, ModEntities.MYSTIC_BOAT, ctx -> new BoatRenderer(ctx, ModModelLayers.MYSTIC_BOAT));
                registerEntityRenderer(helper, ModEntities.MYSTIC_CHEST_BOAT, ctx -> new BoatRenderer(ctx, ModModelLayers.MYSTIC_CHEST_BOAT));
                registerEntityRenderer(helper, ModEntities.PALM_BOAT, ctx -> new BoatRenderer(ctx, ModModelLayers.PALM_BOAT));
                registerEntityRenderer(helper, ModEntities.PALM_CHEST_BOAT, ctx -> new BoatRenderer(ctx, ModModelLayers.PALM_CHEST_BOAT));
                registerEntityRenderer(helper, ModEntities.SKY_BOAT, ctx -> new BoatRenderer(ctx, ModModelLayers.SKY_BOAT));
                registerEntityRenderer(helper, ModEntities.SKY_CHEST_BOAT, ctx -> new BoatRenderer(ctx, ModModelLayers.SKY_CHEST_BOAT));
                registerEntityRenderer(helper, ModEntities.GILDED_SKY_BOAT, ctx -> new BoatRenderer(ctx, ModModelLayers.GILDED_SKY_BOAT));
                registerEntityRenderer(helper, ModEntities.GILDED_SKY_CHEST_BOAT, ctx -> new BoatRenderer(ctx, ModModelLayers.GILDED_SKY_CHEST_BOAT));
                registerEntityRenderer(helper, ModEntities.LARCH_BOAT, ctx -> new BoatRenderer(ctx, ModModelLayers.LARCH_BOAT));
                registerEntityRenderer(helper, ModEntities.LARCH_CHEST_BOAT, ctx -> new BoatRenderer(ctx, ModModelLayers.LARCH_CHEST_BOAT));
            });
        }

        private static <T extends Entity> void registerEntityRenderer(
                RegisterEvent.RegisterHelper<EntityRendererProvider<?>> helper,
                RegistrySupplier<? extends EntityType<? extends T>> type, EntityRendererProvider<T> renderer) {
            helper.register(type.getId(), renderer);
        }
    }
}
