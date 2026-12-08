package com.sleepydylon.foodoverload.kitchen;

import com.sleepydylon.foodoverload.content.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The storage a stove can reach: fridges, cabinets and other {@code #foodoverload:kitchen_storage} blocks touching
 * the stove, or touching a run of {@code #foodoverload:kitchen} blocks that leads back to it.
 */
public final class KitchenNetwork {

    /** How far (in blocks walked) the kitchen can sprawl from the stove. */
    private static final int MAX_BLOCKS = 48;
    private static final int MAX_RADIUS = 8;

    private final List<Container> storage;

    private KitchenNetwork(List<Container> storage) {
        this.storage = storage;
    }

    public List<Container> storage() {
        return this.storage;
    }

    public static KitchenNetwork scan(Level level, BlockPos origin) {
        List<Container> found = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        seen.add(origin);
        queue.add(origin);
        int visited = 0;
        while (!queue.isEmpty() && visited < MAX_BLOCKS) {
            BlockPos pos = queue.poll();
            visited++;
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (next.distManhattan(origin) > MAX_RADIUS || !seen.add(next) || !level.isLoaded(next)) {
                    continue;
                }
                BlockState state = level.getBlockState(next);
                if (state.is(ModTags.KITCHEN_STORAGE)) {
                    BlockEntity blockEntity = level.getBlockEntity(next);
                    if (blockEntity instanceof Container container) {
                        found.add(container);
                    }
                }
                if (state.is(ModTags.KITCHEN)) {
                    queue.add(next);
                }
            }
        }
        return new KitchenNetwork(found);
    }

    /** Whether every ingredient can be taken, without taking anything. */
    public boolean has(List<Ing> ingredients) {
        return this.take(ingredients, true) != null;
    }

    /**
     * Removes the ingredients and returns what was taken, or returns null and changes nothing if something is
     * missing.
     */
    public List<ItemStack> extract(List<Ing> ingredients) {
        List<ItemStack> plan = this.take(ingredients, true);
        if (plan == null) {
            return null;
        }
        return this.take(ingredients, false);
    }

    private List<ItemStack> take(List<Ing> ingredients, boolean simulate) {
        // Remaining counts per slot so one stack is never counted for two ingredients.
        List<int[]> remaining = new ArrayList<>();
        for (Container container : this.storage) {
            int[] counts = new int[container.getContainerSize()];
            for (int slot = 0; slot < counts.length; slot++) {
                counts[slot] = container.getItem(slot).getCount();
            }
            remaining.add(counts);
        }
        List<ItemStack> taken = new ArrayList<>();
        for (Ing ingredient : ingredients) {
            int needed = ingredient.count();
            for (int c = 0; c < this.storage.size() && needed > 0; c++) {
                Container container = this.storage.get(c);
                int[] counts = remaining.get(c);
                for (int slot = 0; slot < counts.length && needed > 0; slot++) {
                    ItemStack stack = container.getItem(slot);
                    if (counts[slot] <= 0 || !ingredient.test(stack)) {
                        continue;
                    }
                    int use = Math.min(needed, counts[slot]);
                    counts[slot] -= use;
                    needed -= use;
                    if (!simulate) {
                        taken.add(container.removeItem(slot, use));
                        container.setChanged();
                    }
                }
            }
            if (needed > 0) {
                return null;
            }
        }
        return taken;
    }
}
