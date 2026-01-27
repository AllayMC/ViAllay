package org.allaymc.viallay.protocol.platform;

import com.viaversion.viaversion.api.platform.ViaInjector;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.libs.gson.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.allaymc.viallay.network.ViAllayViaCodec;

/**
 * ViaVersion injector implementation for ViAllay.
 * Since ViAllay manages its own network pipeline, this is a no-op injector.
 */
@Slf4j
public class ViAllayViaInjector implements ViaInjector {

    @Override
    public void inject() throws Exception {
        // No-op: ViAllay manages its own Netty pipeline
        log.debug("ViaVersion injector called - ViAllay handles pipeline injection directly");
    }

    @Override
    public void uninject() throws Exception {
        // No-op
        log.debug("ViaVersion uninject called");
    }

    @Override
    public boolean lateProtocolVersionSetting() {
        return true;
    }

    @Override
    public ProtocolVersion getServerProtocolVersion() throws Exception {
        // Return Bedrock protocol version placeholder
        // Actual version is determined per-connection
        return ProtocolVersion.unknown;
    }

    @Override
    public String getEncoderName() {
        return ViAllayViaCodec.NAME;
    }

    @Override
    public String getDecoderName() {
        return ViAllayViaCodec.NAME;
    }

    @Override
    public JsonObject getDump() {
        JsonObject dump = new JsonObject();
        dump.addProperty("injectorType", "ViAllay");
        dump.addProperty("lateProtocolVersionSetting", true);
        return dump;
    }
}
