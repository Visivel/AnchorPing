package com.visivel.client.mixin;

import com.visivel.AnchorPing;
import com.visivel.client.bridge.AnchorLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
abstract class MultiPlayerGameModeMixin {
    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void anchorping$charge(LocalPlayer player, InteractionHand hand, BlockHitResult hit,
                                   CallbackInfoReturnable<InteractionResult> result) {
        if (player.getItemInHand(hand).getItem() != Items.GLOWSTONE || !AnchorPing.isEnabled()) return;
        if (((AnchorLevel) player.level()).anchorping$getSync().hold(player, hand, hit)) {
            result.setReturnValue(InteractionResult.CONSUME);
        }
    }

    @Inject(method = "performUseItemOn", at = @At("HEAD"))
    private void anchorping$place(LocalPlayer player, InteractionHand hand, BlockHitResult hit,
                                  CallbackInfoReturnable<InteractionResult> result) {
        if (player.getItemInHand(hand).getItem() != Items.RESPAWN_ANCHOR || !AnchorPing.isEnabled()) return;
        ((AnchorLevel) player.level()).anchorping$getSync().place(player, hand, hit);
    }
}
