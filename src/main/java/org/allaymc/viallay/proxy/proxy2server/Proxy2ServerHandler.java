package org.allaymc.viallay.proxy.proxy2server;

import com.google.common.collect.Lists;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.extern.slf4j.Slf4j;
import net.raphimc.netminecraft.constants.ConnectionState;
import net.raphimc.netminecraft.packet.Packet;
import org.allaymc.viallay.ViAllay;
import org.allaymc.viallay.proxy.packethandler.PacketHandler;
import org.allaymc.viallay.proxy.session.ProxyConnection;
import org.allaymc.viallay.proxy.util.ExceptionUtil;

import java.util.List;

/**
 * Handles packets from the Bedrock server to the proxy.
 */
@Slf4j
public class Proxy2ServerHandler extends SimpleChannelInboundHandler<Packet> {

    private ProxyConnection proxyConnection;

    @Override
    public void channelRegistered(ChannelHandlerContext ctx) throws Exception {
        super.channelRegistered(ctx);
        this.proxyConnection = ProxyConnection.fromChannel(ctx.channel());
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        super.channelInactive(ctx);

        if (ViAllay.getInstance().getConfig().isLogStatusRequests() || this.proxyConnection.getP2sConnectionState() != ConnectionState.STATUS) {
            log.info("Connection to server closed for client: {}", this.proxyConnection.getClientAddressString());
        }

        try {
            this.proxyConnection.getC2P().close();
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, Packet packet) throws Exception {
        if (this.proxyConnection.isClosed()) return;

        // Process through packet handler chain
        final List<ChannelFutureListener> listeners = Lists.newArrayList(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
        for (PacketHandler packetHandler : this.proxyConnection.getPacketHandlers()) {
            if (!packetHandler.handleP2S(packet, listeners)) {
                return;
            }
        }

        // Forward to client
        this.proxyConnection.getC2P().writeAndFlush(packet).addListeners(listeners.toArray(new ChannelFutureListener[0]));
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        ExceptionUtil.handleNettyException(ctx, cause, this.proxyConnection, false);
    }
}
