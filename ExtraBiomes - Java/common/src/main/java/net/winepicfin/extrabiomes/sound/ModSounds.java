package net.winepicfin.extrabiomes.sound;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import dev.architectury.registry.registries.DeferredRegister;
import net.minecraft.core.Registry;
import dev.architectury.registry.registries.RegistrySupplier;
import net.winepicfin.extrabiomes.ExtraBiomes;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ExtraBiomes.MOD_ID, Registry.SOUND_EVENT_REGISTRY);

    // Ported straight from Bedrock's mob.hoppleshroom.jump sound definition.
    public static final RegistrySupplier<SoundEvent> HOPPLESHROOM_JUMP = registerSound("mob.hoppleshroom.jump");
    // Ported from Bedrock's mob.puckoo.ambient/mob.puckoo.cry sound definitions.
    public static final RegistrySupplier<SoundEvent> PUCKOO_AMBIENT = registerSound("mob.puckoo.ambient");
    public static final RegistrySupplier<SoundEvent> PUCKOO_CRY = registerSound("mob.puckoo.cry");
    public static final RegistrySupplier<SoundEvent> TREEFROG_AMBIENT = registerSound("mob.treefrog.ambient");
    public static final RegistrySupplier<SoundEvent> MUSIC_BIOME_CRYSTAL_VALLEY = registerSound("music.overworld.crystal_valley");

    private static RegistrySupplier<SoundEvent> registerSound(String name) {
        return SOUND_EVENTS.register(name, () -> new SoundEvent(
                new ResourceLocation(ExtraBiomes.MOD_ID, name)));
    }

    public static void register() {
        SOUND_EVENTS.register();
    }
}
