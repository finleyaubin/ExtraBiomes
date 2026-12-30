package net.winepicfin.extrabiomes.event;

import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.entity.HarpySpawner;

// See HarpySpawner's own class comment for why this is a separate per-tick routine instead of
// the standard NaturalSpawner category loop.
@Mod.EventBusSubscriber(modid = ExtraBiomes.MOD_ID)
public class HarpySpawnerHandler {
    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isClientSide()) return;
        if (event.world instanceof ServerLevel serverLevel) {
            HarpySpawner.tick(serverLevel);
        }
    }
}
