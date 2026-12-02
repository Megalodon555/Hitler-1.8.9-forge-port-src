// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.modules;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Blocks;

public final class Xray extends Module {
    private final Set<Block> visibleBlocks = ImmutableSet.of(Blocks.coal_ore, Blocks.chest, Blocks.iron_ore,
            Blocks.gold_ore, Blocks.mob_spawner, Blocks.diamond_ore, Blocks.redstone_ore,
            Blocks.emerald_ore, Blocks.coal_block, Blocks.quartz_ore, Blocks.lapis_ore);
    private float gamma;

    public Xray() {
        super("Xray", false);
    }

    public boolean shows(Block block) {
        return visibleBlocks.contains(block);
    }

    @Override
    protected void onEnable() {
        Minecraft minecraft = Minecraft.getMinecraft();
        gamma = minecraft.gameSettings.gammaSetting <= 1.0F ? minecraft.gameSettings.gammaSetting : 0.5F;
        minecraft.gameSettings.gammaSetting = 1000.0F;
        minecraft.renderGlobal.loadRenderers();
    }

    @Override
    protected void onDisable() {
        Minecraft minecraft = Minecraft.getMinecraft();
        minecraft.gameSettings.gammaSetting = gamma;
        if (minecraft.theWorld != null) {
            minecraft.renderGlobal.loadRenderers();
        }
    }
}
