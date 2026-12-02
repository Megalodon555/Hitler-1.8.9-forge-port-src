// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

public final class FastMine extends Module {
    public FastMine() {
        super("Fast mine", false);
    }

    public void tick(EntityPlayerSP player) {
        if (isEnabled()) {
            int amplifier = player.getCurrentEquippedItem() == null ? 1 : 0;
            player.addPotionEffect(new PotionEffect(Potion.digSpeed.id, 100, amplifier));
        }
    }

    @Override
    protected void onDisable() {
        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        if (player != null) {
            player.removePotionEffect(Potion.digSpeed.id);
        }
    }
}
