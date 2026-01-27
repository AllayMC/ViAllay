package org.allaymc.viallay.config;

import eu.okaeri.configs.OkaeriConfig;
import eu.okaeri.configs.annotation.Comment;
import eu.okaeri.configs.annotation.CustomKey;
import eu.okaeri.configs.annotation.Header;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * Configuration for ViAllay plugin.
 * Allows Java Edition players to join AllayMC Bedrock servers.
 *
 * @author daoge_cmd
 */
@Getter
@Accessors(fluent = true)
@Header("ViAllay Configuration")
@Header("Allows Java Edition players to join AllayMC Bedrock servers")
@Header("")
@Header("For more information, see: https://github.com/AllayMC/ViAllay")
public class ViAllayConfig extends OkaeriConfig {

    @CustomKey("network-settings")
    private NetworkSettings networkSettings = new NetworkSettings();

    @CustomKey("bedrock-backend-settings")
    private BedrockBackendSettings bedrockBackendSettings = new BedrockBackendSettings();

    @CustomKey("protocol-settings")
    private ProtocolSettings protocolSettings = new ProtocolSettings();

    @CustomKey("server-status-settings")
    private ServerStatusSettings serverStatusSettings = new ServerStatusSettings();

    @CustomKey("logging-settings")
    private LoggingSettings loggingSettings = new LoggingSettings();

    @CustomKey("authentication-settings")
    private AuthenticationSettings authenticationSettings = new AuthenticationSettings();

    // ==================== Network Settings ====================

    @Getter
    @Setter
    @Accessors(fluent = true)
    public static class NetworkSettings extends OkaeriConfig {

        @Comment("The address to bind the Java Edition server")
        @Comment("Use 0.0.0.0 to listen on all interfaces")
        @CustomKey("bind-address")
        private String bindAddress = "0.0.0.0";

        @Comment("The port for Java Edition clients to connect")
        @Comment("Default Minecraft Java port is 25565")
        @CustomKey("bind-port")
        private int bindPort = 25565;

        @Comment("Connection timeout in milliseconds")
        @Comment("How long to wait when connecting to the Bedrock backend")
        @CustomKey("connect-timeout")
        private int connectTimeout = 8000;
    }

    // ==================== Bedrock Backend Settings ====================

    @Getter
    @Setter
    @Accessors(fluent = true)
    public static class BedrockBackendSettings extends OkaeriConfig {

        @Comment("The host address of the Bedrock server to connect to")
        @Comment("Usually 127.0.0.1 for local AllayMC server")
        @CustomKey("bedrock-host")
        private String bedrockHost = "127.0.0.1";

        @Comment("The port of the Bedrock server")
        @Comment("Default Bedrock port is 19132")
        @CustomKey("bedrock-port")
        private int bedrockPort = 19132;
    }

    // ==================== Protocol Settings ====================

    @Getter
    @Setter
    @Accessors(fluent = true)
    public static class ProtocolSettings extends OkaeriConfig {

        @Comment("Compression threshold in bytes")
        @Comment("Packets larger than this will be compressed")
        @Comment("Set to -1 to disable compression, 0 to compress all packets")
        @CustomKey("compression-threshold")
        private int compressionThreshold = 256;

        @Comment("Whether to ignore protocol translation errors")
        @Comment("When enabled, errors are logged but don't disconnect the player")
        @Comment("When disabled, translation errors disconnect the player")
        @CustomKey("ignore-protocol-translation-errors")
        private boolean ignoreProtocolTranslationErrors = false;

        @Comment("Whether to suppress client protocol errors in the console")
        @Comment("Useful to reduce log spam from invalid packets")
        @CustomKey("suppress-client-protocol-errors")
        private boolean suppressClientProtocolErrors = false;
    }

    // ==================== Server Status Settings ====================

    @Getter
    @Setter
    @Accessors(fluent = true)
    public static class ServerStatusSettings extends OkaeriConfig {

        @Comment("Custom MOTD to show in the server list")
        @Comment("Leave empty to use the backend server's MOTD")
        @Comment("Supports legacy color codes with & prefix (e.g., &aGreen text)")
        private String motd = "";

        @Comment("Maximum players to show in the server list")
        @Comment("Set to -1 to use the backend server's value")
        @CustomKey("max-players")
        private int maxPlayers = -1;
    }

    // ==================== Logging Settings ====================

    @Getter
    @Setter
    @Accessors(fluent = true)
    public static class LoggingSettings extends OkaeriConfig {

        @Comment("Whether to log player IP addresses")
        @Comment("Disable for privacy compliance (GDPR, etc.)")
        @CustomKey("log-ips")
        private boolean logIps = true;

        @Comment("Whether to log server list ping requests")
        @Comment("Can generate a lot of log entries on busy servers")
        @CustomKey("log-status-requests")
        private boolean logStatusRequests = false;

        @Comment("Enable detailed protocol debug logging")
        @Comment("Warning: This generates a lot of log output!")
        @CustomKey("protocol-debug")
        private boolean protocolDebug = false;
    }

    // ==================== Authentication Settings ====================

    @Getter
    @Setter
    @Accessors(fluent = true)
    public static class AuthenticationSettings extends OkaeriConfig {

        @Comment("Whether to require Mojang/Microsoft authentication for Java clients")
        @Comment("When enabled, clients must have a valid Minecraft account")
        @Comment("When disabled (offline mode), any username is accepted")
        @Comment("NOTE: Online mode authentication is not yet implemented")
        @CustomKey("online-mode")
        private boolean onlineMode = false;
    }

    // ==================== Convenience Methods ====================

    public String getBindAddress() {
        return networkSettings.bindAddress();
    }

    public int getBindPort() {
        return networkSettings.bindPort();
    }

    public int getConnectTimeout() {
        return networkSettings.connectTimeout();
    }

    public String getBedrockHost() {
        return bedrockBackendSettings.bedrockHost();
    }

    public int getBedrockPort() {
        return bedrockBackendSettings.bedrockPort();
    }

    public int getCompressionThreshold() {
        return protocolSettings.compressionThreshold();
    }

    public String getMotd() {
        return serverStatusSettings.motd();
    }

    public int getMaxPlayers() {
        return serverStatusSettings.maxPlayers();
    }

    public boolean isLogIps() {
        return loggingSettings.logIps();
    }

    public boolean isLogStatusRequests() {
        return loggingSettings.logStatusRequests();
    }

    public boolean isProtocolDebug() {
        return loggingSettings.protocolDebug();
    }

    public boolean isOnlineMode() {
        return authenticationSettings.onlineMode();
    }
}
