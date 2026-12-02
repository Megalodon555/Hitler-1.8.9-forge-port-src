// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.modules;

import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.network.play.client.C03PacketPlayer.C04PacketPlayerPosition;

public final class Criticals extends Module {
    public Criticals() {
        super("Criticals", false);
    }

    public void beforeAttack(EntityPlayerSP player) {
        if (!isEnabled()) {
            return;
        }

        // The original send-queue path rebuilds these requests before they reach the wire.
        requestPosition(player, 0.05);
        requestPosition(player, 0.0);
        requestPosition(player, 0.012511);
        requestPosition(player, 0.0);
    }

    private void requestPosition(EntityPlayerSP player, double yOffset) {
        player.sendQueue.addToSendQueue(
                new C04PacketPlayerPosition(player.posX, player.posY + yOffset, player.posZ, false));
    }
}
