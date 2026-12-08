package com.sleepydylon.foodoverload.content;

import com.sleepydylon.foodoverload.registry.RegEntry;
import com.sleepydylon.foodoverload.registry.Registration;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public final class ModItems {

    /** Everything, in creative tab order. */
    private static final List<RegEntry<? extends Item>> ALL = new ArrayList<>();
    private static final Map<Crop, RegEntry<Item>> PRODUCE = new EnumMap<>(Crop.class);

    // Kitchen
    public static final RegEntry<Item> KNIFE = item("knife", Item::new, () -> new Item.Properties().sword(ToolMaterial.IRON, 0.5F, -2.0F));
    public static final RegEntry<BlockItem> CUTTING_BOARD = block(ModBlocks.CUTTING_BOARD);
    public static final RegEntry<BlockItem> STOVE = block(ModBlocks.STOVE);
    public static final RegEntry<BlockItem> POT = block(ModBlocks.POT);
    public static final RegEntry<BlockItem> PAN = block(ModBlocks.PAN);
    public static final RegEntry<BlockItem> FRIDGE = block(ModBlocks.FRIDGE);
    public static final RegEntry<BlockItem> CABINET = block(ModBlocks.CABINET);

    // Dairy
    public static final RegEntry<Item> MILK_BOTTLE = item("milk_bottle", Item::new, () -> new Item.Properties()
            .craftRemainder(Items.GLASS_BOTTLE).component(net.minecraft.core.component.DataComponents.CONSUMABLE, Consumables.MILK_BUCKET)
            .usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16));

    static {
        for (Crop crop : Crop.values()) {
            PRODUCE.put(crop, item(crop.itemName(), p -> new BlockItem(ModBlocks.crop(crop), p), () -> {
                Item.Properties properties = new Item.Properties().useItemDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM);
                return crop.food() != null ? properties.food(crop.food()).villagerFood(1) : properties;
            }));
        }
    }

    // Prepared ingredients
    public static final RegEntry<Item> BACON = food("bacon", 1, 0.1F, 64);
    public static final RegEntry<Item> COOKED_BACON = food("cooked_bacon", 4, 0.6F, 64);
    public static final RegEntry<Item> POTATO_SLICES = food("potato_slices", 1, 0.2F, 64);

    // Meals
    public static final RegEntry<Item> FRIED_EGG = food("fried_egg", 4, 0.5F, 64);
    public static final RegEntry<Item> OMELETTE = food("omelette", 8, 0.7F, 64);
    public static final RegEntry<Item> FRIES = food("fries", 6, 0.5F, 64);
    public static final RegEntry<Item> PEPPER_STEAK = food("pepper_steak", 10, 0.8F, 64);
    public static final RegEntry<Item> TOMATO_SOUP = bowl("tomato_soup", 8, 0.6F);
    public static final RegEntry<Item> CHILI = bowl("chili", 10, 0.8F);
    public static final RegEntry<Item> COOKED_RICE = bowl("cooked_rice", 6, 0.5F);
    public static final RegEntry<Item> VEGETABLE_STEW = bowl("vegetable_stew", 10, 0.6F);
    public static final RegEntry<Item> SALAD = bowl("salad", 6, 0.5F);
    public static final RegEntry<Item> BLT = food("blt", 12, 0.8F, 64);
    public static final RegEntry<Item> HOT_CHOCOLATE = item("hot_chocolate", Item::new, () -> new Item.Properties()
            .food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.4F).alwaysEdible().build(), Consumables.defaultDrink().build())
            .usingConvertsTo(Items.GLASS_BOTTLE).craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final RegEntry<Item> STRAWBERRY_JAM = item("strawberry_jam", Item::new, () -> new Item.Properties()
            .food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.3F).build(), Consumables.defaultDrink().build())
            .usingConvertsTo(Items.GLASS_BOTTLE).craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));

    private ModItems() {
    }

    public static Item produce(Crop crop) {
        return PRODUCE.get(crop).get();
    }

    public static List<RegEntry<? extends Item>> all() {
        return Collections.unmodifiableList(ALL);
    }

    public static void init() {
    }

    private static RegEntry<Item> food(String name, int nutrition, float saturation, int stack) {
        return item(name, Item::new, () -> new Item.Properties().stacksTo(stack)
                .food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build()));
    }

    private static RegEntry<Item> bowl(String name, int nutrition, float saturation) {
        return item(name, Item::new, () -> new Item.Properties().stacksTo(1)
                .food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build())
                .usingConvertsTo(Items.BOWL));
    }

    private static <B extends Block> RegEntry<BlockItem> block(RegEntry<B> block) {
        return item(block.id().getPath(), p -> new BlockItem(block.get(), p), () -> new Item.Properties().useBlockDescriptionPrefix());
    }

    private static <I extends Item> RegEntry<I> item(String name, Function<Item.Properties, I> factory, Supplier<Item.Properties> properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Registration.id(name));
        RegEntry<I> entry = Registration.register(Registries.ITEM, name, () -> factory.apply(properties.get().setId(key)));
        ALL.add(entry);
        return entry;
    }
}
