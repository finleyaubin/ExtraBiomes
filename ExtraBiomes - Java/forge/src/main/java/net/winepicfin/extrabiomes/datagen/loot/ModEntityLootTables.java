package net.winepicfin.extrabiomes.datagen.loot;

import net.minecraft.data.loot.EntityLoot;
import net.minecraft.world.entity.EntityType;
import net.winepicfin.extrabiomes.commondatagen.loot.ModEntityLootTableEntries;

public class ModEntityLootTables extends EntityLoot {
    @Override
    protected void addTables() {
        ModEntityLootTableEntries.populate(this::add);
    }

    @Override
    protected Iterable<EntityType<?>> getKnownEntities() {
        return ModEntityLootTableEntries.KNOWN_ENTITY_TYPES;
    }
}
