// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;

public final class Triggerbot extends Module {
    private int ticksSinceAttack;

    public Triggerbot() {
        super("Triggerbot", false);
    }

    public void tick(Minecraft minecraft, EntityPlayerSP player, Runnable click) {
        if (ticksSinceAttack < 4) {
            ticksSinceAttack++;
        }

        Entity target = minecraft.objectMouseOver == null ? null : minecraft.objectMouseOver.entityHit;
        if (isEnabled() && target != null && target.isEntityAlive() && !target.isInvisible()
                && target.ticksExisted >= 20 && minecraft.currentScreen == null
                && !player.isUsingItem() && ticksSinceAttack >= 4) {
            click.run();
            ticksSinceAttack = 0;
        }
    }

    public void reset() {
        ticksSinceAttack = 0;
    }
}
