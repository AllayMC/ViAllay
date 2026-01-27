package org.allaymc.viallay.protocol.provider;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.protocols.v1_8to1_9.provider.CompressionProvider;
import lombok.extern.slf4j.Slf4j;
import net.raphimc.netminecraft.constants.MCPipeline;

/**
 * ViaVersion compression provider for ViAllay.
 * Handles enabling compression on Java client connections using netminecraft.
 */
@Slf4j
public class ViAllayCompressionProvider extends CompressionProvider {

    @Override
    public void handlePlayCompression(UserConnection user, int threshold) {
        // Only client-side connections (proxy to server) should handle PLAY state compression
        // Server-side connections (client to proxy) use the CompressionPacketHandler instead
        if (!user.isClientSide()) {
            throw new IllegalStateException("PLAY state Compression packet is unsupported");
        }

        log.debug("Enabling compression with threshold {} for {}", threshold, user.getChannel().remoteAddress());

        // Set compression threshold using netminecraft's attribute
        user.getChannel().attr(MCPipeline.COMPRESSION_THRESHOLD_ATTRIBUTE_KEY).set(threshold);
    }
}
