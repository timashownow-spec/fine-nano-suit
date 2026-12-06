package com.example.nanosuit.client;

import com.example.nanosuit.ClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/** Полупрозрачный зелёный HUD, виден только пока костюм активен. */
public final class NanoHud {
    private NanoHud() {}

    public static final IGuiOverlay OVERLAY = (gui, g, partialTick, w, h) -> {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.hideGui || !ClientState.isActive(p.getUUID())) return;

        // лёгкий зелёный оттенок экрана с «дыханием»; при сборке костюма - заметная вспышка
        float prog = ClientState.progress(p.getUUID());
        double pulse = 0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 600.0);
        double flash = prog < 1.0F ? 40.0 * (1.0 - prog) : 0.0;
        int tint = ((int) (14 + 10 * pulse + flash) << 24) | 0x0000FF66;
        g.fill(0, 0, w, h, tint);

        final int c = 0xAA00FF66;   // линии
        final int dim = 0x55003D1E; // подложка
        final int len = 24, t = 2, m = 6;

        // угловые скобки
        g.fill(m, m, m + len, m + t, c);                 g.fill(m, m, m + t, m + len, c);
        g.fill(w - m - len, m, w - m, m + t, c);         g.fill(w - m - t, m, w - m, m + len, c);
        g.fill(m, h - m - t, m + len, h - m, c);         g.fill(m, h - m - len, m + t, h - m, c);
        g.fill(w - m - len, h - m - t, w - m, h - m, c); g.fill(w - m - t, h - m - len, w - m, h - m, c);

        // панель статуса
        int x = 14, y = 14, pw = 130;
        g.fill(x - 4, y - 4, x + pw + 4, y + 50, dim);
        g.fill(x - 4, y - 4, x + pw + 4, y - 3, c);
        String title = prog < 1.0F
                ? "NANO SUIT // ASSEMBLING " + (int) (prog * 100.0F) + "%"
                : "NANO SUIT // ONLINE";
        g.drawString(mc.font, title, x, y, 0xCC66FFAA, false);

        float hp = Math.min(1f, p.getHealth() / Math.max(1f, p.getMaxHealth()));
        bar(g, x, y + 14, pw, 6, hp, 0xCC00FF66, dim);

        float armor = Math.min(1f, p.getArmorValue() / 30f);
        bar(g, x, y + 26, pw, 6, armor, 0xCC66FFE0, dim);

        g.drawString(mc.font, "HP " + (int) p.getHealth() + "   ARM " + p.getArmorValue(),
                x, y + 36, 0xAA66FFAA, false);
    };

    private static void bar(net.minecraft.client.gui.GuiGraphics g, int x, int y, int w, int h,
                            float frac, int color, int bg) {
        g.fill(x, y, x + w, y + h, bg);
        g.fill(x, y, x + (int) (w * frac), y + h, color);
    }
}
