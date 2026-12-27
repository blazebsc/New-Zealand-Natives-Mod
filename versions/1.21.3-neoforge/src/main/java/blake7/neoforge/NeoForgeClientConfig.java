package blake7.neoforge;

import net.neoforged.fml.ModLoadingContext;

// Loaded only on the physical client (guarded in NeoForgeMod) so dedicated
// servers never touch Screen / NativesConfigScreen classes.
final class NeoForgeClientConfig {
    private NeoForgeClientConfig() {}

    static void register() {
        ModLoadingContext.get().registerExtensionPoint(
                net.neoforged.neoforge.client.gui.IConfigScreenFactory.class,
                () -> (container, parent) -> new blake7.client.NativesConfigScreen(parent));
    }
}
