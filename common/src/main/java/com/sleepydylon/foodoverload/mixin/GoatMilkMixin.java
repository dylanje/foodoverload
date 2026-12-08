package com.sleepydylon.foodoverload.mixin;

import com.sleepydylon.foodoverload.content.ModItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Goats fill glass bottles with milk the same way they fill buckets. */
@Mixin(Goat.class)
public abstract class GoatMilkMixin {

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void foodoverload$milkIntoBottle(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        Goat goat = (Goat) (Object) this;
        ItemStack held = player.getItemInHand(hand);
        if (held.is(Items.GLASS_BOTTLE) && !goat.isBaby()) {
            player.playSound(goat.isScreamingGoat() ? SoundEvents.GOAT_SCREAMING_MILK : SoundEvents.GOAT_MILK, 1.0F, 1.2F);
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(ModItems.MILK_BOTTLE.get())));
            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }
}
