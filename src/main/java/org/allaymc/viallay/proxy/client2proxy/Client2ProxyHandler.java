package org.allaymc.viallay.proxy.client2proxy;

import com.google.common.collect.Lists;
import com.google.common.net.HostAndPort;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import io.netty.channel.*;
import lombok.extern.slf4j.Slf4j;
import net.raphimc.netminecraft.constants.ConnectionState;
import net.raphimc.netminecraft.constants.IntendedState;
import net.raphimc.netminecraft.packet.Packet;
import net.raphimc.netminecraft.packet.impl.handshaking.C2SHandshakingClientIntentionPacket;
import net.raphimc.viabedrock.api.BedrockProtocolVersion;
import org.allaymc.viallay.ViAllay;
import org.allaymc.viallay.proxy.packethandler.*;
import org.allaymc.viallay.proxy.proxy2server.Proxy2ServerChannelInitializer;
import org.allaymc.viallay.proxy.proxy2server.Proxy2ServerHandler;
import org.allaymc.viallay.proxy.session.BedrockProxyConnection;
import org.allaymc.viallay.proxy.session.DummyProxyConnection;
import org.allaymc.viallay.proxy.session.ProxyConnection;
import org.allaymc.viallay.proxy.util.ChannelUtil;
import org.allaymc.viallay.proxy.util.CloseAndReturn;
import org.allaymc.viallay.proxy.util.ExceptionUtil;
import org.allaymc.viallay.proxy.util.ThrowingChannelFutureListener;

import java.net.ConnectException;
import java.net.InetSocketAddress;
import java.net.PortUnreachableException;
import java.nio.channels.UnresolvedAddressException;
import java.util.List;

/**
 * Handles packets from Java clients to the proxy.
 */
@Slf4j
public class Client2ProxyHandler extends SimpleChannelInboundHandler<Packet> {

    private ProxyConnection proxyConnection;

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        super.channelActive(ctx);
        this.proxyConnection = new DummyProxyConnection(ctx.channel());
        ViAllay.getInstance().getConnectedClients().add(ctx.channel());
        log.info("Client connected: {}", ctx.channel().remoteAddress());
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        super.channelInactive(ctx);
        if (this.proxyConnection instanceof DummyProxyConnection) return;

        try {
            if (this.proxyConnection.getChannel() != null) {
                this.proxyConnection.getChannel().close();
            }
        } catch (Throwable ignored) {
        }

