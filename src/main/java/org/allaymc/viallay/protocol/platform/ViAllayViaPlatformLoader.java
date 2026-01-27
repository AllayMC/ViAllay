package org.allaymc.viallay.protocol.platform;

import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.platform.ViaPlatformLoader;
import com.viaversion.viaversion.api.protocol.version.VersionProvider;
import com.viaversion.viaversion.protocols.v1_8to1_9.provider.CompressionProvider;
import lombok.extern.slf4j.Slf4j;
import net.raphimc.viabedrock.protocol.provider.NettyPipelineProvider;
import org.allaymc.viallay.ViAllay;
import org.allaymc.viallay.protocol.provider.ViAllayCompressionProvider;
import org.allaymc.viallay.protocol.provider.ViAllayNettyPipelineProvider;
import org.allaymc.viallay.protocol.provider.ViAllayVersionProvider;

/**
 * ViaVersion platform loader for ViAllay.
 * Registers custom providers for protocol handling.
 */
@Slf4j
public class ViAllayViaPlatformLoader implements ViaPlatformLoader {

    private final ViAllay plugin;

    public ViAllayViaPlatformLoader(ViAllay plugin) {
        this.plugin = plugin;
    }

    @Override
    public void load() {
        log.info("Loading ViAllay ViaVersion providers...");

        // Register ViaVersion providers
        Via.getManager().getProviders().use(VersionProvider.class, new ViAllayVersionProvider());
        Via.getManager().getProviders().use(CompressionProvider.class, new ViAllayCompressionProvider());

        // Register ViaBedrock providers
        Via.getManager().getProviders().use(NettyPipelineProvider.class, new ViAllayNettyPipelineProvider());

        log.info("ViAllay ViaVersion providers loaded");
    }

    @Override
    public void unload() {
        log.info("Unloading ViAllay ViaVersion providers...");
    }
}
