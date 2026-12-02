// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.modules;

import net.minecraft.entity.player.EntityPlayer;

public final class KeepSprint extends Module {
    public KeepSprint() {
        super("Keepsprint", true);
    }

    public void applyAttackSprintReset(EntityPlayer attacker, boolean sprinting) {
        if (!isEnabled()) {
            attacker.setSprinting(sprinting);
        }
    }
}
