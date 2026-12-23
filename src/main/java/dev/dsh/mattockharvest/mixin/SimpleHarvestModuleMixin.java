package dev.dsh.mattockharvest.mixin;

import dev.dsh.mattockharvest.HarvestDropMagnet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "org.violetmoon.quark.content.tweaks.module.SimpleHarvestModule", remap = false)
public abstract class SimpleHarvestModuleMixin {

    @Inject(method = "click", at = @At("HEAD"), remap = false)
    private static void mattockHarvest$beginClickDropMagnet(
        Player player,
        InteractionHand hand,
        BlockPos pos,
        BlockHitResult hit,
        CallbackInfoReturnable<Boolean> cir
    ) {
        ItemStack stack = (player != null && hand != null) ? player.m_21120_(hand) : ItemStack.f_41583_;
        HarvestDropMagnet.pushCapture(player, stack);
    }

    @Inject(method = "click", at = @At("RETURN"), remap = false)
    private static void mattockHarvest$endClickDropMagnet(
        Player player,
        InteractionHand hand,
        BlockPos pos,
        BlockHitResult hit,
        CallbackInfoReturnable<Boolean> cir
    ) {
        HarvestDropMagnet.popCapture();
    }
}
