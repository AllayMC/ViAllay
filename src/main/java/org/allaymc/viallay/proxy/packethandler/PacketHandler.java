package org.allaymc.viallay.proxy.packethandler;

import io.netty.channel.ChannelFutureListener;
import net.raphimc.netminecraft.packet.Packet;
import org.allaymc.viallay.proxy.session.ProxyConnection;

import java.util.List;

/**
 * Base class for packet handlers that can intercept and process packets
 * in the proxy pipeline.
 */
public abstract class PacketHandler {

    protected final ProxyConnection proxyConnection;

    public PacketHandler(ProxyConnection proxyConnection) {
        this.proxyConnection = proxyConnection;
    }

    /**
     * Handle a packet from the client to the proxy.
     *
     * @param packet    The packet to handle
     * @param listeners List of listeners to add for the write operation
     * @return true to continue processing, false to stop and not forward the packet
     */
    public boolean handleC2P(Packet packet, List<ChannelFutureListener> listeners) throws Exception {
        return true;
    }

    /**
     * Handle a packet from the proxy to the server (received from server, sending to client).
     *
     * @param packet    The packet to handle
     * @param listeners List of listeners to add for the write operation
     * @return true to continue processing, false to stop and not forward the packet
     */
    public boolean handleP2S(Packet packet, List<ChannelFutureListener> listeners) throws Exception {
        return true;
    }
}
