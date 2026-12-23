package dev.dsh.mattockharvest.mixin;

import dev.dsh.mattockharvest.HarvestDropMagnet;
import dev.dsh.mattockharvest.MattockHarvestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.violetmoon.zeta.event.play.ZBlock;

@Pseudo
@Mixin(targets = "org.violetmoon.quark.content.tweaks.module.HoeHarvestingModule", remap = false)
public abstract class HoeHarvestingModuleMixin {

    @Inject(method = "isHoe", at = @At("HEAD"), cancellable = true, remap = false)
    private static void mattockHarvest$treatMattockAsHoe(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (MattockHarvestHelper.isSupportedTool(stack)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getRange", at = @At("RETURN"), cancellable = true, remap = false)
    private static void mattockHarvest$tieredMattockRange(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (cir.getReturnValueI() > 1) {
            int tiered = MattockHarvestHelper.resolveHarvestRadius(stack);
            if (tiered >= 1) {
                cir.setReturnValue(tiered);
            }
        }
    }

    @Inject(method = "onBlockBroken", at = @At("HEAD"), remap = false)
    private void mattockHarvest$beginBreakDropMagnet(ZBlock.Break event, CallbackInfo ci) {
        Player player = (event != null) ? event.getPlayer() : null;
        ItemStack stack = (player != null) ? player.m_21205_() : ItemStack.f_41583_;
        HarvestDropMagnet.pushCapture(player, stack);
    }

    @Inject(method = "onBlockBroken", at = @At("RETURN"), remap = false)
    private void mattockHarvest$endBreakDropMagnet(ZBlock.Break event, CallbackInfo ci) {
        HarvestDropMagnet.popCapture();
    }
}
