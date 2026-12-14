package com.visivel.client.compat;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public final class Hands {
    public static void swing(LocalPlayer player, InteractionHand hand, ItemStack stack) {
        player.swing(hand, stack.getInteractAnimation(), false);
    }
}
