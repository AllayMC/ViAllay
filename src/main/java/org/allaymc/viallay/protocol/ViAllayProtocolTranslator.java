package org.allaymc.viallay.protocol;

import com.viaversion.viabackwards.ViaBackwardsPlatformImpl;
import com.viaversion.viarewind.ViaRewindPlatformImpl;
import com.viaversion.viaversion.ViaManagerImpl;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.protocols.v1_20_3to1_20_5.Protocol1_20_3To1_20_5;
import lombok.extern.slf4j.Slf4j;
import net.raphimc.viabedrock.ViaBedrockPlatformImpl;
import org.allaymc.viallay.ViAllay;
import org.allaymc.viallay.protocol.platform.ViAllayViaLegacyPlatform;
import org.allaymc.viallay.protocol.platform.ViAllayViaPlatform;
import org.allaymc.viallay.protocol.platform.ViAllayViaPlatformLoader;
import org.allaymc.viallay.protocol.platform.ViAllayViaInjector;

import java.util.function.Supplier;

/**
 * Initializes and manages the ViaVersion protocol translation stack.
 * This includes ViaVersion, ViaBackwards, ViaRewind, ViaLegacy, and ViaBedrock.
 */
@Slf4j
public class ViAllayProtocolTranslator {

    private final ViAllay plugin;
    private ViAllayViaPlatform viaPlatform;
    private boolean initialized = false;

    public ViAllayProtocolTranslator(ViAllay plugin) {
        this.plugin = plugin;
    }

    /**
     * Initialize the ViaVersion protocol stack.
     */
    public void init() {
        if (initialized) {
            log.warn("Protocol translator already initialized");
            return;
        }

        log.info("Initializing ViaVersion protocol stack...");

        try {
            // Create platform implementation
            viaPlatform = new ViAllayViaPlatform(plugin);

            // Platform suppliers for Via* implementations
            // These will initialize ViaBackwards, ViaRewind, ViaLegacy, and ViaBedrock
            @SuppressWarnings("unchecked")
            Supplier<?>[] platformSuppliers = new Supplier[] {
                    ViaBackwardsPlatformImpl::new,
                    ViaRewindPlatformImpl::new,
                    ViAllayViaLegacyPlatform::new,
                    ViaBedrockPlatformImpl::new
            };

            // Initialize ViaVersion manager with all platforms
            // This method handles Via.init() internally and initializes all platforms
            ViaManagerImpl.initAndLoad(
                    viaPlatform,
                    new ViAllayViaInjector(),
                    null,  // No command handler needed
                    new ViAllayViaPlatformLoader(plugin),
                    () -> {
                        // Initialize all Via* platforms (ViaBackwards, ViaRewind, ViaLegacy, ViaBedrock)
                        for (Supplier<?> platformSupplier : platformSuppliers) {
                            platformSupplier.get();
                        }
                    }
            );

            // Disable strict error handling for 1.20.3 -> 1.20.5 protocol translation
            // This allows the proxy to handle some protocol edge cases more gracefully
            Protocol1_20_3To1_20_5.strictErrorHandling = false;

            initialized = true;
            log.info("ViaVersion protocol stack initialized successfully");

            // Log supported versions
            logSupportedVersions();

        } catch (Exception e) {
            log.error("Failed to initialize ViaVersion protocol stack", e);
            throw new RuntimeException("Failed to initialize protocol translator", e);
        }
    }

    /**
     * Log supported protocol versions.
     */
    private void logSupportedVersions() {
        // Java versions
        var javaVersions = ProtocolVersion.getProtocols().stream()
                .filter(ProtocolVersion::isKnown)
                .filter(v -> !v.getName().startsWith("Bedrock"))
                .toList();

        if (!javaVersions.isEmpty()) {
            String minJava = javaVersions.stream()
                    .min((a, b) -> Integer.compare(a.getVersion(), b.getVersion()))
                    .map(ProtocolVersion::getName)
                    .orElse("unknown");
            String maxJava = javaVersions.stream()
                    .max((a, b) -> Integer.compare(a.getVersion(), b.getVersion()))
                    .map(ProtocolVersion::getName)
                    .orElse("unknown");
            log.info("Supported Java protocol versions: {} to {}", minJava, maxJava);
        }

        // Log Bedrock version info
        log.info("Target: Bedrock Edition via ViaBedrock translation");
    }

    /**
     * Shutdown the protocol translator.
     */
    public void shutdown() {
        if (!initialized) {
            return;
        }

        log.info("Shutting down protocol translator...");
        initialized = false;
    }

    /**
     * Check if the translator is initialized.
     */
    public boolean isInitialized() {
        return initialized;
    }
}
