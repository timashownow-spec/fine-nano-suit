package com.example.nanosuit.client;

import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class KeyMappings {
    private KeyMappings() {}

    public static final String CATEGORY = "key.categories.nanosuit";

    /** Включить / выключить костюм. */
    public static final KeyMapping TOGGLE = new KeyMapping("key.nanosuit.toggle", GLFW.GLFW_KEY_G, CATEGORY);
    /** Открыть окно отдельного слота. */
    public static final KeyMapping OPEN = new KeyMapping("key.nanosuit.open", GLFW.GLFW_KEY_N, CATEGORY);
}
