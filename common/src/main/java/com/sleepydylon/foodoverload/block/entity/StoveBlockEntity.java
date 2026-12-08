package com.sleepydylon.foodoverload.block.entity;

import com.sleepydylon.foodoverload.block.StoveBlock;
import com.sleepydylon.foodoverload.content.ModBlockEntities;
import com.sleepydylon.foodoverload.kitchen.Cookware;
import com.sleepydylon.foodoverload.kitchen.KitchenNetwork;
import com.sleepydylon.foodoverload.kitchen.KitchenRecipes;
import com.sleepydylon.foodoverload.kitchen.StoveRecipe;
import com.sleepydylon.foodoverload.menu.StoveMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class StoveBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {

    public static final int SLOT_FUEL = 0;
    public static final int FIRST_OUTPUT = 1;
    public static final int OUTPUT_SLOTS = 3;
    public static final int SIZE = FIRST_OUTPUT + OUTPUT_SLOTS;

    public static final int DATA_LIT = 0;
    public static final int DATA_LIT_DURATION = 1;
    public static final int DATA_PROGRESS = 2;
    public static final int DATA_TOTAL = 3;
    /** Bitmask of recipes the kitchen has ingredients for, split in 16-bit halves (container data is synced as shorts). */
    public static final int DATA_AVAILABLE_LO = 4;
    public static final int DATA_AVAILABLE_HI = 5;
    public static final int DATA_RECIPE = 6;
    public static final int DATA_QUEUED = 7;
    /** 0 = nothing on the stove, else Cookware ordinal + 1. */
    public static final int DATA_COOKWARE = 8;
    public static final int DATA_COUNT = 9;

    /** Button ids sent from the GUI. */
    public static final int BUTTON_QUEUE_MANY = 100;
    public static final int BUTTON_CANCEL = 200;
    private static final int QUEUE_MANY = 8;
    private static final int MAX_QUEUE = 64;
    private static final int SCAN_INTERVAL = 10;

    private static final int[] SLOTS_UP = new int[0];
    private static final int[] SLOTS_DOWN = new int[]{1, 2, 3, 0};
    private static final int[] SLOTS_SIDES = new int[]{SLOT_FUEL};

    private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    /** Ingredients already taken from storage for the meal in progress. */
    private NonNullList<ItemStack> cooking = NonNullList.create();
    private int litTime;
    private int litDuration;
    private int progress;
    private int total;
    private int recipe = -1;
    private int queued;
    private int available;
    private int cookware;
    private int scanTimer;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            StoveBlockEntity stove = StoveBlockEntity.this;
            return switch (index) {
                case DATA_LIT -> stove.litTime;
                case DATA_LIT_DURATION -> stove.litDuration;
                case DATA_PROGRESS -> stove.progress;
                case DATA_TOTAL -> stove.total;
                case DATA_AVAILABLE_LO -> stove.available & 0xFFFF;
                case DATA_AVAILABLE_HI -> stove.available >>> 16 & 0xFFFF;
                case DATA_RECIPE -> stove.recipe;
                case DATA_QUEUED -> stove.queued;
                case DATA_COOKWARE -> stove.cookware;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            // Only the client copy is written to; the server owns these values.
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public StoveBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STOVE.get(), pos, state);
    }

    public void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        boolean wasLit = this.litTime > 0;
        boolean changed = false;
        if (this.litTime > 0) {
            this.litTime--;
        }

        Cookware onTop = Cookware.above(level, pos);
        this.cookware = onTop == null ? 0 : onTop.ordinal() + 1;
        List<StoveRecipe> recipes = KitchenRecipes.stove();
        StoveRecipe current = this.recipe >= 0 && this.recipe < recipes.size() ? recipes.get(this.recipe) : null;

        if (--this.scanTimer <= 0) {
            this.scanTimer = SCAN_INTERVAL;
            this.available = this.scanAvailable(level, pos, recipes);
        }

        // Take the next meal's ingredients from the kitchen.
        if (this.cooking.isEmpty() && this.queued > 0 && current != null && current.cookware() == onTop
                && (this.litTime > 0 || this.hasFuel()) && this.outputFits(current.makeResult())) {
            List<ItemStack> taken = KitchenNetwork.scan(level, pos).extract(current.ingredients());
            if (taken != null) {
                this.cooking.addAll(taken);
                this.progress = 0;
                this.total = current.cookTime();
                this.scanTimer = 0;
                changed = true;
            }
        }

        if (!this.cooking.isEmpty() && current != null) {
            if (current.cookware() != onTop) {
                this.progress = Math.max(0, this.progress - 2);
            } else {
                if (this.litTime <= 0 && this.hasFuel()) {
                    this.burnFuel(level);
                    changed = true;
                }
                if (this.litTime > 0) {
                    if (this.progress < this.total) {
                        this.progress++;
                    }
                    if (this.progress >= this.total && this.finish(level, pos, current)) {
                        changed = true;
                    }
                } else {
                    this.progress = Math.max(0, this.progress - 2);
                }
            }
        } else if (this.cooking.isEmpty()) {
            this.progress = 0;
        }

        boolean lit = this.litTime > 0;
        if (wasLit != lit) {
            state = state.setValue(StoveBlock.LIT, lit);
            level.setBlock(pos, state, 3);
            changed = true;
        }
        if (changed) {
            setChanged(level, pos, state);
        }
    }

    private int scanAvailable(ServerLevel level, BlockPos pos, List<StoveRecipe> recipes) {
        KitchenNetwork network = KitchenNetwork.scan(level, pos);
        int mask = 0;
        for (int i = 0; i < recipes.size() && i < 32; i++) {
            if (network.has(recipes.get(i).ingredients())) {
                mask |= 1 << i;
            }
        }
        return mask;
    }

    private boolean finish(ServerLevel level, BlockPos pos, StoveRecipe recipe) {
        ItemStack result = recipe.makeResult();
        if (!this.outputFits(result)) {
            return false;
        }
        this.insertOutput(result);
        if (recipe.returnContainers()) {
            for (ItemStack ingredient : this.cooking) {
                ItemStackTemplate remainder = ingredient.getItem().getCraftingRemainder();
                if (remainder != null) {
                    ItemStack leftover = remainder.create();
                    leftover.setCount(ingredient.getCount());
                    if (this.outputFits(leftover)) {
                        this.insertOutput(leftover);
                    } else {
                        Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, leftover);
                    }
                }
            }
        }
        this.cooking.clear();
        this.progress = 0;
        this.queued = Math.max(0, this.queued - 1);
        this.scanTimer = 0;
        level.playSound(null, pos, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.6F, 1.6F);
        return true;
    }

    private boolean hasFuel() {
        return this.items.get(SLOT_FUEL).has(DataComponents.COOKING_FUEL);
    }

    private void burnFuel(ServerLevel level) {
        ItemStack fuel = this.items.get(SLOT_FUEL);
        int burnTime = ResolvableInt.getFromItem(fuel, DataComponents.COOKING_FUEL, CookingFuel::burnTime, this.getLootContext(level), 0);
        if (burnTime <= 0) {
            return;
        }
        this.litTime = burnTime;
        this.litDuration = burnTime;
        ItemStackTemplate remainder = fuel.getItem().getCraftingRemainder();
        fuel.shrink(1);
        if (fuel.isEmpty() && remainder != null) {
            this.items.set(SLOT_FUEL, remainder.create());
        }
    }

    private boolean outputFits(ItemStack stack) {
        int left = stack.getCount();
        for (int slot = FIRST_OUTPUT; slot < SIZE && left > 0; slot++) {
            ItemStack existing = this.items.get(slot);
            if (existing.isEmpty()) {
                left -= stack.getMaxStackSize();
            } else if (ItemStack.isSameItemSameComponents(existing, stack)) {
                left -= existing.getMaxStackSize() - existing.getCount();
            }
        }
        return left <= 0;
    }

    private void insertOutput(ItemStack stack) {
        for (int slot = FIRST_OUTPUT; slot < SIZE && !stack.isEmpty(); slot++) {
            ItemStack existing = this.items.get(slot);
            if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, stack)) {
                int move = Math.min(stack.getCount(), existing.getMaxStackSize() - existing.getCount());
                existing.grow(move);
                stack.shrink(move);
            }
        }
        for (int slot = FIRST_OUTPUT; slot < SIZE && !stack.isEmpty(); slot++) {
            if (this.items.get(slot).isEmpty()) {
                this.items.set(slot, stack.split(stack.getMaxStackSize()));
            }
        }
    }

    /** Handles a click on the stove GUI. */
    public boolean handleButton(int id) {
        List<StoveRecipe> recipes = KitchenRecipes.stove();
        if (id == BUTTON_CANCEL) {
            if (this.cooking.isEmpty()) {
                this.queued = 0;
            } else {
                // The meal on the stove still finishes; nothing after it.
                this.queued = Math.min(this.queued, 1);
            }
            this.setChanged();
            return true;
        }
        int amount = id >= BUTTON_QUEUE_MANY ? QUEUE_MANY : 1;
        int index = id >= BUTTON_QUEUE_MANY ? id - BUTTON_QUEUE_MANY : id;
        if (index < 0 || index >= recipes.size() || (this.available & 1 << index) == 0) {
            return false;
        }
        if (index != this.recipe) {
            if (!this.cooking.isEmpty()) {
                return false;
            }
            this.recipe = index;
            this.queued = amount;
        } else {
            this.queued = Math.min(MAX_QUEUE, this.queued + amount);
        }
        this.setChanged();
        return true;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (this.level != null) {
            Containers.dropContents(this.level, pos, this.cooking);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.items);
        this.cooking = NonNullList.create();
        input.read("cooking", ItemStack.OPTIONAL_CODEC.listOf()).ifPresent(list -> list.stream().filter(s -> !s.isEmpty()).forEach(this.cooking::add));
        this.litTime = input.getIntOr("lit_time", 0);
        this.litDuration = input.getIntOr("lit_duration", 0);
        this.progress = input.getIntOr("progress", 0);
        this.total = input.getIntOr("total", 0);
        this.recipe = input.getIntOr("recipe", -1);
        this.queued = input.getIntOr("queued", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.store("cooking", ItemStack.OPTIONAL_CODEC.listOf(), List.copyOf(this.cooking));
        output.putInt("lit_time", this.litTime);
        output.putInt("lit_duration", this.litDuration);
        output.putInt("progress", this.progress);
        output.putInt("total", this.total);
        output.putInt("recipe", this.recipe);
        output.putInt("queued", this.queued);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.foodoverload.stove");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        this.scanTimer = 0;
        return new StoveMenu(containerId, inventory, this, this.data);
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == SLOT_FUEL && (stack.has(DataComponents.COOKING_FUEL) || stack.is(Items.BUCKET));
    }

    @Override
    public int[] getSlotsForFace(Direction direction) {
        return direction == Direction.DOWN ? SLOTS_DOWN : direction == Direction.UP ? SLOTS_UP : SLOTS_SIDES;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction direction) {
        return this.canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return slot != SLOT_FUEL || stack.is(Items.BUCKET);
    }
}
