package io.github.miniezi.energytycoon;
import java.util.Map;
public final class TradeRules {
 private TradeRules(){}
 private static final Map<String,Long> BUY=Map.of("minecraft:raw_iron",12L,"minecraft:raw_copper",8L,"minecraft:raw_gold",24L,"minecraft:coal",4L);
 private static final Map<String,Long> SELL=Map.of("minecraft:iron_ingot",7L,"minecraft:copper_ingot",5L,"minecraft:gold_ingot",13L,"minecraft:glass",2L,"minecraft:brick",3L);
 public static long buy(String id){return BUY.getOrDefault(id,0L);}
 public static long sell(String id){return SELL.getOrDefault(id,0L);}
}
