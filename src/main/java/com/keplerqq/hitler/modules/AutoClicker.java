// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.modules;

import net.minecraft.client.Minecraft;

public final class AutoClicker extends Module {
    private int halfClicksPerSecond = 18;
    private long lastClick = now();
    private float delay;
    private boolean needsDelay = true;

    public AutoClicker() {
        super("Autoclicker", false);
    }

    public double getClicksPerSecond() {
        return halfClicksPerSecond / 2.0;
    }

    public void nextClicksPerSecond() {
        halfClicksPerSecond = halfClicksPerSecond == 30 ? 4 : halfClicksPerSecond + 1;
    }

    public void tick(Minecraft minecraft, Runnable click) {
        if (needsDelay) {
            delay = (float) (1000.0 / (getClicksPerSecond() - Math.random() + Math.random() + Math.random()));
            needsDelay = false;
        }

        long time = now();
        if (isEnabled() && minecraft.gameSettings.keyBindAttack.isKeyDown()
                && minecraft.currentScreen == null && time - lastClick >= delay) {
            click.run();
            lastClick = time;
            needsDelay = true;
        }
    }

    private static long now() {
        return System.nanoTime() / 1_000_000L;
    }
}
