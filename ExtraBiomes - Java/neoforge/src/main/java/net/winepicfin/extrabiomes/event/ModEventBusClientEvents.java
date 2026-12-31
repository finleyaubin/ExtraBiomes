package net.winepicfin.extrabiomes.event;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.server.packs.repository.PackRepository;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import java.util.List;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.winepicfin.extrabiomes.client.color.LarchLeavesColormap;
import net.winepicfin.extrabiomes.client.color.LarchLeavesTintSource;
import net.neoforged.neoforge.client.fluid.FluidTintSources;
import net.winepicfin.extrabiomes.neoforge.fluid.ModFluids;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.renderer.blockentity.StandingSignRenderer;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;
import net.winepicfin.extrabiomes.client.BiomeMusic;
import net.neoforged.neoforge.registries.RegisterEvent;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.winepicfin.extrabiomes.client.DenseCloudSteam;
import net.winepicfin.extrabiomes.client.SteamParticle;
import net.winepicfin.extrabiomes.particle.ModParticles;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.block.ModBlocks;
import net.winepicfin.extrabiomes.neoforge.fluid.GooClientExtensions;
import net.winepicfin.extrabiomes.entity.ModBlockEntities;
import net.winepicfin.extrabiomes.entity.client.BaitModel;
import net.winepicfin.extrabiomes.entity.client.GiantTortoiseModel;
import net.winepicfin.extrabiomes.entity.client.HarpyModel;
import net.winepicfin.extrabiomes.entity.client.HoppleshroomModel;
import net.winepicfin.extrabiomes.entity.client.JellyfishModel;
import net.winepicfin.extrabiomes.entity.client.ModModelLayers;
import net.winepicfin.extrabiomes.entity.client.PiranhaModel;
import net.winepicfin.extrabiomes.entity.client.TreefrogModel;
import net.winepicfin.extrabiomes.entity.client.WormModel;
import net.winepicfin.extrabiomes.entity.client.layers.PuckooBaseModelLayers;
import net.winepicfin.extrabiomes.entity.client.PuckooModel;
import net.winepicfin.extrabiomes.neoforge.entity.client.layers.WolfFrogHatLayer;

