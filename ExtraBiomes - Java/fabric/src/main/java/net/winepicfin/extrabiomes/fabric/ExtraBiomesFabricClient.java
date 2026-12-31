package net.winepicfin.extrabiomes.fabric;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.winepicfin.extrabiomes.ExtraBiomes;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.server.packs.PackType;
import net.winepicfin.extrabiomes.block.ModBlocks;
import net.winepicfin.extrabiomes.client.color.LarchLeavesColormap;
import net.winepicfin.extrabiomes.client.color.LarchLeavesTintSource;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.WritableRegistry;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.renderer.blockentity.StandingSignRenderer;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.world.entity.EntityTypes;
import net.winepicfin.extrabiomes.entity.ModBlockEntities;
import net.winepicfin.extrabiomes.entity.ModEntities;
import net.winepicfin.extrabiomes.entity.client.BaitModel;
import net.winepicfin.extrabiomes.entity.client.BaitRenderer;
import net.winepicfin.extrabiomes.entity.client.GiantTortoiseModel;
import net.winepicfin.extrabiomes.entity.client.GiantTortoiseRenderer;
import net.winepicfin.extrabiomes.entity.client.HarpyModel;
import net.winepicfin.extrabiomes.entity.client.HarpyRenderer;
import net.winepicfin.extrabiomes.entity.client.HoppleshroomModel;
import net.winepicfin.extrabiomes.entity.client.HoppleshroomRenderer;
import net.winepicfin.extrabiomes.entity.client.JellyfishModel;
import net.winepicfin.extrabiomes.entity.client.JellyfishRenderer;
import net.winepicfin.extrabiomes.entity.client.ModModelLayers;
import net.winepicfin.extrabiomes.entity.client.PiranhaModel;
import net.winepicfin.extrabiomes.entity.client.PiranhaRenderer;
import net.winepicfin.extrabiomes.entity.client.PuckooModel;
import net.winepicfin.extrabiomes.entity.client.PuckooRenderer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.winepicfin.extrabiomes.client.DenseCloudSteam;
import net.winepicfin.extrabiomes.client.SteamParticle;
import net.winepicfin.extrabiomes.particle.ModParticles;
import net.winepicfin.extrabiomes.entity.client.RazorFeatherRenderer;
import net.winepicfin.extrabiomes.entity.client.TreefrogModel;
import net.winepicfin.extrabiomes.entity.client.TreefrogRenderer;
import net.winepicfin.extrabiomes.entity.client.WormModel;
import net.winepicfin.extrabiomes.entity.client.WormRenderer;
import net.winepicfin.extrabiomes.entity.client.layers.PuckooBaseModelLayers;
import net.winepicfin.extrabiomes.fabric.entity.client.layers.WolfFrogHatLayer;
import net.winepicfin.extrabiomes.fabric.fluid.GooFluid;
import net.winepicfin.extrabiomes.fabric.fluid.ModFluids;

