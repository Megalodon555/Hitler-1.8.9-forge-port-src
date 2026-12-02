// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.core;

import com.keplerqq.hitler.HitlerMod;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer.C04PacketPlayerPosition;
import net.minecraft.network.play.client.C03PacketPlayer.C06PacketPlayerPosLook;

public final class Hooks {
    private Hooks() {
    }

    public static boolean xrayEnabled() {
        return HitlerMod.isActive() && HitlerMod.instance.xray.isEnabled();
    }

    public static boolean showBlock(Block block) {
        return HitlerMod.instance.xray.shows(block);
    }

    public static boolean freecamEnabled() {
        return HitlerMod.isActive() && HitlerMod.instance.freecam.isEnabled();
    }

    public static void playerTick(EntityPlayerSP player) {
        if (HitlerMod.isActive()) {
            HitlerMod.instance.playerTick(player);
        }
    }

    public static float itemSlowdown(float vanilla) {
        return HitlerMod.isActive() ? HitlerMod.instance.noSlowDown.multiplier(vanilla) : vanilla;
    }

    public static void afterItemSlowdown(EntityPlayerSP player) {
        if (HitlerMod.isActive()) {
            HitlerMod.instance.noSlowDown.afterItemSlowdown(player);
        }
    }

    public static void attackSprintReset(EntityPlayer attacker, boolean sprinting) {
        if (HitlerMod.isActive()) {
            HitlerMod.instance.keepSprint.applyAttackSprintReset(attacker, sprinting);
        } else {
            attacker.setSprinting(sprinting);
        }
    }

    public static void beforeAttack(EntityPlayer player) {
        if (HitlerMod.isActive() && player instanceof EntityPlayerSP) {
            HitlerMod.instance.criticals.beforeAttack((EntityPlayerSP) player);
        }
    }

    public static double entityRayLength(double vanilla) {
        if (HitlerMod.isActive() && HitlerMod.instance.reach.isEnabled()
                && !Minecraft.getMinecraft().playerController.extendedReach()) {
            return HitlerMod.instance.reach.getDistance();
        }
        return vanilla;
    }

    public static float blockingSwing(float swingProgress) {
        return HitlerMod.isActive() ? HitlerMod.instance.blockhit.blockingSwing(swingProgress) : 0.0F;
    }

    public static Packet<?> rewriteQueuedPosition(Packet<?> packet) {
        if (!HitlerMod.isActive()
                || !(packet instanceof C04PacketPlayerPosition || packet instanceof C06PacketPlayerPosLook)) {
            return packet;
        }

        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        if (player == null) {
            return packet;
        }

        double y = player.getEntityBoundingBox().minY;
        double offset = HitlerMod.instance.positionOffset.horizontalOffset(player);
        double x = player.posX + offset;
        double z = player.posZ + offset;
        if (packet instanceof C06PacketPlayerPosLook) {
            return new C06PacketPlayerPosLook(x, y, z,
                    player.rotationYaw, player.rotationPitch, player.onGround);
        }
        return new C04PacketPlayerPosition(x, y, z, player.onGround);
    }
}
