package com.sleepydylon.foodoverload.content;

import net.minecraft.world.food.FoodProperties;
import org.jspecify.annotations.Nullable;

/**
 * Every crop the mod adds. Each grows from its own produce (like carrots), and grows wild in the biomes
 * listed in data/foodoverload/tags/worldgen/biome/has_wild_&lt;name&gt;.json.
 */
public enum Crop {
    TOMATO("tomato", true, food(3, 0.3F)),
    LETTUCE("lettuce", false, food(2, 0.3F)),
    ONION("onion", false, food(2, 0.3F)),
    GARLIC("garlic", false, food(1, 0.3F)),
    CABBAGE("cabbage", false, food(3, 0.4F)),
    BELL_PEPPER("bell_pepper", true, food(3, 0.3F)),
    CHILI_PEPPER("chili_pepper", true, food(2, 0.3F)),
    PEPPERCORN("peppercorn", true, null),
    STRAWBERRY("strawberry", true, food(2, 0.4F)),
    RICE("rice", false, null);

    private final String name;
    private final boolean regrows;
    private final @Nullable FoodProperties food;

    Crop(String name, boolean regrows, @Nullable FoodProperties food) {
        this.name = name;
        this.regrows = regrows;
        this.food = food;
    }

    /** Item id, also the produce's name. */
    public String itemName() {
        return this.name;
    }

    /** Block id of the planted crop. */
    public String blockName() {
        return this.name + "_crop";
    }

    /** Picked by right-click when ripe, and grows back, like sweet berries. */
    public boolean regrows() {
        return this.regrows;
    }

    public @Nullable FoodProperties food() {
        return this.food;
    }

    private static FoodProperties food(int nutrition, float saturation) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
    }
}
