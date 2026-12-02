// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;

public final class Sprint extends Module {
    public Sprint() {
        super("Sprint", true);
    }

    public void tick(Minecraft minecraft, EntityPlayerSP player) {
        if (isEnabled() && minecraft.gameSettings.keyBindForward.isKeyDown()) {
            player.setSprinting(true);
        }
    }
}
