/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.util.platform.services;

public interface IPlatformHelper {
    /**
     * Gets the name of the current platform
     *
     * @return The name of the current platform.
     */
    String getPlatformName();

    /**
     * Checks if a mod with the given id is loaded.
     *
     * @param modId The mod to check if it is loaded.
     * @return True if the mod is loaded, false otherwise.
     */
    boolean isModLoaded(String modId);

    /**
     * Checks if a mod with the given id is loading.
     * <p>
     * Unlike {@link #isModLoaded(String)}, this can be used before mods are loaded (e.g. in mixin plugins).
     *
     * @param modId The mod to check if it is loading.
     * @return True if the mod is loading or loaded, false otherwise.
     */
    boolean isModLoading(String modId);

    /**
     * Check if the game is currently in a development environment.
     *
     * @return True if in a development environment, false otherwise.
     */
    boolean isDevelopmentEnvironment();

    boolean isClientEnvironment();
}
