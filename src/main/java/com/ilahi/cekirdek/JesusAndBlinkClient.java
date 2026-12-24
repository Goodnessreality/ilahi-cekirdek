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
    public static int rightClickAction = 0; // 0: kapalı, 1: ışınlanma, 2: nur, 3: firtina
    private static int clickCooldown = 0;

    @SubscribeEvent
    public static void onChatReceived(ClientChatReceivedEvent event) {
        String msg = event.getMessage().getString();
        if (msg.contains("Su/Lav Yürüme AÇILDI")) jesusWalkEnabled = true;
        else if (msg.contains("Su/Lav Yürüme KAPATILDI")) jesusWalkEnabled = false;
        else if (msg.contains("Sağ Tık Işınlanma AÇILDI")) rightClickAction = 1;
        else if (msg.contains("Nur Işığı (Sağ Tık) AÇILDI")) rightClickAction = 2;
        else if (msg.contains("Gök Fırtınası") && msg.contains("AÇILDI")) rightClickAction = 3;
        else if (msg.contains("KAPATILDI") || msg.contains("Silme AÇILDI")) rightClickAction = 0;
    }

    private static void triggerRightClickCommand(LocalPlayer p) {
        clickCooldown = 10;
        p.swing(InteractionHand.MAIN_HAND);
        if (rightClickAction == 1) p.connection.sendCommand("is");
        else if (rightClickAction == 2) p.connection.sendCommand("nur vur");
        else if (rightClickAction == 3) p.connection.sendCommand("firtina vur");
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) return;
        if (!p.getUUID().toString().equals(IlahiCekirdekMod.GOD_UUID)) return;

        if (clickCooldown > 0) clickCooldown--;

        if (rightClickAction > 0 && clickCooldown == 0 && mc.screen == null && mc.options.keyUse.isDown() && p.getMainHandItem().isEmpty()) {
            triggerRightClickCommand(p);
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
                if (m.y < 0) p.setDeltaMovement(m.x, 0.0, m.z);
                p.setPos(p.getX(), belowPos.getY() + 1.0, p.getZ());
                p.setOnGround(true);
                p.fallDistance = 0;
            }
        }
    }

    @SubscribeEvent
    public static void onRightClickEmpty(PlayerInteractEvent.RightClickEmpty event) {
        if (rightClickAction == 0 || clickCooldown > 0) return;
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!event.getEntity().getUUID().toString().equals(IlahiCekirdekMod.GOD_UUID)) return;
        if (event.getEntity().getMainHandItem().isEmpty()) {
            triggerRightClickCommand(Minecraft.getInstance().player);
        }
    }
}
