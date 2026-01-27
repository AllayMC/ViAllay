package org.allaymc.viallay.protocol.provider;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.api.protocol.version.VersionType;
import com.viaversion.viaversion.protocol.SpecialProtocolVersion;
import com.viaversion.viaversion.protocol.version.BaseVersionProvider;
import lombok.extern.slf4j.Slf4j;
import net.raphimc.netminecraft.constants.MCVersion;
import org.allaymc.viallay.proxy.session.ProxyConnection;

/**
 * ViaVersion provider that determines the server protocol version
 * for each connection. Based on ViaProxy's ViaProxyVersionProvider.
 * <p>
 * For the client-side (proxy to server), it returns the actual server version.
 * For the server-side (client to proxy), it returns a version close to the client
 * to avoid premature protocol translation during the handshake phase.
 */
@Slf4j
public class ViAllayVersionProvider extends BaseVersionProvider {

    @Override
    public ProtocolVersion getClientProtocol(UserConnection connection) {
        final ProtocolVersion clientProtocol = connection.getProtocolInfo().protocolVersion();
        // Handle special version types (like April Fools versions)
        if (!clientProtocol.isKnown() && ProtocolVersion.isRegistered(VersionType.SPECIAL, clientProtocol.getOriginalVersion())) {
            return ProtocolVersion.getProtocol(VersionType.SPECIAL, clientProtocol.getOriginalVersion());
        }
        return super.getClientProtocol(connection);
    }

    @Override
    public ProtocolVersion getClosestServerProtocol(UserConnection connection) {
        final ProtocolVersion clientProtocol = connection.getProtocolInfo().protocolVersion();

        // For client-side connections (proxy connecting to backend server),
        // return the actual server version from ProxyConnection
        if (connection.isClientSide()) {
            return ProxyConnection.fromUserConnection(connection).getServerVersion();
        }

        // For server-side connections (client connecting to proxy),
        // return a version close to the client version to avoid
        // protocol translation during handshake phase
        if (clientProtocol.getVersionType() == VersionType.RELEASE) {
            if (MCVersion.ALL_VERSIONS.containsKey(clientProtocol.getVersion())) {
                return clientProtocol;
            } else {
                // Version not supported by NetMinecraft - find closest
                return MCVersion.ALL_VERSIONS.keySet().stream()
                        .min((o1, o2) -> {
                            final int diff1 = Math.abs(o1 - clientProtocol.getVersion());
                            final int diff2 = Math.abs(o2 - clientProtocol.getVersion());
                            return Integer.compare(diff1, diff2);
                        })
                        .map(ProtocolVersion::getProtocol)
                        .orElse(ProtocolVersion.unknown);
            }
        } else if (clientProtocol instanceof SpecialProtocolVersion specialProtocolVersion) {
            // Handle special protocol versions (like April Fools snapshots)
            return specialProtocolVersion.getDelegate();
        }

        return ProtocolVersion.v1_7_2;
    }
}
