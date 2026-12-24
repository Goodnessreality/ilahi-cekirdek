package com.ilahi.cekirdek;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "ilahicekirdek", value = Dist.CLIENT)
public class JesusAndBlinkClient {

    public static boolean jesusWalkEnabled = true;
    public static boolean rightClickBlinkEnabled = false;
    private static int blinkCooldown = 0;

    @SubscribeEvent
    public static void onChatReceived(ClientChatReceivedEvent event) {
        String msg = event.getMessage().getString();
        if (msg.contains("Su/Lav Yürüme AÇILDI")) jesusWalkEnabled = true;
        else if (msg.contains("Su/Lav Yürüme KAPATILDI")) jesusWalkEnabled = false;
        else if (msg.contains("Sağ Tık Işınlanma AÇILDI")) rightClickBlinkEnabled = true;
        else if (msg.contains("Sağ Tık Işınlanma KAPATILDI") || msg.contains("Silme AÇILDI")) rightClickBlinkEnabled = false;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) return;
        if (!p.getUUID().toString().equals(IlahiCekirdekMod.GOD_UUID)) return;

        if (blinkCooldown > 0) blinkCooldown--;

        if (rightClickBlinkEnabled && blinkCooldown == 0 && mc.screen == null && mc.options.keyUse.isDown() && p.getMainHandItem().isEmpty()) {
            blinkCooldown = 10;
            p.swing(InteractionHand.MAIN_HAND);
            p.connection.sendCommand("is");
        }

        if (jesusWalkEnabled && !p.isShiftKeyDown()) {
            BlockPos belowPos = BlockPos.containing(p.getX(), p.getY() - 0.05, p.getZ());
            BlockPos insidePos = BlockPos.containing(p.getX(), p.getY() + 0.1, p.getZ());
            FluidState belowFluid = mc.level.getFluidState(belowPos);
            FluidState insideFluid = mc.level.getFluidState(insidePos);

            if (!insideFluid.isEmpty() || p.isInWater() || p.isInLava()) {
                Vec3 m = p.getDeltaMovement();
                p.setDeltaMovement(m.x, 0.22, m.z);
                p.setOnGround(true);
            } else if (!belowFluid.isEmpty()) {
                Vec3 m = p.getDeltaMovement();
                if (m.y < 0) {
                    p.setDeltaMovement(m.x, 0.0, m.z);
                }
                p.setPos(p.getX(), belowPos.getY() + 1.0, p.getZ());
                p.setOnGround(true);
                p.fallDistance = 0;
            }
        }
    }

    @SubscribeEvent
    public static void onRightClickEmpty(PlayerInteractEvent.RightClickEmpty event) {
        if (!rightClickBlinkEnabled || blinkCooldown > 0) return;
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!event.getEntity().getUUID().toString().equals(IlahiCekirdekMod.GOD_UUID)) return;
        if (event.getEntity().getMainHandItem().isEmpty()) {
            blinkCooldown = 10;
            event.getEntity().swing(InteractionHand.MAIN_HAND);
            Minecraft.getInstance().player.connection.sendCommand("is");
        }
    }
}
