package org.allaymc.viallay.proxy.client2proxy;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.platform.ViaChannelInitializer;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import lombok.extern.slf4j.Slf4j;
import net.raphimc.netminecraft.constants.MCPipeline;
import net.raphimc.netminecraft.netty.codec.NoReadFlowControlHandler;
import net.raphimc.netminecraft.netty.connection.MinecraftChannelInitializer;
import net.raphimc.netminecraft.packet.registry.DefaultPacketRegistry;
import org.allaymc.viallay.network.ViAllayViaCodec;

import java.util.function.Supplier;

/**
 * Initializes the Netty pipeline for incoming Java client connections.
 */
@Slf4j
public class Client2ProxyChannelInitializer extends MinecraftChannelInitializer {

    public Client2ProxyChannelInitializer(Supplier<ChannelHandler> handlerSupplier) {
        super(handlerSupplier);
    }

    @Override
    protected void initChannel(Channel channel) {
        super.initChannel(channel);

        // Set up packet registry for the client side (false = client-bound)
        channel.attr(MCPipeline.PACKET_REGISTRY_ATTRIBUTE_KEY).set(new DefaultPacketRegistry(false, -1));

        // Create ViaVersion user connection
        final UserConnection user = ViaChannelInitializer.createUserConnection(channel, false);

        // Add ViaVersion codec before the packet codec
        channel.pipeline().addBefore(MCPipeline.PACKET_CODEC_HANDLER_NAME, ViAllayViaCodec.NAME, new ViAllayViaCodec(user));

        // Add flow control handler after ViaVersion codec
        channel.pipeline().addAfter(ViAllayViaCodec.NAME, "via-" + MCPipeline.FLOW_CONTROL_HANDLER_NAME, new NoReadFlowControlHandler());

        log.debug("Initialized client channel: {}", channel.remoteAddress());
    }
}
