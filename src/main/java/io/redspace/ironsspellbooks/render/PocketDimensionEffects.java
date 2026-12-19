package io.redspace.ironsspellbooks.render;

/**
 * Legacy dimension special effects were removed in Minecraft 26.3.
 * The pocket-dimension skybox must be re-registered through NeoForge's
 * CustomSkyboxRenderer pipeline; the old immediate-mode renderer is retained
 * in its backup until that visual port is complete.
 */
public final class PocketDimensionEffects {
    private PocketDimensionEffects() {}
}
