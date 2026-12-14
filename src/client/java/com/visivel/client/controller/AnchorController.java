package com.visivel.client.controller;

import com.visivel.AnchorPing;
import com.visivel.client.compat.Hands;
import com.visivel.client.compat.Screens;
import com.visivel.model.AnchorQueue;
import com.visivel.model.PingGate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class AnchorController {
    private final ClientLevel level;
    private final BlockStatePredictionHandler predictions;
    private final PingGate ping = new PingGate(this::getPing);
    private final AnchorQueue<BlockPos, Click> queue = new AnchorQueue<>(
            this::charge, pos -> AnchorPing.LOGGER.debug("Confirmed anchor charge at {}", pos));
    private boolean replaying;

    public AnchorController(ClientLevel level, BlockStatePredictionHandler predictions) {
        this.level = level;
        this.predictions = predictions;
    }

    private int getPing() {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (client.level != level || player == null || client.isLocalServer()) return -1;
        var info = player.connection.getPlayerInfo(player.getUUID());
        return info == null ? -1 : info.getLatency();
    }

    public void place(LocalPlayer player, InteractionHand hand, BlockHitResult hit) {
        if (!ping.isActive() || !predictions.isPredicting() || player.isSpectator()) return;
        BlockPos pos = hit.getBlockPos();
        if (player.isSecondaryUseActive() || charges(level.getBlockState(pos)) <= 0) {
            pos = new BlockPlaceContext(player, hand, player.getItemInHand(hand), hit).getClickedPos();
        }
        queue.place(pos.immutable(), predictions.currentSequence());
    }

    public boolean hold(LocalPlayer player, InteractionHand hand, BlockHitResult hit) {
        if (!ping.isActive() || replaying || player.isSecondaryUseActive() || player.isSpectator()) return false;
        BlockPos pos = hit.getBlockPos();
        if (!queue.contains(pos) || charges(level.getBlockState(pos)) < 0) return false;
        return queue.defer(pos, new Click(player, hand, hit, player.getInventory().getSelectedSlot()));
    }

    public void update(BlockPos pos, BlockState state) {
        if (!queue.isEmpty()) queue.update(pos, charges(state));
    }

    public void ack(int sequence) {
        queue.ack(sequence);
    }

    public void tick() {
        ping.tick(System.nanoTime(), AnchorPing.isEnabled());
        if (queue.isEmpty()) return;
        if (ping.isActive()) queue.tick(this::canUse);
        else queue.clear();
    }

    private static int charges(BlockState state) {
        return state.getBlock() == Blocks.RESPAWN_ANCHOR ? state.getValue(RespawnAnchorBlock.CHARGE) : AnchorQueue.NOT_ANCHOR;
    }

    private boolean canUse(Click click) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = click.player;
        return AnchorPing.isEnabled() && ping.isActive() && client.level == level && client.player == player
                && client.gameMode != null && !Screens.isOpen(client) && player.isAlive() && !player.isSpectator()
                && !player.isUsingItem() && !player.isSecondaryUseActive() && !player.isHandsBusy()
                && click.hasGlowstone() && player.isWithinBlockInteractionRange(click.hit.getBlockPos(), 0.0);
    }

    private int charge(Click click) {
        if (!canUse(click) || charges(level.getBlockState(click.hit.getBlockPos())) != 0) return -1;
        var stack = click.player.getItemInHand(click.hand);
        int previous = predictions.currentSequence();
        replaying = true;
        try {
            var result = Minecraft.getInstance().gameMode.useItemOn(click.player, click.hand, click.hit);
            int sequence = predictions.currentSequence();
            if (sequence == previous || !(result instanceof InteractionResult.Success success)) return -1;
            if (success.swingSource() == InteractionResult.SUCCESS.swingSource()) {
                Hands.swing(click.player, click.hand, stack);
            }
            return sequence;
        } finally {
            replaying = false;
        }
    }

    private record Click(LocalPlayer player, InteractionHand hand, BlockHitResult hit, int slot) {
        boolean hasGlowstone() {
            return (hand == InteractionHand.OFF_HAND || player.getInventory().getSelectedSlot() == slot)
                    && player.getItemInHand(hand).getItem() == Items.GLOWSTONE;
        }
    }
}
