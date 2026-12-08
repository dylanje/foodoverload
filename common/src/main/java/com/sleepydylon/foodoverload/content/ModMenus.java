package com.sleepydylon.foodoverload.content;

import com.sleepydylon.foodoverload.menu.StoveMenu;
import com.sleepydylon.foodoverload.platform.Services;
import com.sleepydylon.foodoverload.registry.RegEntry;
import com.sleepydylon.foodoverload.registry.Registration;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {

    public static final RegEntry<MenuType<StoveMenu>> STOVE = Registration.register(Registries.MENU, "stove",
            () -> Services.PLATFORM.createMenuType(StoveMenu::new));

    private ModMenus() {
    }

    public static void init() {
    }
}
