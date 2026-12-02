// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.modules;

import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public final class NoSlowDown extends Module {
    private int percent = 25;

    public NoSlowDown() {
        super("SlowDown", false);
    }

    public int getPercent() {
        return percent;
    }

    public void nextPercent() {
        percent = percent == 100 ? 0 : percent + 5;
    }

    public float multiplier(float vanilla) {
        return isEnabled() ? percent / 100.0F : vanilla;
    }

    public void afterItemSlowdown(EntityPlayerSP player) {
        if (isEnabled() && player.isBlocking()) {
            player.sendQueue.getNetworkManager().sendPacket(new C07PacketPlayerDigging(
                    C07PacketPlayerDigging.Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, EnumFacing.DOWN));
        }
    }
}
