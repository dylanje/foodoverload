package com.sleepydylon.foodoverload.block;

import com.sleepydylon.foodoverload.content.Crop;
import com.sleepydylon.foodoverload.content.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A crop planted from its own produce. The {@code wild} state is what world generation places: already ripe,
 * happy on grass or dirt, and dropping the real produce when harvested.
 */
public class FoodCropBlock extends CropBlock {

    public static final BooleanProperty WILD = BooleanProperty.create("wild");
    /** Age a regrowing crop drops back to after picking. */
    private static final int PICKED_AGE = 4;

    private final Crop crop;

    public FoodCropBlock(Crop crop, Properties properties) {
        super(properties);
        this.crop = crop;
        this.registerDefaultState(this.defaultBlockState().setValue(WILD, false));
    }

    public Crop crop() {
        return this.crop;
    }

    public BlockState wildState() {
        return this.getStateForAge(this.getMaxAge()).setValue(WILD, true);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ModItems.produce(this.crop);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(WILD)) {
            // World generation runs before light exists, so wild crops only need soil.
            return level.getBlockState(pos.below()).is(BlockTags.SUBSTRATE_OVERWORLD);
        }
        return super.canSurvive(state, level, pos);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!this.crop.regrows() || !this.isMaxAge(state)) {
            return super.useWithoutItem(state, level, pos, player, hitResult);
        }
        if (level instanceof ServerLevel serverLevel) {
            RandomSource random = serverLevel.getRandom();
            Block.popResource(serverLevel, pos, new ItemStack(ModItems.produce(this.crop), 1 + random.nextInt(2)));
            serverLevel.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.8F + random.nextFloat() * 0.4F);
            BlockState picked = state.setValue(AGE, PICKED_AGE);
            serverLevel.setBlock(pos, picked, Block.UPDATE_CLIENTS);
            serverLevel.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, picked));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return !this.isMaxAge(state);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(WILD)) {
            // Picked wild plants regrow slowly, without farmland or light.
            if (random.nextInt(8) == 0) {
                level.setBlock(pos, state.setValue(AGE, Math.min(this.getMaxAge(), this.getAge(state) + 1)), Block.UPDATE_CLIENTS);
            }
            return;
        }
        super.randomTick(state, level, pos, random);
    }

    @Override
    public void growCrops(Level level, BlockPos pos, BlockState state) {
        int age = Math.min(this.getMaxAge(), this.getAge(state) + this.getBonemealAgeIncrease(level));
        level.setBlock(pos, state.setValue(AGE, age), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WILD);
    }
}
