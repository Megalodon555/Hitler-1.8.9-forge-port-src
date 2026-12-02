// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.gui;

import com.keplerqq.hitler.HitlerMod;
import com.keplerqq.hitler.modules.Module;
import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import org.apache.logging.log4j.LogManager;

public final class HitlerScreen extends GuiScreen {
    private static final URI ORIGINAL_AUTHOR =
            URI.create("https://www.youtube.com/channel/UCW8Vn9o4rAxIBDAwb7C5VlQ/videos");
    private final HitlerMod mod;
    private final GuiScreen parent;
    private int columnWidth;
    private int rowHeight;

    public HitlerScreen(HitlerMod mod, GuiScreen parent) {
        this.mod = mod;
        this.parent = parent;
    }

    @Override
    public void initGui() {
        buttonList.clear();
        columnWidth = Math.min(150, (width - 28) / 3);
        rowHeight = Math.min(30, (height - 83) / 8);

        toggle(0, 0, mod.sens);
        toggle(1, 0, mod.keepSprint);
        toggle(2, 0, mod.xray);
        toggle(0, 1, mod.triggerbot);
        toggle(1, 1, mod.blockhit);
        toggle(2, 1, mod.fastMine);
        toggle(0, 2, mod.criticals);
        toggle(1, 2, mod.sprint);
        toggle(2, 2, mod.breakDelay);
        toggle(0, 3, mod.velocity);
        setting(1, 3, () -> "Velocity Amount: " + (double) mod.velocity.getPercent(), mod.velocity::nextPercent);
        toggle(2, 3, mod.freecam);
        toggle(0, 4, mod.reach);
        setting(1, 4, () -> "Reach Amount: " + mod.reach.getDistance(), mod.reach::nextDistance);
        toggle(2, 4, mod.status);
        toggle(0, 5, mod.autoClicker);
        setting(1, 5, () -> "Autoclicker Cps: " + mod.autoClicker.getClicksPerSecond(),
                mod.autoClicker::nextClicksPerSecond);
        toggle(2, 5, mod.positionOffset);
        toggle(0, 6, mod.aimbot);
        setting(1, 6, () -> "Aimbot Speed: " + mod.aimbot.getSpeed(), mod.aimbot::nextSpeed);
        toggle(0, 7, mod.noSlowDown);
        setting(1, 7, () -> "SlowDown Speed: " + mod.noSlowDown.getPercent(), mod.noSlowDown::nextPercent);

        if (width >= 550) {
            int left = width / 2 - 260;
            control(left, height - 118, 85, () -> "External radar", mod.radar::open);
            control(left, height - 88, 85, () -> "ProMcHacks", this::openAuthor);
            control(left, height - 58, 95, () -> "Disable/Destruct", this::destruct);
            control(left, height - 28, 85, () -> "Back", this::back);
        } else {
            int gap = 4;
            int actionWidth = Math.min(120, (width - 5 * gap) / 4);
            int left = (width - (4 * actionWidth + 3 * gap)) / 2;
            int bottom = height - 24;
            control(left, bottom, actionWidth, () -> "External radar", mod.radar::open);
            control(left + actionWidth + gap, bottom, actionWidth, () -> "ProMcHacks", this::openAuthor);
            control(left + 2 * (actionWidth + gap), bottom, actionWidth, () -> "Disable/Destruct", this::destruct);
            control(left + 3 * (actionWidth + gap), bottom, actionWidth, () -> "Back", this::back);
        }
    }

    private void toggle(int column, int row, Module module) {
        setting(column, row, () -> module.getName() + ": " + (module.isEnabled() ? "True" : "False"),
                () -> module.setEnabled(!module.isEnabled()));
    }

    private GuiButton setting(int column, int row, Supplier<String> label, Runnable action) {
        int left = width >= 550 ? width / 2 - 155 : (width - (3 * columnWidth + 20)) / 2;
        int buttonWidth = width >= 550 && column == 2 ? 100 : columnWidth;
        return control(left + column * (columnWidth + 10), 50 + row * rowHeight, buttonWidth, label, action);
    }

    private GuiButton control(int x, int y, int buttonWidth, Supplier<String> label, Runnable action) {
        Control control = new Control(buttonList.size(), x, y, buttonWidth, label, action);
        buttonList.add(control);
        return control;
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button instanceof Control && button.enabled) {
            Control control = (Control) button;
            control.action.run();
            control.displayString = control.label.get();
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, HitlerMod.DISPLAY_TITLE, width / 2, 20, 0xFFFFFF);
        drawCenteredString(fontRendererObj, HitlerMod.CREDITS, width / 2, 32, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void back() {
        mc.displayGuiScreen(parent);
    }

    private void destruct() {
        mod.destruct();
        back();
    }

    private void openAuthor() {
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            try {
                Desktop.getDesktop().browse(ORIGINAL_AUTHOR);
            } catch (IOException exception) {
                LogManager.getLogger(HitlerMod.ID).warn("Cannot open the original author's channel", exception);
            }
        }
    }

    private static final class Control extends GuiButton {
        private final Supplier<String> label;
        private final Runnable action;

        private Control(int id, int x, int y, int width, Supplier<String> label, Runnable action) {
            super(id, x, y, width, 20, label.get());
            this.label = label;
            this.action = action;
        }
    }
}
