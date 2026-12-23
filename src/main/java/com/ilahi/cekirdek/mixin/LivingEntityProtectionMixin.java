package com.ilahi.cekirdek.mixin;

import com.ilahi.cekirdek.IlahiCekirdekMod;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LivingEntity.class, priority = 2147483647)
public abstract class LivingEntityProtectionMixin {

    @ModifyVariable(method = "setHealth", at = @At("HEAD"), argsOnly = true)
    private float forceMaxHealth(float health) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof Player player && player.getUUID().toString().equals(IlahiCekirdekMod.GOD_UUID)) {
            return self.getMaxHealth();
        }
        return health;
    }

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void preventGodDeath(DamageSource source, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof Player player && player.getUUID().toString().equals(IlahiCekirdekMod.GOD_UUID)) {
            self.setHealth(self.getMaxHealth());
            ci.cancel();
        }
    }

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void preventGodHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof Player player && player.getUUID().toString().equals(IlahiCekirdekMod.GOD_UUID)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "isDeadOrDying", at = @At("HEAD"), cancellable = true)
    private void neverDeadOrDying(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof Player player && player.getUUID().toString().equals(IlahiCekirdekMod.GOD_UUID)) {
            cir.setReturnValue(false);
        }
    }
}
