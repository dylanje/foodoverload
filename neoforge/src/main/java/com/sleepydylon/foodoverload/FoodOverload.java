package com.sleepydylon.foodoverload;

import com.sleepydylon.foodoverload.registry.Registration;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(Constants.MOD_ID)
public class FoodOverload {

    public FoodOverload(IEventBus eventBus) {
        CommonClass.init();
        eventBus.addListener(FoodOverload::register);
        // Wild crops are added to biomes by data/foodoverload/neoforge/biome_modifier/*.json.
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void register(RegisterEvent event) {
        for (ResourceKey<? extends Registry<?>> key : Registration.ORDER) {
            if (event.getRegistryKey().equals(key)) {
                event.register((ResourceKey) key, helper -> Registration.registerInto(key,
                        (id, value) -> ((net.neoforged.neoforge.registries.RegisterEvent.RegisterHelper) helper).register(id, value)));
            }
        }
    }
}
