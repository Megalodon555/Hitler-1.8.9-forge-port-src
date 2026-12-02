// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;

public final class Freecam extends Module {
    private static final int BODY_ID = -2;
    private EntityPlayerSP player;
    private WorldClient world;
    private EntityOtherPlayerMP body;
    private double x;
    private double y;
    private double z;
    private float jumpMovementFactor;

    public Freecam() {
        super("Freecam", false);
    }

    @Override
    protected void onEnable() {
        Minecraft minecraft = Minecraft.getMinecraft();
        player = minecraft.thePlayer;
        world = minecraft.theWorld;
        x = player.posX;
        y = player.posY;
        z = player.posZ;
        jumpMovementFactor = player.jumpMovementFactor;

        body = new EntityOtherPlayerMP(world, player.getGameProfile());
        body.clonePlayer(player, true);
        body.copyLocationAndAnglesFrom(player);
        body.rotationYawHead = player.rotationYawHead;
        int bodyId = world.getEntityByID(BODY_ID) == null ? BODY_ID : body.getEntityId();
        world.addEntityToWorld(bodyId, body);
    }

    public void tick(Minecraft minecraft, EntityPlayerSP player) {
        if (!isEnabled() || player != this.player) {
            return;
        }

        player.onGround = false;
        if (player.isCollided) {
            player.noClip = true;
        }
        player.motionX = 0.0;
        player.motionY = 0.0;
        player.motionZ = 0.0;
        player.jumpMovementFactor = 1.0F;
        if (minecraft.gameSettings.keyBindJump.isKeyDown()) {
            player.motionY += 0.65;
        }
        if (minecraft.gameSettings.keyBindSneak.isKeyDown()) {
            player.motionY -= 0.65;
        }
    }

    @Override
    protected void onDisable() {
        if (player == null) {
            return;
        }

        player.noClip = player.isSpectator();
        player.capabilities.allowFlying = false;
        player.jumpMovementFactor = jumpMovementFactor;
        player.setPositionAndRotation(x, y, z, player.rotationYaw, player.rotationPitch);
        if (world.getEntityByID(body.getEntityId()) == body) {
            world.removeEntityFromWorld(body.getEntityId());
        }
        if (Minecraft.getMinecraft().theWorld == world) {
            Minecraft.getMinecraft().renderGlobal.loadRenderers();
        }
        player = null;
        world = null;
        body = null;
    }
}
