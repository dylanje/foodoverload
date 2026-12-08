package com.sleepydylon.foodoverload.content;

import com.sleepydylon.foodoverload.block.CookwareBlock;
import com.sleepydylon.foodoverload.block.CuttingBoardBlock;
import com.sleepydylon.foodoverload.block.FoodCropBlock;
import com.sleepydylon.foodoverload.block.KitchenStorageBlock;
import com.sleepydylon.foodoverload.block.StoveBlock;
import com.sleepydylon.foodoverload.kitchen.Cookware;
import com.sleepydylon.foodoverload.registry.RegEntry;
import com.sleepydylon.foodoverload.registry.Registration;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public final class ModBlocks {

    private static final Map<Crop, RegEntry<FoodCropBlock>> CROPS = new EnumMap<>(Crop.class);

    static {
        for (Crop crop : Crop.values()) {
            CROPS.put(crop, register(crop.blockName(), p -> new FoodCropBlock(crop, p), () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.POPPED)));
        }
    }

    public static final RegEntry<KitchenStorageBlock> CABINET = register("cabinet", p -> new KitchenStorageBlock(KitchenStorageBlock.Kind.CABINET, p),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD).ignitedByLava());
    public static final RegEntry<KitchenStorageBlock> FRIDGE = register("fridge", p -> new KitchenStorageBlock(KitchenStorageBlock.Kind.FRIDGE, p),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(3.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    public static final RegEntry<StoveBlock> STOVE = register("stove", StoveBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5F).sound(SoundType.METAL).requiresCorrectToolForDrops()
                    .lightLevel(state -> state.getValue(StoveBlock.LIT) ? 13 : 0));
    public static final RegEntry<CookwareBlock> POT = register("pot", p -> new CookwareBlock(Cookware.POT, p),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.5F).sound(SoundType.LANTERN).noOcclusion().pushReaction(PushReaction.POPPED));
    public static final RegEntry<CookwareBlock> PAN = register("pan", p -> new CookwareBlock(Cookware.PAN, p),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.5F).sound(SoundType.LANTERN).noOcclusion().pushReaction(PushReaction.POPPED));
    public static final RegEntry<CuttingBoardBlock> CUTTING_BOARD = register("cutting_board", CuttingBoardBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0F).sound(SoundType.WOOD).noOcclusion().ignitedByLava());

    private ModBlocks() {
    }

    public static FoodCropBlock crop(Crop crop) {
        return CROPS.get(crop).get();
    }

    public static void init() {
    }

    private static <B extends Block> RegEntry<B> register(String name, Function<BlockBehaviour.Properties, B> factory,
                                                          Supplier<BlockBehaviour.Properties> properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Registration.id(name));
        return Registration.register(Registries.BLOCK, name, () -> factory.apply(properties.get().setId(key)));
    }
}
