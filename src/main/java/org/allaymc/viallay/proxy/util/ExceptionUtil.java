package org.allaymc.viallay.proxy.util;

import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import lombok.extern.slf4j.Slf4j;
import org.allaymc.viallay.ViAllay;
import org.allaymc.viallay.proxy.session.ProxyConnection;

import java.nio.channels.ClosedChannelException;

/**
 * Utility methods for exception handling.
 */
@Slf4j
public class ExceptionUtil {

    /**
     * Handle exceptions from Netty channels.
     *
     * @param ctx             the channel handler context
     * @param cause           the exception that was caught
     * @param proxyConnection the proxy connection, may be null
     * @param fromClient      true if the exception originated from the client side
     */
    public static void handleNettyException(ChannelHandlerContext ctx, Throwable cause, ProxyConnection proxyConnection, boolean fromClient) {
        // Check if channel is still open first
        if (!ctx.channel().isOpen()) {
            return;
        }

        // Silently ignore closed channel exceptions
        if (cause instanceof ClosedChannelException) {
            return;
        }

        // Handle CloseAndReturn by closing the channel
        if (cause instanceof CloseAndReturn) {
            ctx.channel().close();
            return;
        }

        // Check if we should suppress client protocol errors
        var config = ViAllay.getInstance().getConfig();
        if (!fromClient || !config.protocolSettings().suppressClientProtocolErrors()) {
            log.error("Caught unhandled netty exception", cause);

            try {
                if (proxyConnection != null && !proxyConnection.isClosed()) {
                    proxyConnection.kickClient("§cAn unhandled error occurred in your connection and it has been closed.\n§aError details:§f" + prettyPrint(cause));
                }
            } catch (Throwable ignored) {
            }
        }

        ctx.channel().close();
    }

    /**
     * Format an exception and its cause chain into a readable string.
     *
     * @param t the throwable to format
     * @return a formatted string with the exception chain
     */
    public static String prettyPrint(Throwable t) {
        final StringBuilder msg = new StringBuilder();

        // Unwrap encoder/decoder exceptions to get the root cause
        if (t instanceof EncoderException && t.getCause() != null) {
            t = t.getCause();
        }
        if (t instanceof DecoderException && t.getCause() != null) {
            t = t.getCause();
        }

        // Build the error chain
        while (t != null) {
            msg.append("\n");
            msg.append("§c").append(t.getClass().getSimpleName()).append("§7: §f").append(t.getMessage());
            t = t.getCause();
            if (t != null) {
                msg.append(" §9Caused by");
            }
        }

        return msg.toString();
    }
}
