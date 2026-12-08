package com.sleepydylon.foodoverload.menu;

import com.sleepydylon.foodoverload.block.entity.StoveBlockEntity;
import com.sleepydylon.foodoverload.content.ModMenus;
import com.sleepydylon.foodoverload.kitchen.Cookware;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public class StoveMenu extends AbstractContainerMenu {

    public static final int FUEL_X = 17;
    public static final int FUEL_Y = 53;
    public static final int OUTPUT_X = 151;
    public static final int OUTPUT_Y = 17;

    private static final int PLAYER_START = StoveBlockEntity.SIZE;
    private static final int PLAYER_END = PLAYER_START + 36;

    private final Container container;
    private final ContainerData data;
    private final @Nullable StoveBlockEntity stove;

    /** Client side: values arrive from the server. */
    public StoveMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(StoveBlockEntity.SIZE), new SimpleContainerData(StoveBlockEntity.DATA_COUNT), null);
    }

    public StoveMenu(int containerId, Inventory inventory, StoveBlockEntity stove, ContainerData data) {
        this(containerId, inventory, stove, data, stove);
    }

    private StoveMenu(int containerId, Inventory inventory, Container container, ContainerData data, @Nullable StoveBlockEntity stove) {
        super(ModMenus.STOVE.get(), containerId);
        checkContainerSize(container, StoveBlockEntity.SIZE);
        checkContainerDataCount(data, StoveBlockEntity.DATA_COUNT);
        this.container = container;
        this.data = data;
        this.stove = stove;
        container.startOpen(inventory.player);

        this.addSlot(new Slot(container, StoveBlockEntity.SLOT_FUEL, FUEL_X, FUEL_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return container.canPlaceItem(StoveBlockEntity.SLOT_FUEL, stack);
            }
        });
        for (int i = 0; i < StoveBlockEntity.OUTPUT_SLOTS; i++) {
            this.addSlot(new Slot(container, StoveBlockEntity.FIRST_OUTPUT + i, OUTPUT_X, OUTPUT_Y + i * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        this.addStandardInventorySlots(inventory, 8, 84);
        this.addDataSlots(data);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        return this.stove != null && this.stove.handleButton(id);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < PLAYER_START) {
            if (!this.moveItemStackTo(stack, PLAYER_START, PLAYER_END, true)) {
                return ItemStack.EMPTY;
            }
            slot.onQuickCraft(stack, original);
        } else if (stack.has(DataComponents.COOKING_FUEL)) {
            if (!this.moveItemStackTo(stack, StoveBlockEntity.SLOT_FUEL, StoveBlockEntity.SLOT_FUEL + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (index < PLAYER_END - 9) {
            if (!this.moveItemStackTo(stack, PLAYER_END - 9, PLAYER_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stack, PLAYER_START, PLAYER_END - 9, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.container.stopOpen(player);
    }

    public boolean isLit() {
        return this.data.get(StoveBlockEntity.DATA_LIT) > 0;
    }

    public float litProgress() {
        int duration = this.data.get(StoveBlockEntity.DATA_LIT_DURATION);
        return duration <= 0 ? 0 : Math.clamp(this.data.get(StoveBlockEntity.DATA_LIT) / (float) duration, 0F, 1F);
    }

    public float cookProgress() {
        int total = this.data.get(StoveBlockEntity.DATA_TOTAL);
        int progress = this.data.get(StoveBlockEntity.DATA_PROGRESS);
        return total <= 0 || progress <= 0 ? 0 : Math.clamp(progress / (float) total, 0F, 1F);
    }

    public boolean isAvailable(int recipe) {
        int mask = this.data.get(StoveBlockEntity.DATA_AVAILABLE_LO) & 0xFFFF | (this.data.get(StoveBlockEntity.DATA_AVAILABLE_HI) & 0xFFFF) << 16;
        return recipe < 32 && (mask & 1 << recipe) != 0;
    }

    public int selectedRecipe() {
        return (short) this.data.get(StoveBlockEntity.DATA_RECIPE);
    }

    public int queued() {
        return this.data.get(StoveBlockEntity.DATA_QUEUED);
    }

    public @Nullable Cookware cookware() {
        int value = this.data.get(StoveBlockEntity.DATA_COOKWARE);
        return value <= 0 || value > Cookware.values().length ? null : Cookware.values()[value - 1];
    }
}
