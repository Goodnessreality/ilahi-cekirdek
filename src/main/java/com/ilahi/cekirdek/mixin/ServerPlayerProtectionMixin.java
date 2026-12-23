package com.ilahi.cekirdek.mixin;

import com.ilahi.cekirdek.IlahiCekirdekMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ServerPlayer.class, priority = 2147483647)
public abstract class ServerPlayerProtectionMixin {

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void preventServerPlayerDeath(DamageSource source, CallbackInfo ci) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (self.getUUID().toString().equals(IlahiCekirdekMod.GOD_UUID)) {
            self.setHealth(self.getMaxHealth());
            ci.cancel();
        }
    }

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void preventServerPlayerHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (self.getUUID().toString().equals(IlahiCekirdekMod.GOD_UUID)) {
            cir.setReturnValue(false);
        }
    }
}
