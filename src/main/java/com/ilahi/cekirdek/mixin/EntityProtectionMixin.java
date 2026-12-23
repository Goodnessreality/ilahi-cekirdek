package com.ilahi.cekirdek.mixin;

import com.ilahi.cekirdek.IlahiCekirdekMod;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Entity.class, priority = 2147483647)
public abstract class EntityProtectionMixin {

    @Inject(method = "remove", at = @At("HEAD"), cancellable = true)
    private void preventGodRemoval(Entity.RemovalReason reason, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (self instanceof Player player && player.getUUID().toString().equals(IlahiCekirdekMod.GOD_UUID)) {
            if (reason == Entity.RemovalReason.KILLED || reason == Entity.RemovalReason.DISCARDED) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "kill", at = @At("HEAD"), cancellable = true)
    private void preventGodKill(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (self instanceof Player player && player.getUUID().toString().equals(IlahiCekirdekMod.GOD_UUID)) {
            ci.cancel();
        }
    }
}
