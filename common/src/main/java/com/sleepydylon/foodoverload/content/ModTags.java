package com.sleepydylon.foodoverload.content;

import com.sleepydylon.foodoverload.registry.Registration;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

public final class ModTags {

    /** Blocks a kitchen connects through (cabinets, fridges, stoves, counters). */
    public static final TagKey<Block> KITCHEN = TagKey.create(Registries.BLOCK, Registration.id("kitchen"));
    /** Blocks whose inventory a stove can cook from. */
    public static final TagKey<Block> KITCHEN_STORAGE = TagKey.create(Registries.BLOCK, Registration.id("kitchen_storage"));

    public static final TagKey<Item> KNIVES = common("tools/knife");
    public static final TagKey<Item> MILK = common("drinks/milk");
    public static final TagKey<Item> EGGS = common("eggs");
    public static final TagKey<Item> CARROTS = common("crops/carrot");
    public static final TagKey<Item> POTATOES = common("crops/potato");

    private ModTags() {
    }

    /** c:crops/&lt;name&gt;, the shared tag other food mods use for the same crop. */
    public static TagKey<Item> cropTag(Crop crop) {
        return common("crops/" + crop.itemName());
    }

    /** Biomes where a crop grows wild. */
    public static TagKey<Biome> wildBiomes(Crop crop) {
        return TagKey.create(Registries.BIOME, Registration.id("has_wild_" + crop.itemName()));
    }

    private static TagKey<Item> common(String path) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", path));
    }
}
