package org.allaymc.viallay.proxy.packethandler;

import io.netty.channel.ChannelFutureListener;
import lombok.extern.slf4j.Slf4j;
import net.raphimc.netminecraft.constants.ConnectionState;
import net.raphimc.netminecraft.packet.Packet;
import net.raphimc.netminecraft.packet.UnknownPacket;
import org.allaymc.viallay.proxy.session.ProxyConnection;

import java.util.List;

/**
 * Handles unexpected or unknown packets.
 * Validates that packets are received in the correct connection state.
 */
@Slf4j
public class UnexpectedPacketHandler extends PacketHandler {

    public UnexpectedPacketHandler(ProxyConnection proxyConnection) {
        super(proxyConnection);
    }

    @Override
    public boolean handleC2P(Packet packet, List<ChannelFutureListener> listeners) throws Exception {
        final ConnectionState connectionState = this.proxyConnection.getC2pConnectionState();

        // Strict validation: HANDSHAKING state should only receive handshake packets
        // Any other packet in HANDSHAKING state is a protocol violation
        if (connectionState == ConnectionState.HANDSHAKING) {
            throw new IllegalStateException("Unexpected packet in " + connectionState + " state: " + packet.getClass().getSimpleName());
        }

        // Debug logging for unknown packets
        if (packet instanceof UnknownPacket unknownPacket) {
            log.debug("Unknown C2P packet in {} state: id=0x{}", connectionState, Integer.toHexString(unknownPacket.packetId));
        }

        return true;
    }

    @Override
    public boolean handleP2S(Packet packet, List<ChannelFutureListener> listeners) throws Exception {
        // Debug logging for unknown packets from server
        if (packet instanceof UnknownPacket unknownPacket) {
            final ConnectionState connectionState = this.proxyConnection.getP2sConnectionState();
            log.debug("Unknown P2S packet in {} state: id=0x{}", connectionState, Integer.toHexString(unknownPacket.packetId));
        }

        return true;
    }
}
