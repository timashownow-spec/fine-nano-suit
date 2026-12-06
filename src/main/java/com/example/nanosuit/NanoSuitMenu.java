package com.example.nanosuit;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Окно с одним отдельным слотом под нано-костюм + инвентарь игрока. */
public class NanoSuitMenu extends AbstractContainerMenu {
    private final Container container;

    public NanoSuitMenu(int id, Inventory inv) {
        super(NanoSuit.NANO_MENU.get(), id);
        final Player pl = inv.player;

        this.container = new SimpleContainer(1) {
            @Override
            public void setChanged() {
                super.setChanged();
                if (pl.level().isClientSide) return;
                NanoData.setStack(pl, getItem(0));
                // сняли костюм из слота — сразу выключаем
                if (!(getItem(0).getItem() instanceof NanoSuitItem) && NanoData.isActive(pl)) {
                    NanoData.setActive(pl, false);
                    SuitEffects.apply(pl, false);
                    if (pl instanceof ServerPlayer sp) NetworkHandler.sync(sp);
                }
            }
        };
        if (!pl.level().isClientSide) {
            this.container.setItem(0, NanoData.getStack(pl));
        }

        this.addSlot(new Slot(container, 0, 80, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof NanoSuitItem;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                this.addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
        for (int col = 0; col < 9; col++)
            this.addSlot(new Slot(inv, col, 8 + col * 18, 142));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack s = slot.getItem();
            result = s.copy();
            if (index == 0) {
                if (!this.moveItemStackTo(s, 1, this.slots.size(), true)) return ItemStack.EMPTY;
            } else if (s.getItem() instanceof NanoSuitItem) {
                if (!this.moveItemStackTo(s, 0, 1, false)) return ItemStack.EMPTY;
            } else {
                return ItemStack.EMPTY;
            }
            if (s.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
