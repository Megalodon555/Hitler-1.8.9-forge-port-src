// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.modules;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

public final class Aimbot extends Module {
    private int halfDegrees = 1;

    public Aimbot() {
        super("Aimbot", false);
    }

    public float getSpeed() {
        return halfDegrees / 2.0F;
    }

    public void nextSpeed() {
        halfDegrees = halfDegrees == 20 ? 1 : halfDegrees + 1;
    }

    public void tick(Minecraft minecraft, EntityPlayerSP player) {
        if (!isEnabled() || !minecraft.gameSettings.keyBindAttack.isKeyDown()
                || (minecraft.objectMouseOver != null && minecraft.objectMouseOver.entityHit != null)) {
            return;
        }

        List<EntityPlayer> players = minecraft.theWorld.playerEntities;
        if (players.size() < 2) {
            return;
        }

        EntityPlayer reference = players.get(1);
        for (EntityPlayer other : players) {
            if (other.getName().equals(player.getName())) {
                continue;
            }
            EntityPlayer target = player.getDistanceSqToEntity(other) < player.getDistanceSqToEntity(reference)
                    ? other : reference;
            float difference = yawDifference(player, target);
            float angle = Math.abs(difference);
            if (player.getDistanceToEntity(target) < 6.0F && angle > 10.0F && angle < 50.0F
                    && player.canEntityBeSeen(target) && !target.isInvisible()) {
                player.rotationYaw -= Math.copySign(getSpeed(), difference);
            }
        }
    }

    static float yawDifference(EntityPlayer player, EntityPlayer target) {
        double x = target.posX - player.posX;
        double z = target.posZ - player.posZ;
        float targetYaw = (float) Math.toDegrees(Math.atan2(z, x)) - 90.0F;
        return -MathHelper.wrapAngleTo180_float(targetYaw - player.rotationYaw);
    }
}
