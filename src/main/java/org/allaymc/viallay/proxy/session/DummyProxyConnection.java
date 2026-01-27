package org.allaymc.viallay.proxy.session;

import io.netty.channel.Channel;

/**
 * Dummy proxy connection used before the actual connection is established.
 */
public class DummyProxyConnection extends ProxyConnection {

    public DummyProxyConnection(Channel c2p) {
        super(null, c2p);
    }
}
