// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler;

import com.keplerqq.hitler.gui.PauseMenuHandler;
import com.keplerqq.hitler.modules.Aimbot;
import com.keplerqq.hitler.modules.AutoClicker;
import com.keplerqq.hitler.modules.Blockhit;
import com.keplerqq.hitler.modules.BreakDelay;
import com.keplerqq.hitler.modules.Criticals;
import com.keplerqq.hitler.modules.ExternalRadar;
import com.keplerqq.hitler.modules.FastMine;
import com.keplerqq.hitler.modules.Freecam;
import com.keplerqq.hitler.modules.KeepSprint;
import com.keplerqq.hitler.modules.Module;
import com.keplerqq.hitler.modules.NoSlowDown;
import com.keplerqq.hitler.modules.PositionOffset;
import com.keplerqq.hitler.modules.Reach;
import com.keplerqq.hitler.modules.Sens;
import com.keplerqq.hitler.modules.Sprint;
import com.keplerqq.hitler.modules.Status;
import com.keplerqq.hitler.modules.Triggerbot;
import com.keplerqq.hitler.modules.Velocity;
import com.keplerqq.hitler.modules.Xray;
import com.keplerqq.hitler.network.SessionNetwork;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

@Mod(modid = HitlerMod.ID, name = HitlerMod.DISPLAY_TITLE, version = "@VERSION@", useMetadata = true, clientSideOnly = true,
        acceptedMinecraftVersions = "[1.8.9]", acceptableRemoteVersions = "*")
public final class HitlerMod {
    public static final String ID = "hitler";
    public static final String DISPLAY_NAME = "Hitler";
    public static final String DISPLAY_TITLE = DISPLAY_NAME + " 1.9";
    public static final String CREDITS = "Forge port by Keplerqq — original by ProMcHacks";

    @Mod.Instance(ID)
    public static HitlerMod instance;

    public final Reach reach = new Reach();
    public final KeepSprint keepSprint = new KeepSprint();
    public final Blockhit blockhit = new Blockhit();
    public final Sens sens = new Sens();
    public final Triggerbot triggerbot = new Triggerbot();
    public final Velocity velocity = new Velocity();
    public final NoSlowDown noSlowDown = new NoSlowDown();
    public final AutoClicker autoClicker = new AutoClicker();
    public final Criticals criticals = new Criticals();
    public final Aimbot aimbot = new Aimbot();
    public final Sprint sprint = new Sprint();
    public final Xray xray = new Xray();
    public final FastMine fastMine = new FastMine();
    public final Freecam freecam = new Freecam();
    public final Status status = new Status();
    public final BreakDelay breakDelay = new BreakDelay();
    public final ExternalRadar radar = new ExternalRadar();
    public final PositionOffset positionOffset = new PositionOffset();

    private final List<Module> modules = Arrays.asList(reach, keepSprint, blockhit, sens, triggerbot, velocity,
            noSlowDown, autoClicker, criticals, aimbot, sprint, xray, fastMine, freecam, status, breakDelay, radar,
            positionOffset);
    private final SessionNetwork network = new SessionNetwork(this);
    private volatile boolean active;
    private WorldClient world;
    private EntityPlayerSP player;
    private Method clickMouse;
    private Field leftClickCounter;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new PauseMenuHandler(this));
        MinecraftForge.EVENT_BUS.register(network);
        active = true;
    }

    public static boolean isActive() {
        return instance != null && instance.active;
    }

    public void destruct() {
        if (!active) {
            return;
        }

        active = false;
        for (Module module : modules) {
            module.setEnabled(false);
        }
        network.detach();
    }

    @SubscribeEvent
    public void clientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START || !active) {
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        if (world != minecraft.theWorld || player != minecraft.thePlayer) {
            freecam.setEnabled(false);
            sens.restore();
            triggerbot.reset();
            radar.clear();
            world = minecraft.theWorld;
            player = minecraft.thePlayer;
        }
        if (minecraft.getNetHandler() != null) {
            network.attach(minecraft.getNetHandler().getNetworkManager());
        }
    }

    public void playerTick(EntityPlayerSP player) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (player != minecraft.thePlayer || minecraft.theWorld == null) {
            return;
        }

        Runnable click = () -> clickMouse(minecraft);
        sens.tick(minecraft);
        triggerbot.tick(minecraft, player, click);
        autoClicker.tick(minecraft, click);
        aimbot.tick(minecraft, player);
        sprint.tick(minecraft, player);
        radar.tick(minecraft, player);
        freecam.tick(minecraft, player);
        fastMine.tick(player);
        breakDelay.tick(minecraft.playerController);
    }

    private void clickMouse(Minecraft minecraft) {
        if (clickMouse == null) {
            clickMouse = ReflectionHelper.findMethod(Minecraft.class, minecraft,
                    new String[]{"clickMouse", "func_147116_af"});
            leftClickCounter = ReflectionHelper.findField(Minecraft.class, "leftClickCounter", "field_71429_W");
        }
        try {
            // In 1.8 the synthetic click ignores the manual click cooldown.
            int previousCounter = leftClickCounter.getInt(minecraft);
            leftClickCounter.setInt(minecraft, 0);
            try {
                clickMouse.invoke(minecraft);
            } finally {
                if (leftClickCounter.getInt(minecraft) == 0) {
                    leftClickCounter.setInt(minecraft, previousCounter);
                }
            }
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Cannot invoke the vanilla mouse attack", exception);
        }
    }
}
