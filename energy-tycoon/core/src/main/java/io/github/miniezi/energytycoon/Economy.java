package io.github.miniezi.energytycoon;

public final class Economy {
    private Economy() {}
    public static final long FE_PER_COIN = 100_000;
    public static final long STARTING_BALANCE = 300;
    public static final long[] GRID_LIMITS = {256,2048,16384,131072,1048576};
    public static long gridLimit(int tier) {
        if (tier < 1 || tier > GRID_LIMITS.length) throw new IllegalArgumentException("tier");
        return GRID_LIMITS[tier-1];
    }
    public static long cost(long unitPrice, int quantity) {
        if (unitPrice <= 0 || quantity <= 0 || quantity > 4096) throw new IllegalArgumentException("price/quantity");
        return Math.multiplyExact(unitPrice, quantity);
    }
    public record Settlement(long coins, long remainderFE) {}
    public static Settlement settle(long acceptedFE, long remainderFE) {
        if (acceptedFE < 0 || remainderFE < 0 || remainderFE >= FE_PER_COIN) throw new IllegalArgumentException("energy");
        long combined = Math.addExact(acceptedFE, remainderFE);
        return new Settlement(combined / FE_PER_COIN, combined % FE_PER_COIN);
    }
}
