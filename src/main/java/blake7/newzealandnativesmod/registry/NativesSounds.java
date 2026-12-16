package blake7.newzealandnativesmod.registry;

import blake7.newzealandnativesmod.NativesId;
import net.minecraft.registry.Registries;
//? if >=26.1 {
/*import net.minecraft.core.registries.BuiltInRegistries;
*///?}
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

public final class NativesSounds {
    private NativesSounds() {}

    private static final Map<String, SoundEvent> EVENTS = new HashMap<>();

    public static final String[] ALL = {
            "albatross.say",
            "bat.say",
            "falcon.say",
            "fantail.say",
            "haasts_eagle.say",
            "hoiho.say",
            "huia.say",
            "humpback_whale.say",
            "kakapo.say",
            "kea.say",
            "kereru.say",
            "kina.say",
            "king_shag.say",
            "kiwi.say",
            "kokako.say",
            "korora.say",
            "kotare.say",
            "kotuku.say",
            "kunekune.say",
            "moa.say",
            "pateke.say",
            "pukeko.say",
            "ruru.say",
            "saddleback.say",
            "sea_lion.say",
            "sea_lion.hurt",
            "takahe.say",
            "takahe.hurt",
            "tawaki.say",
            "tuatara.say",
            "tui.say",
            "wasp.say",
            "weka.say",
            "whio.say"
    };

    public static void register() {
        for (String path : ALL) register(path);
    }

    //? if fabric {
    private static void register(String path) {
        Identifier id = NativesId.of(path);
        EVENTS.put(path, Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id)));
    }
    //?}
    //? if neoforge {
    /*private static void register(String path) {
        net.minecraft.resources.ResourceLocation id =
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("newzealandnatives", path);
        EVENTS.put(path, SoundEvent.createVariableRangeEvent(id));
    }
    *///?}

    public static SoundEvent get(String species, String kind) {
        return EVENTS.get(species + "." + kind);
    }

    public static java.util.Set<String> paths() {
        return java.util.Collections.unmodifiableSet(EVENTS.keySet());
    }

    public static SoundEvent byPath(String path) {
        return EVENTS.get(path);
    }
}
