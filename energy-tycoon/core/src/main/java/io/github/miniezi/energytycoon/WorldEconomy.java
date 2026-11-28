package io.github.miniezi.energytycoon;

import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

public final class WorldEconomy extends SavedData {
    public enum Mode { UNSET, COOPERATIVE, COMPETITIVE, FREE_MARKET }
    private Mode mode = Mode.UNSET;
    private CompoundTag balances = new CompoundTag();
    public static WorldEconomy get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
            new SavedData.Factory<>(WorldEconomy::new, WorldEconomy::load), "energy_tycoon_economy");
    }
    public static WorldEconomy load(CompoundTag tag, HolderLookup.Provider provider) {
        WorldEconomy data = new WorldEconomy();
        data.mode = Mode.valueOf(tag.getString("mode"));
        data.balances = tag.getCompound("balances").copy();
        return data;
    }
    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putString("mode", mode.name());
        tag.put("balances", balances.copy());
        return tag;
    }
    public Mode mode() { return mode; }
    public boolean choose(Mode requested) {
        if (mode != Mode.UNSET || requested == Mode.UNSET) return false;
        mode = requested; setDirty(); return true;
    }
    private String key(UUID player) {
        if (mode == Mode.UNSET) throw new IllegalStateException("Select world mode first");
        return mode == Mode.COOPERATIVE ? "shared" : player.toString();
    }
    public long balance(UUID player) {
        String key = key(player);
        if (!balances.contains(key)) { balances.putLong(key, Economy.STARTING_BALANCE); setDirty(); }
        return balances.getLong(key);
    }
    public boolean debit(UUID player, long amount) {
        if (amount <= 0) throw new IllegalArgumentException("amount");
        long balance = balance(player);
        if (balance < amount) return false;
        balances.putLong(key(player), balance - amount); setDirty(); return true;
    }
    public void credit(UUID player, long amount) {
        if (amount <= 0) throw new IllegalArgumentException("amount");
        balances.putLong(key(player), Math.addExact(balance(player), amount)); setDirty();
    }
}
