package com.sleepydylon.foodoverload.kitchen;

import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Supplier;

/**
 * A meal cooked on the stove. {@code returnContainers} gives back what ingredients leave behind (a glass bottle from
 * milk), unless the meal is served in that container itself.
 */
public record StoveRecipe(String name, Cookware cookware, List<Ing> ingredients, Supplier<ItemStack> result, int cookTime,
                          boolean returnContainers) {

    public ItemStack makeResult() {
        return this.result.get().copy();
    }
}
