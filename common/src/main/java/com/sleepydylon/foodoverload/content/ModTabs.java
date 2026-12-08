package com.sleepydylon.foodoverload.content;

import com.sleepydylon.foodoverload.platform.Services;
import com.sleepydylon.foodoverload.registry.RegEntry;
import com.sleepydylon.foodoverload.registry.Registration;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class ModTabs {

    public static final RegEntry<CreativeModeTab> MAIN = Registration.register(Registries.CREATIVE_MODE_TAB, "main",
            () -> Services.PLATFORM.createCreativeTab(Component.translatable("itemGroup.foodoverload"),
                    () -> new ItemStack(ModItems.produce(Crop.TOMATO)),
                    () -> ModItems.all().stream().map(entry -> new ItemStack(entry.get())).toList()));

    private ModTabs() {
    }

    public static void init() {
    }
}
