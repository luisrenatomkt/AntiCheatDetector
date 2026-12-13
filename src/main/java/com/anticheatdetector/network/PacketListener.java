package com.anticheatdetector.network;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import net.minecraft.network.play.server.*;
import java.util.concurrent.ConcurrentLinkedQueue;

/** Somente observa: enfileira referências e repassa todos os pacotes sem alteração. */
public final class PacketListener extends ChannelInboundHandlerAdapter {
    public final ConcurrentLinkedQueue<Object> queue = new ConcurrentLinkedQueue<Object>();
    private final NetworkMonitor monitor;

    public PacketListener(NetworkMonitor monitor) { this.monitor = monitor; }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        long now = System.currentTimeMillis();
        monitor.onPacket(now);
        if (msg instanceof S03PacketTimeUpdate) monitor.onTimeUpdate(now);
        else if (msg instanceof S08PacketPlayerPosLook) monitor.onCorrection(now);
        else if (msg instanceof S14PacketEntity || msg instanceof S18PacketEntityTeleport
                || msg instanceof S0BPacketAnimation || msg instanceof S19PacketEntityStatus
                || msg instanceof S23PacketBlockChange) queue.add(msg);
        super.channelRead(ctx, msg);
    }
}