// Fabric equivalent of forge/.../forge/ExtraBiomesForge.java's ClientModEvents inner class. See
// that class for the Forge-side registration list this mirrors. The fluid render layer/textures
// are the one genuinely different piece - Forge's ItemBlockRenderTypes.setRenderLayer(Fluid,...)
// and IClientFluidTypeExtensions (see forge/.../fluid/BaseFluidType.java) have no Fabric
// equivalent; BlockRenderLayerMap + FluidRenderHandlerRegistry are Fabric API's replacements (no
// per-fluid fog customization equivalent exists on Fabric, so that part of BaseFluidType is
// dropped here).
public class ExtraBiomesFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DenseCloudSteam.init();
        ResourceLoader.registerBuiltinPack(Identifier.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "panoramas"),
                FabricLoader.getInstance().getModContainer(ExtraBiomes.MOD_ID).orElseThrow(),
                Component.literal("ExtraBiomes Panoramas"), PackActivationType.DEFAULT_ENABLED);
        ParticleProviderRegistry.getInstance().register(ModParticles.STEAM.get(), SteamParticle.Provider::new);
        // BlockRenderLayerMap (both the fluid-translucency and block-cutout calls formerly here)
        // is gone in 26.1 - chunk render layer is now derived automatically from sprite
        // transparency, so there's nothing left to register.
        FluidRenderingRegistry.register(ModFluids.GOO.get(),
                new FluidModel.Unbaked(
                        new Material(GooFluid.STILL_TEXTURE, true),
                        new Material(GooFluid.FLOWING_TEXTURE, true),
                        new Material(GooFluid.OVERLAY_TEXTURE, true),
                        BlockTintSources.constant(0xFFFFFFFF)));

        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(LarchLeavesColormap.RELOAD_LISTENER_ID, new LarchLeavesColormap.ReloadListener());
        BlockColorRegistry.register(List.of(new LarchLeavesTintSource()), ModBlocks.LARCH_LEAVES.get());

        registerBlockEntityRenderer(ModBlockEntities.MOD_SIGN.get(), StandingSignRenderer::new);
        registerBlockEntityRenderer(ModBlockEntities.MOD_HANGING_SIGN.get(), HangingSignRenderer::new);

        ModelLayerRegistry.registerModelLayer(PuckooBaseModelLayers.PUCKOO_BASE_LAYER, PuckooModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.WORM, WormModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.TREEFROG, TreefrogModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.HOPPLESHROOM, HoppleshroomModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.GIANT_TORTOISE, GiantTortoiseModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.JELLYFISH, JellyfishModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.PIRANHA, PiranhaModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.HARPY, HarpyModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.BAIT, BaitModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.MYSTIC_BOAT, BoatModel::createBoatModel);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.MYSTIC_CHEST_BOAT, BoatModel::createChestBoatModel);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.PALM_BOAT, BoatModel::createBoatModel);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.PALM_CHEST_BOAT, BoatModel::createChestBoatModel);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.SKY_BOAT, BoatModel::createBoatModel);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.SKY_CHEST_BOAT, BoatModel::createChestBoatModel);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.GILDED_SKY_BOAT, BoatModel::createBoatModel);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.GILDED_SKY_CHEST_BOAT, BoatModel::createChestBoatModel);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.LARCH_BOAT, BoatModel::createBoatModel);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.LARCH_CHEST_BOAT, BoatModel::createChestBoatModel);

        registerEntityRenderer(ModEntities.PUCKOO.get(), PuckooRenderer::new);
        registerEntityRenderer(ModEntities.WORM.get(), WormRenderer::new);
        registerEntityRenderer(ModEntities.TREEFROG.get(), TreefrogRenderer::new);
        registerEntityRenderer(ModEntities.HOPPLESHROOM.get(), HoppleshroomRenderer::new);
        registerEntityRenderer(ModEntities.GIANT_TORTOISE.get(), GiantTortoiseRenderer::new);
        registerEntityRenderer(ModEntities.JELLYFISH.get(), JellyfishRenderer::new);
        registerEntityRenderer(ModEntities.PIRANHA.get(), PiranhaRenderer::new);
        registerEntityRenderer(ModEntities.HARPY.get(), HarpyRenderer::new);
        registerEntityRenderer(ModEntities.PEBBLE_PROJECTILE.get(), ThrownItemRenderer::new);
        registerEntityRenderer(ModEntities.MOSSY_PEBBLE_PROJECTILE.get(), ThrownItemRenderer::new);
        registerEntityRenderer(ModEntities.RAZOR_FEATHER.get(), RazorFeatherRenderer::new);
        registerEntityRenderer(ModEntities.DIAMOND_RAZOR_FEATHER.get(), RazorFeatherRenderer::new);
        registerEntityRenderer(ModEntities.NETHERITE_RAZOR_FEATHER.get(), RazorFeatherRenderer::new);
        registerEntityRenderer(ModEntities.BAIT_PROJECTILE.get(), BaitRenderer::new);
        registerEntityRenderer(ModEntities.MYSTIC_BOAT.get(), ctx -> new BoatRenderer(ctx, ModModelLayers.MYSTIC_BOAT));
        registerEntityRenderer(ModEntities.MYSTIC_CHEST_BOAT.get(), ctx -> new BoatRenderer(ctx, ModModelLayers.MYSTIC_CHEST_BOAT));
        registerEntityRenderer(ModEntities.PALM_BOAT.get(), ctx -> new BoatRenderer(ctx, ModModelLayers.PALM_BOAT));
        registerEntityRenderer(ModEntities.PALM_CHEST_BOAT.get(), ctx -> new BoatRenderer(ctx, ModModelLayers.PALM_CHEST_BOAT));
        registerEntityRenderer(ModEntities.SKY_BOAT.get(), ctx -> new BoatRenderer(ctx, ModModelLayers.SKY_BOAT));
        registerEntityRenderer(ModEntities.SKY_CHEST_BOAT.get(), ctx -> new BoatRenderer(ctx, ModModelLayers.SKY_CHEST_BOAT));
        registerEntityRenderer(ModEntities.GILDED_SKY_BOAT.get(), ctx -> new BoatRenderer(ctx, ModModelLayers.GILDED_SKY_BOAT));
        registerEntityRenderer(ModEntities.GILDED_SKY_CHEST_BOAT.get(), ctx -> new BoatRenderer(ctx, ModModelLayers.GILDED_SKY_CHEST_BOAT));
        registerEntityRenderer(ModEntities.LARCH_BOAT.get(), ctx -> new BoatRenderer(ctx, ModModelLayers.LARCH_BOAT));
        registerEntityRenderer(ModEntities.LARCH_CHEST_BOAT.get(), ctx -> new BoatRenderer(ctx, ModModelLayers.LARCH_CHEST_BOAT));

        LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityType == EntityTypes.WOLF && entityRenderer instanceof WolfRenderer wolfRenderer) {
                registrationHelper.register(new WolfFrogHatLayer(wolfRenderer));
            }
        });

        // createSpawnEggItem eagerly resolves a real EntityType and constructs a plain vanilla
        // SpawnEggItem (see platform/fabric/ExtraBiomesExpectPlatformImpl#createSpawnEggItem), so
        // these 8 items are in SpawnEggItem.eggs() and vanilla's own ItemColors.createDefault()
        // tints them correctly (it wraps in ARGB32.opaque() - our background/highlight colors are
        // written as bare 0xRRGGBB literals with a zero alpha byte, so a manual registration here
        // that just forwards getColor(layer) without forcing alpha opaque overrides vanilla's
        // correct mapping with a fully-transparent one, rendering the eggs invisible).
    }

    private static <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, type, provider);
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntityRenderer(
            BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
        BlockEntityRenderers.register((WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, type, provider);
    }
}
