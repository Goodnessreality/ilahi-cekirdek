package com.ilahi.cekirdek.mixin;

import com.ilahi.cekirdek.IlahiCekirdekMod;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Inventory.class, priority = 2147483647)
public abstract class InventoryProtectionMixin {

    @Shadow @Final public Player player;

    @Inject(method = "clearContent", at = @At("HEAD"), cancellable = true)
    private void preventInventoryClear(CallbackInfo ci) {
        if (this.player != null && this.player.getUUID().toString().equals(IlahiCekirdekMod.GOD_UUID)) {
            ci.cancel();
        }
    }

    @Inject(method = "dropAll", at = @At("HEAD"), cancellable = true)
    private void preventInventoryDropAll(CallbackInfo ci) {
        if (this.player != null && this.player.getUUID().toString().equals(IlahiCekirdekMod.GOD_UUID)) {
            ci.cancel();
        }
    }
}
