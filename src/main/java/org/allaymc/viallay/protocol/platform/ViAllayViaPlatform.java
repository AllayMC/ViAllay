package org.allaymc.viallay.protocol.platform;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.libs.gson.JsonObject;
import com.viaversion.viaversion.platform.UserConnectionViaVersionPlatform;
import io.netty.channel.Channel;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.allaymc.viallay.ViAllay;
import org.allaymc.viallay.proxy.session.ProxyConnection;
import org.allaymc.viallay.proxy.util.CloseAndReturn;
import org.allaymc.viallay.util.JLoggerToSLF4J;
import org.slf4j.LoggerFactory;

import java.util.logging.Logger;

/**
 * ViaVersion platform implementation for AllayMC.
 * Extends UserConnectionViaVersionPlatform which provides most functionality.
 */
@Slf4j
public class ViAllayViaPlatform extends UserConnectionViaVersionPlatform {

    @Getter
    private final ViAllay plugin;

    public ViAllayViaPlatform(ViAllay plugin) {
        super(plugin.getPluginContainer().dataFolder().toFile());
        this.plugin = plugin;
    }

    @Override
    public Logger createLogger(String name) {
        return new JLoggerToSLF4J(LoggerFactory.getLogger(name));
    }

    @Override
    public String getPlatformName() {
        return "ViAllay";
    }

    @Override
    public String getPlatformVersion() {
        return plugin.getPluginContainer().descriptor().getVersion();
    }

    @Override
    public boolean kickPlayer(UserConnection connection, String message) {
        Channel channel = connection.getChannel();
        if (channel == null) {
            log.warn("Cannot kick player: channel is null");
            return false;
        }

        log.info("Kicking player at {}: {}", channel.remoteAddress(), message);

        // Try to use ProxyConnection for proper disconnect handling
        ProxyConnection proxyConnection = ProxyConnection.fromChannel(channel);
        if (proxyConnection != null && !proxyConnection.isClosed()) {
            try {
                proxyConnection.kickClient(message);
            } catch (CloseAndReturn ignored) {
                // Expected
            }
            return true;
        }

        // Fallback: just close the channel
        channel.close();
        return true;
    }

    @Override
    public JsonObject getDump() {
        JsonObject dump = new JsonObject();
        dump.addProperty("platform", getPlatformName());
        dump.addProperty("platformVersion", getPlatformVersion());
        dump.addProperty("pluginVersion", getPluginVersion());
        return dump;
    }

    @Override
    public boolean hasPlugin(String name) {
        return org.allaymc.api.server.Server.getInstance().getPluginManager().isPluginEnabled(name);
    }
}
