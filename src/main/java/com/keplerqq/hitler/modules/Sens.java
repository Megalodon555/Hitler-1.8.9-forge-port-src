// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.modules;

import net.minecraft.client.Minecraft;

public final class Sens extends Module {
    private boolean reduced;
    private float sensitivity;

    public Sens() {
        super("Sens", false);
    }

    public void tick(Minecraft minecraft) {
        if (isEnabled() && minecraft.objectMouseOver != null && minecraft.objectMouseOver.entityHit != null) {
            if (!reduced) {
                sensitivity = minecraft.gameSettings.mouseSensitivity;
                reduced = true;
            }
            minecraft.gameSettings.mouseSensitivity = sensitivity / 2.0F;
        } else {
            restore();
        }
    }

    public void restore() {
        if (reduced) {
            Minecraft.getMinecraft().gameSettings.mouseSensitivity = sensitivity;
            reduced = false;
        }
    }

    @Override
    protected void onDisable() {
        restore();
    }
}
