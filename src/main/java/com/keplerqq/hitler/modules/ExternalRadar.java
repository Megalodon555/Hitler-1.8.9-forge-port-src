// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.modules;

import com.keplerqq.hitler.gui.RadarWindow;
import java.awt.GraphicsEnvironment;
import java.util.List;
import javax.swing.SwingUtilities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

public final class ExternalRadar extends Module {
    // Swing owns this reference and the window; Minecraft owns entity reads.
    private RadarWindow window;

    public ExternalRadar() {
        super("External radar", false);
    }

    public void open() {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        if (isEnabled()) {
            SwingUtilities.invokeLater(() -> {
                if (window != null) {
                    window.focus();
                }
            });
        } else {
            setEnabled(true);
        }
    }

    @Override
    protected void onEnable() {
        Minecraft minecraft = Minecraft.getMinecraft();
        SwingUtilities.invokeLater(() -> {
            if (isEnabled() && window == null) {
                window = new RadarWindow(() -> minecraft.addScheduledTask(() -> setEnabled(false)));
            }
        });
    }

    @Override
    protected void onDisable() {
        SwingUtilities.invokeLater(() -> {
            if (window != null) {
                window.close();
                window = null;
            }
        });
    }

    public void tick(Minecraft minecraft, EntityPlayerSP player) {
        if (!isEnabled()) {
            return;
        }

        int near50 = 0;
        int near30 = 0;
        int near10 = 0;
        boolean hasVisiblePlayer = false;
        for (Entity entity : minecraft.theWorld.loadedEntityList) {
            if (!(entity instanceof EntityPlayer) || entity.equals(player) || entity.isInvisible()) {
                continue;
            }
            hasVisiblePlayer = true;
            float distance = player.getDistanceToEntity(entity);
            if (distance <= 50.0F) {
                near50++;
            }
            if (distance <= 30.0F) {
                near30++;
            }
            if (distance <= 10.0F) {
                near10++;
            }
        }

        EntityPlayer closest = hasVisiblePlayer ? selectPlayer(minecraft.theWorld.playerEntities, player) : null;
        String playerName = closest == null ? "null" : closest.getName();
        int yaw = closest == null ? 0 : (int) Aimbot.yawDifference(player, closest);
        update(near50, near30, near10, playerName, yaw);
    }

    private static EntityPlayer selectPlayer(List<EntityPlayer> players, EntityPlayer player) {
        if (players.size() < 2) {
            return null;
        }

        // Match the source's reference player and last qualifying comparison.
        EntityPlayer reference = players.get(1);
        EntityPlayer selected = null;
        for (EntityPlayer other : players) {
            if (!other.getName().equals(player.getName())) {
                EntityPlayer candidate = player.getDistanceSqToEntity(other) < player.getDistanceSqToEntity(reference)
                        ? other : reference;
                if (!candidate.isInvisible()) {
                    selected = candidate;
                }
            }
        }
        return selected;
    }

    public void clear() {
        if (isEnabled()) {
            update(0, 0, 0, "null", 0);
        }
    }

    private void update(int near50, int near30, int near10, String playerName, int yaw) {
        SwingUtilities.invokeLater(() -> {
            if (window != null && isEnabled()) {
                window.update(near50, near30, near10, playerName, yaw);
            }
        });
    }
}
