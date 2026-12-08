package com.sleepydylon.foodoverload.test;

import com.sleepydylon.foodoverload.block.FoodCropBlock;
import com.sleepydylon.foodoverload.block.entity.CuttingBoardBlockEntity;
import com.sleepydylon.foodoverload.block.entity.KitchenStorageBlockEntity;
import com.sleepydylon.foodoverload.block.entity.StoveBlockEntity;
import com.sleepydylon.foodoverload.client.StoveScreen;
import com.sleepydylon.foodoverload.content.Crop;
import com.sleepydylon.foodoverload.content.ModBlocks;
import com.sleepydylon.foodoverload.content.ModItems;
import com.sleepydylon.foodoverload.kitchen.KitchenNetwork;
import com.sleepydylon.foodoverload.kitchen.KitchenRecipes;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.atomic.AtomicReference;

/** Builds a small kitchen in a fresh world and checks the whole loop: milk, chopping, cooking from the fridge. */
public class KitchenClientGameTest implements FabricClientGameTest {

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            AtomicReference<BlockPos> stovePos = new AtomicReference<>();

            world.getServer().runCommand("gamemode creative @a");
            world.getServer().runCommand("time set noon");
            world.getServer().runOnServer(server -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                BlockPos base = player.blockPosition().relative(Direction.NORTH, 3);
                stovePos.set(base);
                // Kitchen: fridge | stove (pot on top) | cabinet, with a cutting board on the cabinet.
                level.setBlockAndUpdate(base, ModBlocks.STOVE.get().defaultBlockState().setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, Direction.SOUTH));
                level.setBlockAndUpdate(base.above(), ModBlocks.POT.get().defaultBlockState());
                level.setBlockAndUpdate(base.west(), ModBlocks.FRIDGE.get().defaultBlockState().setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, Direction.SOUTH));
                level.setBlockAndUpdate(base.east(), ModBlocks.CABINET.get().defaultBlockState().setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, Direction.SOUTH));
                level.setBlockAndUpdate(base.east().east(), ModBlocks.CABINET.get().defaultBlockState().setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, Direction.SOUTH));
                level.setBlockAndUpdate(base.east().above(), ModBlocks.CUTTING_BOARD.get().defaultBlockState());

                KitchenStorageBlockEntity fridge = (KitchenStorageBlockEntity) level.getBlockEntity(base.west());
                fridge.setItem(0, new ItemStack(ModItems.produce(Crop.TOMATO), 4));
                fridge.setItem(1, new ItemStack(ModItems.produce(Crop.ONION), 2));
                fridge.setItem(2, new ItemStack(ModItems.MILK_BOTTLE.get(), 2));
                // The far cabinet is only reachable through the near one.
                KitchenStorageBlockEntity farCabinet = (KitchenStorageBlockEntity) level.getBlockEntity(base.east().east());
                farCabinet.setItem(0, new ItemStack(ModItems.produce(Crop.GARLIC), 2));
                farCabinet.setItem(1, new ItemStack(Items.BOWL, 4));
                StoveBlockEntity stove = (StoveBlockEntity) level.getBlockEntity(base);
                stove.setItem(StoveBlockEntity.SLOT_FUEL, new ItemStack(Items.COAL, 4));

                check(KitchenNetwork.scan(level, base).storage().size() == 3, "stove should reach fridge and both cabinets");
                check(KitchenNetwork.scan(level, base).has(KitchenRecipes.stove().get(5).ingredients()), "kitchen should have tomato soup ingredients");

                // Milk a cow into a glass bottle.
                Cow cow = EntityTypes.COW.create(level, EntitySpawnReason.COMMAND);
                cow.setPos(Vec3.atCenterOf(base.south(2).east(3)));
                level.addFreshEntity(cow);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
                player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                cow.mobInteract(player, InteractionHand.MAIN_HAND);
                check(player.getMainHandItem().is(ModItems.MILK_BOTTLE.get()), "cow should fill the bottle with milk, got " + player.getMainHandItem());
                player.setGameMode(net.minecraft.world.level.GameType.CREATIVE);

                // Chop a porkchop into bacon.
                CuttingBoardBlockEntity board = (CuttingBoardBlockEntity) level.getBlockEntity(base.east().above());
                board.setItem(new ItemStack(Items.PORKCHOP));
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.KNIFE.get()));
                BlockState boardState = level.getBlockState(base.east().above());
                boardState.useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND,
                        new BlockHitResult(Vec3.atCenterOf(base.east().above()), Direction.UP, base.east().above(), false));
                check(board.item().isEmpty(), "porkchop should be cut");
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

                // A wild tomato placed by world generation survives on grass and drops tomatoes.
                level.setBlockAndUpdate(base.south(2).west(2).below(), Blocks.GRASS_BLOCK.defaultBlockState());
                FoodCropBlock tomato = ModBlocks.crop(Crop.TOMATO);
                level.setBlockAndUpdate(base.south(2).west(2), tomato.wildState());
                check(tomato.wildState().canSurvive(level, base.south(2).west(2)), "wild tomato should be able to grow on grass");
            });
            BlockPos base = stovePos.get();
            // Face north toward the kitchen, with a wild strawberry patch beside it.
            world.getServer().runCommand("tp @a %d %d %d 180 25".formatted(base.getX(), base.getY() + 1, base.getZ() + 5));
            world.getServer().runCommand("place feature foodoverload:wild_strawberry %d %d %d".formatted(base.getX() - 5, base.getY(), base.getZ() + 1));
            context.waitTicks(20);
            world.getConnection().waitForChunksRender();
            context.takeScreenshot("foodoverload_kitchen");

            world.getServer().runOnServer(server -> {
                ServerLevel level = server.overworld();
                StoveBlockEntity stove = (StoveBlockEntity) level.getBlockEntity(stovePos.get());
                check(stove.handleButton(5), "stove should accept a tomato soup order");
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                player.openMenu(stove);
            });
            context.waitForScreen(StoveScreen.class);
            context.waitTicks(40);
            context.takeScreenshot("foodoverload_stove_cooking");
            context.waitTicks(220);
            world.getServer().runOnServer(server -> {
                ServerLevel level = server.overworld();
                StoveBlockEntity stove = (StoveBlockEntity) level.getBlockEntity(stovePos.get());
                ItemStack out = stove.getItem(StoveBlockEntity.FIRST_OUTPUT);
                check(out.is(ModItems.TOMATO_SOUP.get()), "stove should have cooked tomato soup, output was " + out);
                KitchenStorageBlockEntity fridge = (KitchenStorageBlockEntity) level.getBlockEntity(stovePos.get().west());
                check(fridge.getItem(0).getCount() == 2, "two tomatoes should have come out of the fridge");
            });
            context.takeScreenshot("foodoverload_stove_done");
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
