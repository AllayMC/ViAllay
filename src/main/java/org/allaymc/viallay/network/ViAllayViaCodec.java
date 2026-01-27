package org.allaymc.viallay.network;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.platform.ViaCodecHandler;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.allaymc.viallay.ViAllay;

/**
 * ViaVersion codec handler for ViAllay.
 * Handles protocol translation between Java Edition versions and to Bedrock.
 */
@Slf4j
public class ViAllayViaCodec extends ViaCodecHandler {

    public static final String NAME = "via-codec";

    public ViAllayViaCodec(UserConnection user) {
        super(user);
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        var config = ViAllay.getInstance().getConfig();
        if (config.protocolSettings().ignoreProtocolTranslationErrors()) {
            try {
                super.channelRead(ctx, msg);
            } catch (Throwable e) {
                log.error("Protocol translation error occurred", e);
            }
        } else {
            super.channelRead(ctx, msg);
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        var config = ViAllay.getInstance().getConfig();
        if (config.loggingSettings().protocolDebug()) {
            log.error("Exception in ViaCodec for {}", ctx.channel().remoteAddress(), cause);
        }
        super.exceptionCaught(ctx, cause);
    }
}
