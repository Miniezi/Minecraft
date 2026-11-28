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
    private CompoundTag energy = new CompoundTag();
    private CompoundTag tiers = new CompoundTag();
    private CompoundTag statistics = new CompoundTag();
    private final java.util.Map<String,Long> used = new java.util.HashMap<>();
    private long tick = Long.MIN_VALUE;
    private static final long[] UPGRADE = {5000,50000,500000,5000000};
    public int tier(UUID player) { return Math.max(1,Math.min(5,tiers.getInt(key(player)))); }
    public boolean upgrade(UUID player) {
        int tier=tier(player);
        if(tier>=5 || !debit(player,UPGRADE[tier-1])) return false;
        tiers.putInt(key(player),tier+1); setDirty(); return true;
    }
    public int receive(UUID owner,int request,long now,boolean simulate) {
        if(mode==Mode.UNSET || request<=0) return 0;
        String k=key(owner);
        if(now!=tick) { used.clear(); tick=now; }
        long allowed=Math.max(0,Economy.gridLimit(tier(owner))-used.getOrDefault(k,0L));
        int accepted=(int)Math.min(request,allowed);
        if(accepted==0) return 0;
        var settlement=Economy.settle(accepted,energy.getLong(k));
        if(settlement.coins()>0 && balance(owner)>Long.MAX_VALUE-settlement.coins()) return 0;
        if(!simulate) {
            if(settlement.coins()>0) credit(owner,settlement.coins());
            energy.putLong(k,settlement.remainderFE());
            used.merge(k,(long)accepted,Long::sum);
            long previous=statistics.getLong(k);
            statistics.putLong(k,previous>Long.MAX_VALUE-accepted?Long.MAX_VALUE:previous+accepted);
            setDirty();
        }
        return accepted;
    }
    public long totalEnergy(UUID owner) { return statistics.getLong(key(owner)); }
    public boolean transfer(UUID from,UUID to,long amount) {
        if(mode!=Mode.FREE_MARKET || amount<=0 || from.equals(to)) return false;
        if(balance(to)>Long.MAX_VALUE-amount || !debit(from,amount)) return false;
        credit(to,amount); return true;
    }
    public static WorldEconomy get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
            new SavedData.Factory<>(WorldEconomy::new, WorldEconomy::load), "energy_tycoon_economy");
    }
    public static WorldEconomy load(CompoundTag tag, HolderLookup.Provider provider) {
        WorldEconomy data = new WorldEconomy();
        data.mode = Mode.valueOf(tag.getString("mode"));
        data.balances = tag.getCompound("balances").copy();
        data.energy=tag.getCompound("energy").copy(); data.tiers=tag.getCompound("tiers").copy(); data.statistics=tag.getCompound("statistics").copy();
        return data;
    }
    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putString("mode", mode.name());
        tag.put("balances", balances.copy());
        tag.put("energy",energy.copy()); tag.put("tiers",tiers.copy()); tag.put("statistics",statistics.copy());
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
