package com.sleepydylon.foodoverload;

import com.sleepydylon.foodoverload.client.CuttingBoardRenderer;
import com.sleepydylon.foodoverload.client.StoveScreen;
import com.sleepydylon.foodoverload.content.ModBlockEntities;
import com.sleepydylon.foodoverload.content.ModMenus;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.client.gui.screens.MenuScreens;

public class FoodOverloadClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        MenuScreens.register(ModMenus.STOVE.get(), StoveScreen::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.CUTTING_BOARD.get(), CuttingBoardRenderer::new);
    }
}
