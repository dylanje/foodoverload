package com.sleepydylon.foodoverload.kitchen;

import com.sleepydylon.foodoverload.content.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** What sits on top of a stove. Each stove recipe needs one. */
public enum Cookware {
    POT("pot"),
    PAN("pan");

    private final String name;

    Cookware(String name) {
        this.name = name;
    }

    public Component displayName() {
        return Component.translatable("block.foodoverload." + this.name);
    }

    public static @Nullable Cookware above(BlockGetter level, BlockPos stovePos) {
        BlockState state = level.getBlockState(stovePos.above());
        if (state.is(ModBlocks.POT.get())) {
            return POT;
        }
        if (state.is(ModBlocks.PAN.get())) {
            return PAN;
        }
        return null;
    }
}
