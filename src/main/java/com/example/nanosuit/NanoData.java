package com.example.nanosuit;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Хранение отдельного слота и состояния костюма в persistent data игрока. */
public final class NanoData {
    public static final String ROOT = "nanosuit";

    private NanoData() {}

    private static CompoundTag tag(Player p) {
        CompoundTag data = p.getPersistentData();
        if (!data.contains(ROOT)) data.put(ROOT, new CompoundTag());
        return data.getCompound(ROOT);
    }

    public static ItemStack getStack(Player p) {
        CompoundTag t = tag(p);
        return t.contains("slot") ? ItemStack.of(t.getCompound("slot")) : ItemStack.EMPTY;
    }

    public static void setStack(Player p, ItemStack s) {
        tag(p).put("slot", s.save(new CompoundTag()));
    }

    public static boolean isActive(Player p) {
        return tag(p).getBoolean("active");
    }

    public static void setActive(Player p, boolean active) {
        tag(p).putBoolean("active", active);
    }

    public static boolean hasSuit(Player p) {
        return getStack(p).getItem() instanceof NanoSuitItem;
    }
}
