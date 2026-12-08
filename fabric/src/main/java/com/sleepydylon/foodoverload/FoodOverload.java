package com.sleepydylon.foodoverload;

import com.sleepydylon.foodoverload.content.Crop;
import com.sleepydylon.foodoverload.content.ModTags;
import com.sleepydylon.foodoverload.registry.Registration;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.GenerationStep;

public class FoodOverload implements ModInitializer {

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void onInitialize() {
        CommonClass.init();
        for (ResourceKey<? extends Registry<?>> key : Registration.ORDER) {
            Registry registry = BuiltInRegistries.REGISTRY.getOptional(key.identifier())
                    .orElseThrow(() -> new IllegalStateException("No registry " + key));
            Registration.registerInto(key, (id, value) -> {
                Registry.register(registry, id, value);
                if (value instanceof BlockItem blockItem) {
                    blockItem.registerBlocks(Item.BY_BLOCK, blockItem);
                }
            });
        }
        for (Crop crop : Crop.values()) {
            BiomeModifications.addFeature(BiomeSelectors.tag(ModTags.wildBiomes(crop)), GenerationStep.Decoration.VEGETAL_DECORATION,
                    ResourceKey.create(Registries.PLACED_FEATURE, Registration.id("wild_" + crop.itemName())));
        }
    }
}
