package org.allaymc.viallay.proxy.proxy2server;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.platform.ViaChannelInitializer;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import lombok.extern.slf4j.Slf4j;
import net.raphimc.netminecraft.constants.ConnectionState;
import net.raphimc.netminecraft.constants.MCPipeline;
import net.raphimc.netminecraft.netty.codec.NoReadFlowControlHandler;
import net.raphimc.netminecraft.netty.connection.MinecraftChannelInitializer;
import net.raphimc.netminecraft.packet.registry.DefaultPacketRegistry;
import net.raphimc.viabedrock.api.BedrockProtocolVersion;
import net.raphimc.viabedrock.netty.BatchLengthCodec;
import net.raphimc.viabedrock.netty.DisconnectHandler;
import net.raphimc.viabedrock.netty.PacketCodec;
import net.raphimc.viabedrock.netty.raknet.MessageCodec;
import net.raphimc.viabedrock.netty.util.DatagramCodec;
import net.raphimc.viabedrock.protocol.RakNetStatusProtocol;
import org.allaymc.viallay.network.ViAllayViaCodec;
import org.allaymc.viallay.proxy.session.ProxyConnection;

import java.util.function.Supplier;

/**
 * Initializes the Netty pipeline for outgoing connections to the Bedrock server.
 */
@Slf4j
public class Proxy2ServerChannelInitializer extends MinecraftChannelInitializer {

    public Proxy2ServerChannelInitializer(Supplier<ChannelHandler> handlerSupplier) {
        super(handlerSupplier);
    }

    @Override
    protected void initChannel(Channel channel) {
        final ProxyConnection proxyConnection = ProxyConnection.fromChannel(channel);

        super.initChannel(channel);

        // Set up packet registry for the server side (true = server-bound)
        channel.attr(MCPipeline.PACKET_REGISTRY_ATTRIBUTE_KEY).set(new DefaultPacketRegistry(true, proxyConnection.getClientVersion().getVersion()));

        // Create ViaVersion user connection
        final UserConnection user = ViaChannelInitializer.createUserConnection(channel, true);
        proxyConnection.setUserConnection(user);

        // Add ViaVersion codec before the packet codec
        channel.pipeline().addBefore(MCPipeline.PACKET_CODEC_HANDLER_NAME, ViAllayViaCodec.NAME, new ViAllayViaCodec(user));
        channel.pipeline().addAfter(ViAllayViaCodec.NAME, "via-" + MCPipeline.FLOW_CONTROL_HANDLER_NAME, new NoReadFlowControlHandler());

        // Handle Bedrock-specific pipeline setup
        if (proxyConnection.getServerVersion().equals(BedrockProtocolVersion.bedrockLatest)) {
            // Remove standard Java compression/encryption handlers
            channel.pipeline().remove(MCPipeline.COMPRESSION_HANDLER_NAME);
            channel.pipeline().remove(MCPipeline.ENCRYPTION_HANDLER_NAME);

            if (proxyConnection.getC2pConnectionState() != ConnectionState.STATUS) {
                // Full Bedrock connection pipeline
                channel.pipeline().addBefore(MCPipeline.SIZER_HANDLER_NAME, DisconnectHandler.NAME, new DisconnectHandler());
                channel.pipeline().addBefore(MCPipeline.SIZER_HANDLER_NAME, MessageCodec.NAME, new MessageCodec());
                channel.pipeline().replace(MCPipeline.SIZER_HANDLER_NAME, MCPipeline.SIZER_HANDLER_NAME, new BatchLengthCodec());
                channel.pipeline().addBefore(ViAllayViaCodec.NAME, PacketCodec.NAME, new PacketCodec());
            } else {
                // Status ping pipeline (uses datagram)
                channel.pipeline().replace(MCPipeline.SIZER_HANDLER_NAME, DatagramCodec.NAME, new DatagramCodec());
                user.getProtocolInfo().getPipeline().add(RakNetStatusProtocol.INSTANCE);
            }
        }

        log.debug("Initialized server channel for Bedrock connection");
    }
}