@EventBusSubscriber(modid = ExtraBiomes.MOD_ID, value = Dist.CLIENT)
public class ModEventBusClientEvents {
    // NeoForge has no "enabled by default but removable" pack, so it is selected once and then left to the player.
    @SubscribeEvent
    public static void enablePanoramaPackOnFirstLaunch(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof TitleScreen)) return;
        Path alreadyEnabled = FMLPaths.CONFIGDIR.get().resolve("extrabiomes-panoramas-enabled");
        if (Files.exists(alreadyEnabled)) return;
        try {
            Files.createFile(alreadyEnabled);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        PackRepository packs = Minecraft.getInstance().getResourcePackRepository();
        if (packs.addPack("mod/extrabiomes:resourcepacks/panoramas")) {
            Minecraft.getInstance().options.updateResourcePacks(packs);
        }
    }

    @SubscribeEvent
    public static void addPanoramaResourcePack(AddPackFindersEvent event) {
        event.addPackFinders(Identifier.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "resourcepacks/panoramas"),
                PackType.CLIENT_RESOURCES, Component.literal("ExtraBiomes Panoramas"), PackSource.BUILT_IN, false, Pack.Position.TOP);
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(DenseCloudSteam::init);
    }

    @SubscribeEvent
    public static void selectMusic(SelectMusicEvent event) {
        event.setMusic(BiomeMusic.applyConfig(event.getMusic()));
    }

    @SubscribeEvent
    public static void registerClientRegistries(RegisterEvent event) {
        event.register(ClientRegistries.PARTICLE_PROVIDER, ModParticles.STEAM.getId(),
                () -> ParticleResources.instantiateSpriteParticleRegistration(ModParticles.STEAM.get(), SteamParticle.Provider::new));
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper -> {
            registerBlockEntityRenderer(helper, ModBlockEntities.MOD_SIGN, StandingSignRenderer::new);
            registerBlockEntityRenderer(helper, ModBlockEntities.MOD_HANGING_SIGN, HangingSignRenderer::new);
        });
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntityRenderer(
            RegisterEvent.RegisterHelper<BlockEntityRendererProvider<?, ?>> helper,
            RegistrySupplier<? extends BlockEntityType<? extends T>> type, BlockEntityRendererProvider<T, S> renderer) {
        helper.register(type.getId(), renderer);
    }

    @SubscribeEvent
    public static void registerLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(PuckooBaseModelLayers.PUCKOO_BASE_LAYER, PuckooModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.WORM, WormModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.TREEFROG, TreefrogModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.HOPPLESHROOM, HoppleshroomModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.GIANT_TORTOISE, GiantTortoiseModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.JELLYFISH, JellyfishModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.PIRANHA, PiranhaModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.HARPY, HarpyModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.BAIT, BaitModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.MYSTIC_BOAT, BoatModel::createBoatModel);
        event.registerLayerDefinition(ModModelLayers.MYSTIC_CHEST_BOAT, BoatModel::createChestBoatModel);
        event.registerLayerDefinition(ModModelLayers.PALM_BOAT, BoatModel::createBoatModel);
        event.registerLayerDefinition(ModModelLayers.PALM_CHEST_BOAT, BoatModel::createChestBoatModel);
        event.registerLayerDefinition(ModModelLayers.SKY_BOAT, BoatModel::createBoatModel);
        event.registerLayerDefinition(ModModelLayers.SKY_CHEST_BOAT, BoatModel::createChestBoatModel);
        event.registerLayerDefinition(ModModelLayers.GILDED_SKY_BOAT, BoatModel::createBoatModel);
        event.registerLayerDefinition(ModModelLayers.GILDED_SKY_CHEST_BOAT, BoatModel::createChestBoatModel);
        event.registerLayerDefinition(ModModelLayers.LARCH_BOAT, BoatModel::createBoatModel);
        event.registerLayerDefinition(ModModelLayers.LARCH_CHEST_BOAT, BoatModel::createChestBoatModel);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        WolfRenderer wolfRenderer = event.getRenderer(EntityTypes.WOLF);
        if (wolfRenderer != null) {
            wolfRenderer.addLayer(new WolfFrogHatLayer(wolfRenderer));
        }
    }

    @SubscribeEvent
    public static void registerRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(WolfRenderer.class, (Wolf wolf, WolfRenderState state) -> state.setRenderData(WolfFrogHatLayer.WOLF, wolf));
    }

    @SubscribeEvent
    public static void registerReloadListeners(AddClientReloadListenersEvent event) {
        event.addListener(LarchLeavesColormap.RELOAD_LISTENER_ID, new LarchLeavesColormap.ReloadListener());
    }

    @SubscribeEvent
    public static void registerBlockTintSources(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(List.of(new LarchLeavesTintSource()), ModBlocks.LARCH_LEAVES.get());
    }

    @SubscribeEvent
    public static void registerFluidModels(RegisterFluidModelsEvent event) {
        event.register(ModFluids.GOO, new FluidModel.Unbaked(
                new Material(GooClientExtensions.STILL_TEXTURE, true),
                new Material(GooClientExtensions.FLOWING_TEXTURE, true),
                new Material(GooClientExtensions.OVERLAY_TEXTURE, true),
                FluidTintSources.constant(GooClientExtensions.TINT_COLOUR)));
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluid(new GooClientExtensions(), ModFluids.GOO.get());
    }

    // createSpawnEggItem eagerly resolves a real EntityType and constructs a plain vanilla
    // SpawnEggItem (see platform/neoforge/ExtraBiomesExpectPlatformImpl#createSpawnEggItem), so
    // these 8 items are in SpawnEggItem.eggs() and vanilla's own ItemColors.createDefault()
    // tints them correctly (it wraps in ARGB32.opaque() - our background/highlight colors are
    // written as bare 0xRRGGBB literals with a zero alpha byte, so a manual registration here
    // that just forwards getColor(layer) without forcing alpha opaque overrides vanilla's
    // correct mapping with a fully-transparent one, rendering the eggs invisible).
}
