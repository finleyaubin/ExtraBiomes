package net.winepicfin.extrabiomes.worldgen.structure.piratecove;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;
import net.winepicfin.extrabiomes.worldgen.structure.windmill.ModStructureTypes;

/**
 * One of vanilla's shipwrecks, held at the height it is given. Vanilla's own shipwreck piece cannot be used:
 * on this version it moves itself to whatever height the ground had before the cave was there.
 */
public class PirateCoveShipPiece extends TemplateStructurePiece {
    // The point vanilla turns a shipwreck around.
    static final BlockPos PIVOT = new BlockPos(4, 0, 15);
    private static final String ROTATION_TAG = "Rot";

    public PirateCoveShipPiece(StructureTemplateManager templates, Identifier ship, BlockPos corner, Rotation rotation) {
        super(ModStructureTypes.PIRATE_COVE_SHIP.get(), 0, templates, ship, ship.toString(), settings(rotation), corner);
    }

    public PirateCoveShipPiece(StructureTemplateManager templates, CompoundTag tag) {
        super(ModStructureTypes.PIRATE_COVE_SHIP.get(), tag, templates, ship -> settings(tag.read(ROTATION_TAG, Rotation.LEGACY_CODEC).orElseThrow()));
    }

    private static StructurePlaceSettings settings(Rotation rotation) {
        return new StructurePlaceSettings().setRotation(rotation).setMirror(Mirror.NONE)
                .setRotationPivot(PIVOT).addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        super.addAdditionalSaveData(context, tag);
        tag.store(ROTATION_TAG, Rotation.LEGACY_CODEC, placeSettings.getRotation());
    }

    @Override
    protected void handleDataMarker(String marker, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox box) {
        ResourceKey<LootTable> lootTable = switch (marker) {
            case "map_chest" -> BuiltInLootTables.SHIPWRECK_MAP;
            case "treasure_chest" -> BuiltInLootTables.SHIPWRECK_TREASURE;
            case "supply_chest" -> BuiltInLootTables.SHIPWRECK_SUPPLY;
            default -> throw new IllegalStateException("Unknown shipwreck marker " + marker);
        };
        RandomizableContainerBlockEntity.setLootTable(level, random, pos.below(), lootTable);
    }
}
