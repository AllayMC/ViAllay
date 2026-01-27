package org.allaymc.viallay.proxy.packethandler;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import io.netty.channel.ChannelFutureListener;
import lombok.extern.slf4j.Slf4j;
import net.raphimc.netminecraft.constants.MCPipeline;
import net.raphimc.netminecraft.packet.Packet;
import net.raphimc.netminecraft.packet.impl.login.S2CLoginCompressionPacket;
import net.raphimc.netminecraft.packet.impl.login.S2CLoginGameProfilePacket;
import net.raphimc.netminecraft.packet.impl.play.S2CPlaySetCompressionPacket;
import org.allaymc.viallay.ViAllay;
import org.allaymc.viallay.proxy.session.ProxyConnection;
import org.allaymc.viallay.proxy.util.ChannelUtil;

import java.util.List;

/**
 * Handles compression setup packets.
 * Manages both login-time compression and mid-session compression changes.
 */
@Slf4j
public class CompressionPacketHandler extends PacketHandler {

    public CompressionPacketHandler(ProxyConnection proxyConnection) {
        super(proxyConnection);
    }

    @Override
    public boolean handleP2S(Packet packet, List<ChannelFutureListener> listeners) throws Exception {
        if (packet instanceof S2CPlaySetCompressionPacket setCompressionPacket) {
            // Handle mid-session compression threshold change
            log.debug("Server changed compression threshold to: {}", setCompressionPacket.compressionThreshold);
            this.proxyConnection.getChannel().attr(MCPipeline.COMPRESSION_THRESHOLD_ATTRIBUTE_KEY).set(setCompressionPacket.compressionThreshold);
            // Don't forward to client - handled internally
            return false;
        } else if (packet instanceof S2CLoginGameProfilePacket) {
            // When login succeeds, check if we should enable client compression
            if (this.proxyConnection.getClientVersion().newerThanOrEqualTo(ProtocolVersion.v1_8)) {
                var config = ViAllay.getInstance().getConfig();
                int configThreshold = config.getCompressionThreshold();
                Integer currentThreshold = this.proxyConnection.getC2P().attr(MCPipeline.COMPRESSION_THRESHOLD_ATTRIBUTE_KEY).get();

                // Enable compression if configured and not already enabled
                if (configThreshold > -1 && (currentThreshold == null || currentThreshold == -1)) {
                    ChannelUtil.disableAutoRead(this.proxyConnection.getChannel());

                    this.proxyConnection.getC2P().writeAndFlush(new S2CLoginCompressionPacket(configThreshold)).addListeners(
                            ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE,
                            (ChannelFutureListener) f -> {
                                if (f.isSuccess()) {
                                    log.debug("Enabled client compression with threshold: {}", configThreshold);
                                    this.proxyConnection.getC2P().attr(MCPipeline.COMPRESSION_THRESHOLD_ATTRIBUTE_KEY).set(configThreshold);
                                    ChannelUtil.restoreAutoRead(this.proxyConnection.getChannel());
                                }
                            }
                    );
                }
            }
        } else if (packet instanceof S2CLoginCompressionPacket loginCompressionPacket) {
            // Handle login-time compression from server
            log.debug("Server enabled compression with threshold: {}", loginCompressionPacket.compressionThreshold);
            this.proxyConnection.getChannel().attr(MCPipeline.COMPRESSION_THRESHOLD_ATTRIBUTE_KEY).set(loginCompressionPacket.compressionThreshold);
            // Don't forward to client - we handle client compression separately
            return false;
        }

        return true;
    }
}
