// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.modules;

public final class Blockhit extends Module {
    public Blockhit() {
        super("Blockhit", true);
    }

    public float blockingSwing(float swingProgress) {
        return isEnabled() ? swingProgress : 0.0F;
    }
}
