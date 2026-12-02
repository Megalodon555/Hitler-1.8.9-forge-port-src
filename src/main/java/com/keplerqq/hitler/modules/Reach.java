// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.modules;

public final class Reach extends Module {
    private int tenths = 32;

    public Reach() {
        super("Reach", false);
    }

    public double getDistance() {
        return tenths / 10.0;
    }

    public void nextDistance() {
        tenths = tenths == 40 ? 30 : tenths + 1;
    }
}
