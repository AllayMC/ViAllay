package org.allaymc.viallay.proxy.util;

/**
 * Exception used to signal that the connection should be closed and return from the handler.
 */
public class CloseAndReturn extends RuntimeException {

    public static final CloseAndReturn INSTANCE = new CloseAndReturn();

    private CloseAndReturn() {
        super(null, null, false, false);
    }
}
