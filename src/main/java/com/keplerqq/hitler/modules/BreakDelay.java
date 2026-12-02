// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.modules;

import java.lang.reflect.Field;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

public final class BreakDelay extends Module {
    private Field delay;

    public BreakDelay() {
        super("Break Delay", false);
    }

    public void tick(PlayerControllerMP controller) {
        if (!isEnabled() || controller == null) {
            return;
        }

        if (delay == null) {
            delay = ReflectionHelper.findField(PlayerControllerMP.class, "blockHitDelay", "field_78781_i");
        }
        try {
            delay.setInt(controller, 0);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException("Cannot set the block hit delay", exception);
        }
    }
}
