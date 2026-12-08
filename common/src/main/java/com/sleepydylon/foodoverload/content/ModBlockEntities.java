package com.sleepydylon.foodoverload.content;

import com.sleepydylon.foodoverload.block.entity.CuttingBoardBlockEntity;
import com.sleepydylon.foodoverload.block.entity.KitchenStorageBlockEntity;
import com.sleepydylon.foodoverload.block.entity.StoveBlockEntity;
import com.sleepydylon.foodoverload.registry.RegEntry;
import com.sleepydylon.foodoverload.registry.Registration;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Set;

public final class ModBlockEntities {

    public static final RegEntry<BlockEntityType<KitchenStorageBlockEntity>> KITCHEN_STORAGE = Registration.register(Registries.BLOCK_ENTITY_TYPE,
            "kitchen_storage", () -> new BlockEntityType<>(KitchenStorageBlockEntity::new, Set.of(ModBlocks.CABINET.get(), ModBlocks.FRIDGE.get())));
    public static final RegEntry<BlockEntityType<StoveBlockEntity>> STOVE = Registration.register(Registries.BLOCK_ENTITY_TYPE,
            "stove", () -> new BlockEntityType<>(StoveBlockEntity::new, Set.of(ModBlocks.STOVE.get())));
    public static final RegEntry<BlockEntityType<CuttingBoardBlockEntity>> CUTTING_BOARD = Registration.register(Registries.BLOCK_ENTITY_TYPE,
            "cutting_board", () -> new BlockEntityType<>(CuttingBoardBlockEntity::new, Set.of(ModBlocks.CUTTING_BOARD.get())));

    private ModBlockEntities() {
    }

    public static void init() {
    }
}
