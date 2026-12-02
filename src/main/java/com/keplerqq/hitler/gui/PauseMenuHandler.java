// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.gui;

import com.keplerqq.hitler.HitlerMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class PauseMenuHandler {
    private static final int BUTTON_WIDTH = 98;
    private static final int BUTTON_ROW_HEIGHT = 24;
    private final HitlerMod mod;

    public PauseMenuHandler(HitlerMod mod) {
        this.mod = mod;
    }

    @SubscribeEvent
    public void initPauseMenu(GuiScreenEvent.InitGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (event.gui instanceof GuiIngameMenu && HitlerMod.isActive() && minecraft.gameSettings.snooperEnabled
                && minecraft.thePlayer != null && minecraft.theWorld != null) {
            int row = event.gui.height / 4 + 56;
            for (GuiButton button : event.buttonList) {
                if (button.yPosition >= row) {
                    button.yPosition += BUTTON_ROW_HEIGHT;
                }
            }
            event.buttonList.add(new HitlerButton((event.gui.width - BUTTON_WIDTH) / 2, row));
        }
    }

    @SubscribeEvent
    public void clickPauseMenu(GuiScreenEvent.ActionPerformedEvent.Pre event) {
        if (!(event.gui instanceof GuiIngameMenu) || !HitlerMod.isActive()) {
            return;
        }

        if (event.button instanceof HitlerButton) {
            event.setCanceled(true);
            Minecraft.getMinecraft().displayGuiScreen(new HitlerScreen(mod, event.gui));
        } else if (event.button.id == 6) {
            // The original also disables the client when opening vanilla statistics.
            mod.destruct();
        }
    }

    private static final class HitlerButton extends GuiButton {
        private HitlerButton(int x, int y) {
            super(8, x, y, BUTTON_WIDTH, 20, HitlerMod.DISPLAY_NAME);
        }
    }
}
