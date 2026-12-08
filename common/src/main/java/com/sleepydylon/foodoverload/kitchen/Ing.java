package com.sleepydylon.foodoverload.kitchen;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.jspecify.annotations.Nullable;

/**
 * One ingredient line of a kitchen recipe: an item, or any item in a tag (so tomatoes from other mods work),
 * and how many.
 */
public record Ing(Item item, @Nullable TagKey<Item> tag, int count) {

    public static Ing of(ItemLike item) {
        return new Ing(item.asItem(), null, 1);
    }

    public static Ing of(ItemLike item, int count) {
        return new Ing(item.asItem(), null, count);
    }

    /** Matches anything in {@code tag}; {@code fallback} is shown in the GUI and must be in the tag. */
    public static Ing tag(TagKey<Item> tag, ItemLike fallback, int count) {
        return new Ing(fallback.asItem(), tag, count);
    }

    public boolean test(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return this.tag != null ? stack.is(this.tag) || stack.is(this.item) : stack.is(this.item);
    }

    public Component describe() {
        Component name = this.item.getName(new ItemStack(this.item));
        return this.count > 1 ? Component.literal(this.count + "× ").append(name) : name;
    }

    @Override
    public String toString() {
        return this.count + "x " + (this.tag != null ? "#" + this.tag.location() : BuiltInRegistries.ITEM.getKey(this.item));
    }
}
