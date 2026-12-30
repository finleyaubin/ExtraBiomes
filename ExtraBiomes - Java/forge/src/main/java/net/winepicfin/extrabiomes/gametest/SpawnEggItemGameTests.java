package net.winepicfin.extrabiomes.gametest;

import com.mojang.logging.LogUtils;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.gametest.shared.GameTestAssertions;
import net.winepicfin.extrabiomes.item.ModItems;
import org.slf4j.Logger;

import java.util.List;

// Needs the live registered items: an Item can't be constructed in a plain unit test.
@GameTestHolder(ExtraBiomes.MOD_ID)
@PrefixGameTestTemplate(false)
public class SpawnEggItemGameTests {
    private static final Logger LOGGER = LogUtils.getLogger();

    @GameTest(template = "empty")
    public static void everySpawnEggResolvesItsEntityType(GameTestHelper helper) {
        LOGGER.info("[SpawnEggItemGameTests] everySpawnEggResolvesItsEntityType: starting");
        List<Item> spawnEggs = List.of(
                ModItems.PUCKOO_SPAWN_EGG.get(),
                ModItems.WORM_SPAWN_EGG.get(),
                ModItems.TREEFROG_SPAWN_EGG.get(),
                ModItems.HOPPLESHROOM_SPAWN_EGG.get(),
                ModItems.GIANT_TORTOISE_SPAWN_EGG.get(),
                ModItems.JELLYFISH_SPAWN_EGG.get(),
                ModItems.PIRANHA_SPAWN_EGG.get(),
                ModItems.HARPY_SPAWN_EGG.get());

        for (Item item : spawnEggs) {
            LOGGER.info("[SpawnEggItemGameTests] checking {}", item);
            GameTestAssertions.assertTrue(helper, item instanceof ForgeSpawnEggItem, item + " is not a ForgeSpawnEggItem");
            // getType(null) is the other path documented on that class - the tag-less fallback
            // vanilla's own crafting/inventory code exercises constantly (e.g. rendering the item
            // in a creative tab, which needs an EntityType to pick the egg's overlay color).
            GameTestAssertions.assertTrue(helper, ((SpawnEggItem) item).getType(null) != null,
                    item + "#getType(null) returned null");
            // Regression coverage for the pick-block fix: ForgeSpawnEggItem.fromEntityType() is what
            // IForgeEntity#getPickedResult falls back to, so it must actually resolve back to this egg.
            EntityType<?> type = ((SpawnEggItem) item).getType(null);
            GameTestAssertions.assertTrue(helper, ForgeSpawnEggItem.fromEntityType(type) == item,
                    "ForgeSpawnEggItem.fromEntityType(" + type + ") did not resolve back to " + item);
        }

        LOGGER.info("[SpawnEggItemGameTests] everySpawnEggResolvesItsEntityType: passed");
        helper.succeed();
    }
}
