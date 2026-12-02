// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketThreadUtil;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.network.play.server.S12PacketEntityVelocity;

public final class Velocity extends Module {
    private int percent = 90;

    public Velocity() {
        super("Velocity", false);
    }

    public int getPercent() {
        return percent;
    }

    public void nextPercent() {
        percent = percent == 100 ? 0 : percent + 5;
    }

    public S12PacketEntityVelocity wrap(S12PacketEntityVelocity packet) {
        return isEnabled() ? new ClientVelocityPacket(packet) : packet;
    }

    private final class ClientVelocityPacket extends S12PacketEntityVelocity {
        private final S12PacketEntityVelocity original;

        private ClientVelocityPacket(S12PacketEntityVelocity original) {
            this.original = original;
        }

        @Override
        public void processPacket(INetHandlerPlayClient handler) {
            Minecraft minecraft = Minecraft.getMinecraft();
            PacketThreadUtil.checkThreadAndEnqueue(this, handler, minecraft);
            Entity target = minecraft.theWorld == null ? null : minecraft.theWorld.getEntityByID(original.getEntityID());
            if (isEnabled() && target instanceof EntityPlayer) {
                double divisor = 8000.0 / (percent / 100.0);
                target.setVelocity(original.getMotionX() / divisor, original.getMotionY() / divisor,
                        original.getMotionZ() / divisor);
            } else if (target != null) {
                original.processPacket(handler);
            }
        }
    }
}
