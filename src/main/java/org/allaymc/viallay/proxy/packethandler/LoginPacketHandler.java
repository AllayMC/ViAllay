package org.allaymc.viallay.proxy.packethandler;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import io.netty.channel.ChannelFutureListener;
import lombok.extern.slf4j.Slf4j;
import net.raphimc.netminecraft.constants.ConnectionState;
import net.raphimc.netminecraft.packet.Packet;
import net.raphimc.netminecraft.packet.impl.login.*;
import org.allaymc.viallay.proxy.session.ProxyConnection;
import org.allaymc.viallay.proxy.util.ChannelUtil;

import java.util.List;

/**
 * Handles login-related packets.
 */
@Slf4j
public class LoginPacketHandler extends PacketHandler {

    public LoginPacketHandler(ProxyConnection proxyConnection) {
        super(proxyConnection);
    }

    @Override
    public boolean handleC2P(Packet packet, List<ChannelFutureListener> listeners) throws Exception {
        if (packet instanceof C2SLoginHelloPacket helloPacket) {
            this.proxyConnection.setUsername(helloPacket.name);
            this.proxyConnection.setPlayerUuid(helloPacket.uuid);
            log.info("Player {} (UUID: {}) logging in", helloPacket.name, helloPacket.uuid);
        } else if (packet instanceof C2SLoginKeyPacket keyPacket) {
            log.debug("Received encryption response from client");
        } else if (packet instanceof C2SLoginAcknowledgedPacket) {
            log.debug("Client acknowledged login success");
        }
        return true;
    }

    @Override
    public boolean handleP2S(Packet packet, List<ChannelFutureListener> listeners) throws Exception {
        if (packet instanceof S2CLoginHelloPacket helloPacket) {
            log.debug("Server encryption request");
        } else if (packet instanceof S2CLoginGameProfilePacket profilePacket) {
            // Determine next state based on client version
            final ConnectionState nextState = this.proxyConnection.getClientVersion().newerThanOrEqualTo(ProtocolVersion.v1_20_2)
                    ? ConnectionState.CONFIGURATION
                    : ConnectionState.PLAY;

            log.info("Login success for player {} (UUID: {}). Next state: {}",
                    profilePacket.name, profilePacket.uuid, nextState);
            this.proxyConnection.setUsername(profilePacket.name);
            this.proxyConnection.setPlayerUuid(profilePacket.uuid);

            // Disable auto read while state transition happens
            ChannelUtil.disableAutoRead(this.proxyConnection.getChannel());
            listeners.add(f -> {
                if (f.isSuccess() && nextState != ConnectionState.CONFIGURATION) {
                    // For pre-1.20.2 clients, transition directly to PLAY state
                    this.proxyConnection.setC2pConnectionState(nextState);
                    this.proxyConnection.setP2sConnectionState(nextState);
                    ChannelUtil.restoreAutoRead(this.proxyConnection.getChannel());
                }
            });
        } else if (packet instanceof S2CLoginDisconnectPacket disconnectPacket) {
            log.info("Login disconnect: {}", disconnectPacket.reason);
        } else if (packet instanceof S2CLoginCompressionPacket compressionPacket) {
            log.debug("Server enabled compression with threshold: {}", compressionPacket.compressionThreshold);
        }
        return true;
    }
}