        log.info("Client disconnected: {}", ctx.channel().remoteAddress());
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, Packet packet) throws Exception {
        if (this.proxyConnection.isClosed()) return;

        if (this.proxyConnection.getC2pConnectionState() == ConnectionState.HANDSHAKING) {
            if (packet instanceof C2SHandshakingClientIntentionPacket handshakePacket) {
                this.handleHandshake(handshakePacket);
            } else {
                throw new IllegalStateException("Unexpected packet in HANDSHAKING state");
            }
            return;
        }

        // Process through packet handler chain
        final List<ChannelFutureListener> listeners = Lists.newArrayList(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
        for (PacketHandler packetHandler : this.proxyConnection.getPacketHandlers()) {
            if (!packetHandler.handleC2P(packet, listeners)) {
                return;
            }
        }

        // Forward to server
        this.proxyConnection.getChannel().writeAndFlush(packet).addListeners(listeners.toArray(new ChannelFutureListener[0]));
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        ExceptionUtil.handleNettyException(ctx, cause, this.proxyConnection, true);
    }

    private void handleHandshake(C2SHandshakingClientIntentionPacket packet) {
        final ProtocolVersion clientVersion = ProtocolVersion.getProtocol(packet.protocolVersion);

        if (packet.intendedState == null) {
            throw CloseAndReturn.INSTANCE;
        }

        this.proxyConnection.setClientVersion(clientVersion);
        this.proxyConnection.setC2pConnectionState(packet.intendedState.getConnectionState());

        if (!ProtocolVersion.isRegistered(clientVersion.getVersionType(), clientVersion.getOriginalVersion())) {
            this.proxyConnection.kickClient("Your client version is not supported!");
        }

        // Get target server address from config (ViAllay connects to a fixed Bedrock server)
        final ViAllay plugin = ViAllay.getInstance();
        final InetSocketAddress serverAddress = new InetSocketAddress(
                plugin.getConfig().getBedrockHost(),
                plugin.getConfig().getBedrockPort()
        );
        final ProtocolVersion serverVersion = BedrockProtocolVersion.bedrockLatest;

        final String[] handshakeParts = new String[]{packet.address};

        HostAndPort clientHandshakeAddress;
        try {
            clientHandshakeAddress = HostAndPort.fromParts(handshakeParts[0], packet.port);
        } catch (Throwable e) {
            clientHandshakeAddress = null;
        }

        ChannelUtil.disableAutoRead(this.proxyConnection.getC2P());

        this.connect(serverAddress, serverVersion, clientVersion, packet.intendedState, clientHandshakeAddress, handshakeParts);
    }

    private void connect(
            InetSocketAddress serverAddress,
            ProtocolVersion serverVersion,
            ProtocolVersion clientVersion,
            IntendedState intendedState,
            HostAndPort clientHandshakeAddress,
            String[] handshakeParts
    ) {
        // Create BedrockProxyConnection for Bedrock server
        final BedrockProxyConnection proxyConnection = new BedrockProxyConnection(
                new Proxy2ServerChannelInitializer(Proxy2ServerHandler::new),
                this.proxyConnection.getC2P()
        );

        this.proxyConnection = proxyConnection;
        this.proxyConnection.getC2P().attr(ProxyConnection.PROXY_CONNECTION_ATTRIBUTE_KEY).set(this.proxyConnection);
        this.proxyConnection.setClientVersion(clientVersion);
        this.proxyConnection.setClientHandshakeAddress(clientHandshakeAddress);
        this.proxyConnection.setC2pConnectionState(intendedState.getConnectionState());

        // Add packet handlers
        this.proxyConnection.getPacketHandlers().add(new StatusPacketHandler(this.proxyConnection));
        this.proxyConnection.getPacketHandlers().add(new CompressionPacketHandler(this.proxyConnection));
        this.proxyConnection.getPacketHandlers().add(new LoginPacketHandler(this.proxyConnection));
        this.proxyConnection.getPacketHandlers().add(new DisconnectPacketHandler(this.proxyConnection));
        // ConfigurationPacketHandler is required for 1.20.2+ clients
        if (clientVersion.newerThanOrEqualTo(ProtocolVersion.v1_20_2) || serverVersion.newerThanOrEqualTo(ProtocolVersion.v1_20_2)) {
            this.proxyConnection.getPacketHandlers().add(new ConfigurationPacketHandler(this.proxyConnection));
        }
        this.proxyConnection.getPacketHandlers().add(new UnexpectedPacketHandler(this.proxyConnection));

        log.info("[{} <-> {}] Connecting to {}", clientVersion.getName(), serverVersion.getName(), serverAddress);

        final int handshakePort = clientHandshakeAddress != null ? clientHandshakeAddress.getPort() : 25565;

        this.proxyConnection.connectToServer(serverAddress, serverVersion).addListeners((ThrowingChannelFutureListener) f -> {
            if (f.isSuccess()) {
                f.channel().eventLoop().submit(() -> {
                    // Send handshake packet to backend
                    final C2SHandshakingClientIntentionPacket newHandshakePacket = new C2SHandshakingClientIntentionPacket(
                            clientVersion.getOriginalVersion(),
                            String.join("\0", handshakeParts),
                            handshakePort,
                            intendedState
                    );
                    this.proxyConnection.getChannel().writeAndFlush(newHandshakePacket).addListeners(
                            ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE,
                            (ChannelFutureListener) f2 -> {
                                if (f2.isSuccess()) {
                                    this.proxyConnection.setP2sConnectionState(intendedState.getConnectionState());
                                    ChannelUtil.restoreAutoRead(this.proxyConnection.getC2P());
                                }
                            }
                    );
                });
            }
        }, (ThrowingChannelFutureListener) f -> {
            if (!f.isSuccess()) {
                if (f.cause() instanceof ConnectException || f.cause() instanceof UnresolvedAddressException || f.cause() instanceof PortUnreachableException) {
                    this.proxyConnection.kickClient("Could not connect to the Bedrock server!");
                } else {
                    log.error("Error while connecting to the backend server", f.cause());
                    this.proxyConnection.kickClient("An error occurred while connecting: " + f.cause().getMessage());
                }
            }
        });
    }
}
