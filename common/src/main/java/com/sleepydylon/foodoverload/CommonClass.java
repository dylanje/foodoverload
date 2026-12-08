package com.sleepydylon.foodoverload;

import com.sleepydylon.foodoverload.content.ModBlockEntities;
import com.sleepydylon.foodoverload.content.ModBlocks;
import com.sleepydylon.foodoverload.content.ModItems;
import com.sleepydylon.foodoverload.content.ModMenus;
import com.sleepydylon.foodoverload.content.ModTabs;

/** Shared startup. Loaders call {@link #init()} first, then register everything it declared. */
public class CommonClass {

    public static void init() {
        // Touch each holder class so its entries are queued for registration.
        ModBlocks.init();
        ModItems.init();
        ModBlockEntities.init();
        ModMenus.init();
        ModTabs.init();
    }
}
