package org.allaymc.viallay.protocol.platform;

import com.viaversion.viaversion.api.Via;
import net.raphimc.vialegacy.ViaLegacyPlatformImpl;

/**
 * ViaLegacy platform implementation for ViAllay.
 */
public class ViAllayViaLegacyPlatform extends ViaLegacyPlatformImpl {

    @Override
    public String getCpeAppName() {
        return Via.getPlatform().getPlatformName() + " " + Via.getPlatform().getPlatformVersion();
    }
}
