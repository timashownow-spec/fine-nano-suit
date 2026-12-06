package com.example.nanosuit.client;

import com.example.nanosuit.NanoSuitMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** Полупрозрачное зелёное окно слота нано-костюма (без текстур — рисуется кодом). */
public class NanoSuitScreen extends AbstractContainerScreen<NanoSuitMenu> {
    private static final int PANEL = 0x77002A14;
    private static final int EDGE = 0xCC00FF66;
    private static final int SLOT_BG = 0x66004D26;
    private static final int TEXT = 0x66FFAA;

    public NanoSuitScreen(NanoSuitMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        this.renderBackground(g);
        super.render(g, mx, my, pt);
        this.renderTooltip(g, mx, my);
    }

    @Override
    protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos, w = imageWidth, h = imageHeight;
        g.fill(x, y, x + w, y + h, PANEL);
        g.fill(x, y, x + w, y + 1, EDGE);
        g.fill(x, y + h - 1, x + w, y + h, EDGE);
        g.fill(x, y, x + 1, y + h, EDGE);
        g.fill(x + w - 1, y, x + w, y + h, EDGE);

        for (Slot s : menu.slots) {
            int sx = x + s.x - 1, sy = y + s.y - 1;
            g.fill(sx, sy, sx + 18, sy + 18, SLOT_BG);
            g.fill(sx, sy, sx + 18, sy + 1, EDGE);
            g.fill(sx, sy + 17, sx + 18, sy + 18, EDGE);
            g.fill(sx, sy, sx + 1, sy + 18, EDGE);
            g.fill(sx + 17, sy, sx + 18, sy + 18, EDGE);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, 8, 6, TEXT, false);
        g.drawString(font, playerInventoryTitle, 8, inventoryLabelY, TEXT, false);
    }
}
