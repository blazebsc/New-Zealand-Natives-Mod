package blake7.newzealandnativesmod;

import net.minecraft.util.Identifier;

// Central id factory, so id construction lives in one place instead of
// at 300+ call sites.
public final class NativesId {
    private NativesId() {}

    public static final String NAMESPACE = "newzealandnatives";

    public static Identifier of(String path) {
        return Identifier.of(NAMESPACE, path);
    }
}
