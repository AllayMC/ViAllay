package org.allaymc.viallay.proxy.util;

import io.netty.channel.Channel;
import io.netty.util.AttributeKey;

import java.util.Stack;

/**
 * Utility methods for channel operations.
 * Uses a Stack to properly handle nested disable/restore operations.
 */
public class ChannelUtil {

    private static final AttributeKey<Stack<Boolean>> LAST_AUTO_READ = AttributeKey.valueOf("viallay-last-auto-read");

    /**
     * Disables auto-read on the channel, saving the previous state.
     * Can be called multiple times (nested), and each call must be matched with a restoreAutoRead call.
     *
     * @param channel the channel to disable auto-read on
     */
    public static void disableAutoRead(final Channel channel) {
        if (channel.attr(LAST_AUTO_READ).get() == null) {
            channel.attr(LAST_AUTO_READ).set(new Stack<>());
        }

        channel.attr(LAST_AUTO_READ).get().push(channel.config().isAutoRead());
        channel.config().setAutoRead(false);
    }

    /**
     * Restores auto-read on the channel to the state before the last disableAutoRead call.
     * Must be called exactly once for each disableAutoRead call.
     *
     * @param channel the channel to restore auto-read on
     * @throws IllegalStateException if called without a matching disableAutoRead call,
     *                               or if a race condition is detected
     */
    public static void restoreAutoRead(final Channel channel) {
        Stack<Boolean> stack = channel.attr(LAST_AUTO_READ).get();
        if (stack == null || stack.isEmpty()) {
            throw new IllegalStateException("Tried to restore auto read, but it was never disabled");
        }
        if (channel.config().isAutoRead()) {
            throw new IllegalStateException("Race condition detected: Auto read has been enabled somewhere else");
        }
        channel.config().setAutoRead(stack.pop());
    }
}
