package io.github.miniezi.energytycoon;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class MarketCatalog {
    private MarketCatalog() {}
    public record Offer(String id, long price, Item item) {}
    private static final Map<String,Long> RAW = Map.of("minecraft:raw_iron",12L,"minecraft:raw_copper",8L,"minecraft:coal",4L,"minecraft:raw_gold",24L);
    private static final Set<String> DECOR = Set.of("chipped","rechiseled","framedblocks","mcwbridges","mcwdoors","mcwlights");
    private static final Set<String> VANILLA = Set.of("stone","cobblestone","glass","bricks","dirt","sand","gravel","oak_planks","spruce_planks","stone_bricks");
    public static List<Offer> offers() {
        var result = new ArrayList<Offer>();
        for(var e:RAW.entrySet())add(result,e.getKey(),e.getValue());
        for(var e:Equipment.CATALOG)add(result,e.id(),e.price());
        for(var e:TradeRules.IMPORTS)add(result,e.id(),e.price());
        for (var id : BuiltInRegistries.BLOCK.keySet()) {
            String path = id.getPath();
            boolean vanilla = id.getNamespace().equals("minecraft") && (VANILLA.contains(path) || path.endsWith("_concrete") || path.endsWith("_terracotta") || path.endsWith("_stained_glass") || path.endsWith("_planks") || path.endsWith("_stairs") || path.endsWith("_slab") || path.endsWith("_wall") || path.endsWith("_fence") || path.endsWith("_carpet") || path.endsWith("_wool"));
            boolean decor = DECOR.contains(id.getNamespace()) && !path.contains("creative") && !path.contains("debug") && !path.contains("creative") && !path.contains("infinite") && !path.contains("command") && !path.contains("spawner");
            if (vanilla || decor) add(result,id.toString(),vanilla?4:8);
        }
        var unique=new TreeMap<String,Offer>();
        for(var offer:result)unique.putIfAbsent(offer.id(),offer);
        result=new ArrayList<>(unique.values());
        return List.copyOf(result);
    }
    private static void add(List<Offer> result,String id,long price) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        if (item != Items.AIR && !MerchantCatalog.exclusive(id)) result.add(new Offer(id,price,item));
    }
}
