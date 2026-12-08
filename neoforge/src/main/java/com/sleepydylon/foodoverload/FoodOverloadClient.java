package com.sleepydylon.foodoverload;

import com.sleepydylon.foodoverload.client.CuttingBoardRenderer;
import com.sleepydylon.foodoverload.client.StoveScreen;
import com.sleepydylon.foodoverload.content.ModBlockEntities;
import com.sleepydylon.foodoverload.content.ModMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public final class FoodOverloadClient {

    private FoodOverloadClient() {
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.STOVE.get(), StoveScreen::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.CUTTING_BOARD.get(), CuttingBoardRenderer::new);
    }
}
