package org.allaymc.viallay.proxy.packethandler;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.netty.channel.ChannelFutureListener;
import lombok.extern.slf4j.Slf4j;
import net.raphimc.netminecraft.packet.Packet;
import net.raphimc.netminecraft.packet.impl.status.C2SStatusPingRequestPacket;
import net.raphimc.netminecraft.packet.impl.status.C2SStatusRequestPacket;
import net.raphimc.netminecraft.packet.impl.status.S2CStatusPongResponsePacket;
import net.raphimc.netminecraft.packet.impl.status.S2CStatusResponsePacket;
import org.allaymc.viallay.ViAllay;
import org.allaymc.viallay.config.ViAllayConfig;
import org.allaymc.viallay.proxy.session.ProxyConnection;

import java.util.List;

/**
 * Handles server status (ping/MOTD) packets.
 * Supports custom MOTD and max players configuration.
 */
@Slf4j
public class StatusPacketHandler extends PacketHandler {

    public StatusPacketHandler(ProxyConnection proxyConnection) {
        super(proxyConnection);
    }

    @Override
    public boolean handleC2P(Packet packet, List<ChannelFutureListener> listeners) throws Exception {
        if (packet instanceof C2SStatusRequestPacket) {
            log.debug("Client requested server status");
        } else if (packet instanceof C2SStatusPingRequestPacket pingPacket) {
            log.debug("Client ping request: {}", pingPacket.startTime);
        }
        return true;
    }

    @Override
    public boolean handleP2S(Packet packet, List<ChannelFutureListener> listeners) throws Exception {
        if (packet instanceof S2CStatusPongResponsePacket) {
            // Close connection after pong response
            listeners.add(ChannelFutureListener.CLOSE);
        } else if (packet instanceof S2CStatusResponsePacket statusResponsePacket) {
            ViAllayConfig config = ViAllay.getInstance().getConfig();

            if (config.isLogStatusRequests()) {
                log.info("Sending status response to {}", this.proxyConnection.getClientAddressString());
            }

            // Apply custom MOTD and max players if configured
            String customMotd = config.getMotd();
            int maxPlayers = config.getMaxPlayers();

            if (!customMotd.isEmpty() || maxPlayers >= 0) {
                try {
                    JsonObject statusJson = JsonParser.parseString(statusResponsePacket.statusJson).getAsJsonObject();

                    // Apply custom MOTD
                    if (!customMotd.isEmpty()) {
                        // Convert legacy color codes (& -> §)
                        String formattedMotd = customMotd.replace('&', '§');
                        statusJson.addProperty("description", formattedMotd);
                    }

                    // Apply custom max players
                    if (maxPlayers >= 0) {
                        JsonObject players = statusJson.getAsJsonObject("players");
                        if (players != null) {
                            players.addProperty("max", maxPlayers);
                        }
                    }

                    statusResponsePacket.statusJson = statusJson.toString();
                } catch (Exception e) {
                    log.warn("Failed to modify status response JSON", e);
                }
            }
        }

        return true;
    }
}
