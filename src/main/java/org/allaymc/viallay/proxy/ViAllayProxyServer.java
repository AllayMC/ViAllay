package org.allaymc.viallay.proxy;

import io.netty.channel.Channel;
import io.netty.channel.group.ChannelGroup;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.util.concurrent.GlobalEventExecutor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.raphimc.netminecraft.constants.MCPipeline;
import net.raphimc.netminecraft.netty.connection.NetServer;
import org.allaymc.viallay.ViAllay;
import org.allaymc.viallay.proxy.client2proxy.Client2ProxyChannelInitializer;
import org.allaymc.viallay.proxy.client2proxy.Client2ProxyHandler;
import org.allaymc.viallay.proxy.session.ProxyConnection;

import java.net.InetSocketAddress;

/**
 * Proxy server that accepts Java Edition client connections and forwards to Bedrock backend.
 */
@Slf4j
public class ViAllayProxyServer {

    private final ViAllay plugin;
    @Getter
    private final ChannelGroup connectedClients = new DefaultChannelGroup(GlobalEventExecutor.INSTANCE);

    private NetServer netServer;

    public ViAllayProxyServer(ViAllay plugin) {
        this.plugin = plugin;
    }

    public void start() throws Exception {
        final String host = plugin.getConfig().getBindAddress();
        final int port = plugin.getConfig().getBindPort();
        final InetSocketAddress address = new InetSocketAddress(host, port);

        // Enable optimized pipeline for better performance
        MCPipeline.useOptimizedPipeline();

        // Create and bind the server
        netServer = new NetServer(new Client2ProxyChannelInitializer(Client2ProxyHandler::new));
        netServer.bind(address, false);

        log.info("ViAllay proxy server started on {}:{}", host, port);
    }

    public void shutdown() {
        log.info("Shutting down ViAllay proxy server...");

        if (netServer != null) {
            // Kick all connected clients
            for (Channel channel : connectedClients) {
                try {
                    ProxyConnection proxyConnection = ProxyConnection.fromChannel(channel);
                    if (proxyConnection != null) {
                        proxyConnection.kickClient("ViAllay is shutting down");
                    }
                } catch (Throwable ignored) {
                }
            }

            // Close server channel
            if (netServer.getChannel() != null) {
                netServer.getChannel().close();
            }
        }

        log.info("ViAllay proxy server stopped");
    }
}
