package com.sleepydylon.foodoverload.kitchen;

import com.sleepydylon.foodoverload.content.Crop;
import com.sleepydylon.foodoverload.content.ModItems;
import com.sleepydylon.foodoverload.content.ModTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Stove and cutting board recipes. Defined in code for milestone 1 so client and server share them without a sync
 * packet; ingredients use c: tags so other mods' crops count.
 */
public final class KitchenRecipes {

    public record CuttingRecipe(Ing input, Supplier<ItemStack> result) {
    }

    private static @Nullable List<StoveRecipe> stove;
    private static @Nullable List<CuttingRecipe> cutting;

    private KitchenRecipes() {
    }

    /** Index in this list is the recipe's button id in the stove GUI, so only append. */
    public static List<StoveRecipe> stove() {
        if (stove == null) {
            List<StoveRecipe> list = new ArrayList<>();
            // Pan
            list.add(pan("cooked_bacon", ModItems.COOKED_BACON.get(), 1, 100, Ing.of(ModItems.BACON.get())));
            list.add(pan("fried_egg", ModItems.FRIED_EGG.get(), 1, 100, Ing.tag(ModTags.EGGS, Items.EGG, 1)));
            list.add(pan("omelette", ModItems.OMELETTE.get(), 1, 200,
                    Ing.tag(ModTags.EGGS, Items.EGG, 2), Ing.tag(ModTags.MILK, ModItems.MILK_BOTTLE.get(), 1), crop(Crop.ONION, 1)));
            list.add(pan("fries", ModItems.FRIES.get(), 1, 150, Ing.of(ModItems.POTATO_SLICES.get(), 2)));
            list.add(pan("pepper_steak", ModItems.PEPPER_STEAK.get(), 1, 200,
                    Ing.of(Items.BEEF), crop(Crop.BELL_PEPPER, 1), crop(Crop.PEPPERCORN, 1)));
            // Pot
            list.add(pot("tomato_soup", ModItems.TOMATO_SOUP.get(), 200,
                    crop(Crop.TOMATO, 2), crop(Crop.ONION, 1), crop(Crop.GARLIC, 1), Ing.of(Items.BOWL)));
            list.add(pot("chili", ModItems.CHILI.get(), 300,
                    Ing.of(Items.BEEF), crop(Crop.CHILI_PEPPER, 1), crop(Crop.TOMATO, 1), crop(Crop.ONION, 1), Ing.of(Items.BOWL)));
            list.add(pot("cooked_rice", ModItems.COOKED_RICE.get(), 200, crop(Crop.RICE, 2), Ing.of(Items.BOWL)));
            list.add(pot("vegetable_stew", ModItems.VEGETABLE_STEW.get(), 300,
                    crop(Crop.CABBAGE, 1), Ing.tag(ModTags.CARROTS, Items.CARROT, 1), Ing.tag(ModTags.POTATOES, Items.POTATO, 1),
                    crop(Crop.ONION, 1), Ing.of(Items.BOWL)));
            // Served in the milk's own bottle, so the bottle is not handed back.
            list.add(new StoveRecipe("hot_chocolate", Cookware.POT,
                    List.of(Ing.tag(ModTags.MILK, ModItems.MILK_BOTTLE.get(), 1), Ing.of(Items.COCOA_BEANS), Ing.of(Items.SUGAR)),
                    () -> new ItemStack(ModItems.HOT_CHOCOLATE.get()), 150, false));
            list.add(pot("strawberry_jam", ModItems.STRAWBERRY_JAM.get(), 300,
                    crop(Crop.STRAWBERRY, 3), Ing.of(Items.SUGAR), Ing.of(Items.GLASS_BOTTLE)));
            stove = List.copyOf(list);
        }
        return stove;
    }

    public static List<CuttingRecipe> cutting() {
        if (cutting == null) {
            cutting = List.of(
                    new CuttingRecipe(Ing.of(Items.PORKCHOP), () -> new ItemStack(ModItems.BACON.get(), 3)),
                    new CuttingRecipe(Ing.tag(ModTags.POTATOES, Items.POTATO, 1), () -> new ItemStack(ModItems.POTATO_SLICES.get(), 2)));
        }
        return cutting;
    }

    public static @Nullable CuttingRecipe cuttingFor(ItemStack stack) {
        for (CuttingRecipe recipe : cutting()) {
            if (recipe.input().test(stack)) {
                return recipe;
            }
        }
        return null;
    }

    private static Ing crop(Crop crop, int count) {
        return Ing.tag(ModTags.cropTag(crop), ModItems.produce(crop), count);
    }

    private static StoveRecipe pan(String name, Item result, int count, int time, Ing... ingredients) {
        return new StoveRecipe(name, Cookware.PAN, List.of(ingredients), () -> new ItemStack(result, count), time, true);
    }

    private static StoveRecipe pot(String name, Item result, int time, Ing... ingredients) {
        return new StoveRecipe(name, Cookware.POT, List.of(ingredients), () -> new ItemStack(result), time, true);
    }
}
