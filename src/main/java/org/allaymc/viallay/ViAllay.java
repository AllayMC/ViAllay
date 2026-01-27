package org.allaymc.viallay;

import eu.okaeri.configs.ConfigManager;
import eu.okaeri.configs.yaml.snakeyaml.YamlSnakeYamlConfigurer;
import io.netty.channel.Channel;
import io.netty.channel.group.ChannelGroup;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.util.concurrent.GlobalEventExecutor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.allaymc.api.plugin.Plugin;
import org.allaymc.viallay.config.ViAllayConfig;
import org.allaymc.viallay.protocol.ViAllayProtocolTranslator;
import org.allaymc.viallay.proxy.ViAllayProxyServer;

import java.nio.file.Path;

/**
 * ViAllay - A plugin that brings Via*™ technology to AllayMC,
 * allowing Java Edition players to join Bedrock Edition servers.
 *
 * Based on ViaProxy architecture for proper ViaVersion/ViaBedrock integration.
 *
 * @author daoge_cmd
 */
@Slf4j
public class ViAllay extends Plugin {

    @Getter
    private static ViAllay instance;

    @Getter
    private ViAllayConfig config;

    @Getter
    private ViAllayProxyServer proxyServer;

    @Getter
    private ViAllayProtocolTranslator protocolTranslator;

    @Getter
    private final ChannelGroup connectedClients = new DefaultChannelGroup(GlobalEventExecutor.INSTANCE);

    @Override
    public void onLoad() {
        instance = this;
        log.info("ViAllay is loading...");

        // Load configuration
        loadConfig();
    }

    @Override
    public void onEnable() {
        log.info("ViAllay is enabling...");

        try {
            // Initialize ViaVersion protocol translator (must be done before starting network)
            protocolTranslator = new ViAllayProtocolTranslator(this);
            protocolTranslator.init();

            // Start proxy network server
            proxyServer = new ViAllayProxyServer(this);
            proxyServer.start();

            log.info("ViAllay enabled! Java Edition players can now connect on port {}", config.getBindPort());
            log.info("Bedrock backend connection will use {}:{}", config.getBedrockHost(), config.getBedrockPort());

            if (!config.isOnlineMode()) {
                log.info("Running in OFFLINE mode - no Mojang authentication required");
            } else {
                log.info("Running in ONLINE mode - Mojang authentication enabled");
            }

        } catch (Exception e) {
            log.error("Failed to enable ViAllay", e);
            throw new RuntimeException("Failed to enable ViAllay", e);
        }
    }

    @Override
    public void onDisable() {
        log.info("ViAllay is disabling...");

        // Shutdown network server
        if (proxyServer != null) {
            proxyServer.shutdown();
        }

        // Shutdown protocol translator
        if (protocolTranslator != null) {
            protocolTranslator.shutdown();
        }

        log.info("ViAllay disabled!");
    }

    private void loadConfig() {
        Path configPath = getPluginContainer().dataFolder().resolve("viallay.yml");
        config = ConfigManager.create(ViAllayConfig.class, it -> {
            it.withConfigurer(new YamlSnakeYamlConfigurer());
            it.withBindFile(configPath);
            it.withRemoveOrphans(true);
            it.saveDefaults();
            it.load(true);
        });
        log.info("ViAllay configuration loaded");
    }
}
