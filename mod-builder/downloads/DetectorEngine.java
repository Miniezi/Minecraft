package com.detector;

/**
 * Compatibility implementation for the client tick listener.
 * The supplied sources have no packet listeners connected to this engine.
 */
public final class DetectorEngine {
    private long clientTicks;

    public void tick() {
        clientTicks++;
    }

    public long getClientTicks() {
        return clientTicks;
    }
}
