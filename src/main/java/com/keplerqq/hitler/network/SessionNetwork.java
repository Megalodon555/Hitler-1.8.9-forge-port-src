// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.network;

import com.keplerqq.hitler.HitlerMod;
import io.netty.channel.Channel;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;

public final class SessionNetwork {
    private static final String HANDLER = "hitler";
    private final HitlerMod mod;
    private volatile NetworkManager attached;

    public SessionNetwork(HitlerMod mod) {
        this.mod = mod;
    }

    @SubscribeEvent
    public void onConnect(FMLNetworkEvent.ClientConnectedToServerEvent event) {
        attach(event.manager);
    }

    @SubscribeEvent
    public synchronized void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        if (attached == event.manager) {
            attached = null;
        }
        removeHandler(event.manager);
    }

    public synchronized void attach(NetworkManager manager) {
        if (!HitlerMod.isActive() || attached == manager || !manager.isChannelOpen()) {
            return;
        }

        NetworkManager previous = attached;
        attached = manager;
        if (previous != null) {
            removeHandler(previous);
        }
        Channel channel = manager.channel();
        channel.eventLoop().execute(() -> {
            if (attached == manager && HitlerMod.isActive() && channel.isOpen()
                    && channel.pipeline().get("packet_handler") != null && channel.pipeline().get(HANDLER) == null) {
                channel.pipeline().addBefore("packet_handler", HANDLER, new PacketHandler());
            }
        });
    }

    public synchronized void detach() {
        NetworkManager manager = attached;
        attached = null;
        if (manager != null) {
            removeHandler(manager);
        }
    }

    private void removeHandler(NetworkManager manager) {
        Channel channel = manager.channel();
        if (channel != null && channel.isOpen()) {
            channel.eventLoop().execute(() -> {
                if (attached != manager && channel.pipeline().get(HANDLER) != null) {
                    channel.pipeline().remove(HANDLER);
                }
            });
        }
    }

    private final class PacketHandler extends ChannelDuplexHandler {
        @Override
        public void channelRead(ChannelHandlerContext context, Object message) throws Exception {
            if (HitlerMod.isActive() && message instanceof S12PacketEntityVelocity) {
                message = mod.velocity.wrap((S12PacketEntityVelocity) message);
            }
            super.channelRead(context, message);
        }

        @Override
        public void write(ChannelHandlerContext context, Object message, ChannelPromise promise) throws Exception {
            if (HitlerMod.isActive() && mod.freecam.isEnabled() && blocksDuringFreecam(message)) {
                promise.trySuccess();
                return;
            }
            super.write(context, message, promise);
        }
    }

    static boolean blocksDuringFreecam(Object packet) {
        return packet instanceof C0BPacketEntityAction || packet instanceof C03PacketPlayer
                || packet instanceof C02PacketUseEntity || packet instanceof C0APacketAnimation
                || packet instanceof C08PacketPlayerBlockPlacement;
    }
}
