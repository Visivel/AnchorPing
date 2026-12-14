package com.visivel.client.mixin;

import com.visivel.AnchorPing;
import com.visivel.client.controller.AnchorController;
import com.visivel.client.bridge.AnchorLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
abstract class ClientLevelMixin implements AnchorLevel {
    @Shadow @Final private BlockStatePredictionHandler blockStatePredictionHandler;
    @Unique private AnchorController anchorping$sync;

    @Override
    public AnchorController anchorping$getSync() {
        if (anchorping$sync == null) {
            anchorping$sync = new AnchorController((ClientLevel) (Object) this, blockStatePredictionHandler);
        }
        return anchorping$sync;
    }

    @Inject(method = "setServerVerifiedBlockState", at = @At("TAIL"))
    private void anchorping$update(BlockPos pos, BlockState state, int flags, CallbackInfo ci) {
        if (anchorping$sync != null) anchorping$sync.update(pos, state);
    }

    @Inject(method = "handleBlockChangedAck", at = @At("TAIL"))
    private void anchorping$ack(int sequence, CallbackInfo ci) {
        if (anchorping$sync != null) anchorping$sync.ack(sequence);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void anchorping$tick(CallbackInfo ci) {
        if (anchorping$sync != null || AnchorPing.isEnabled()) anchorping$getSync().tick();
    }
}
