// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.modules;

import net.minecraft.client.entity.EntityPlayerSP;

public final class PositionOffset extends Module {
    public PositionOffset() {
        super("o", false);
    }

    public double horizontalOffset(EntityPlayerSP player) {
        if (!isEnabled() || !player.isSwingInProgress) {
            return 0.0;
        }

        float yaw = (player.rotationYawHead - 90.0F + 360.0F) % 360.0F;
        return Math.cos(Math.toRadians(yaw)) * 0.5;
    }
}
