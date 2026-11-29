package io.github.miniezi.energytycoon;
import java.util.Map;
import java.util.List;
public final class TradeRules {
 private TradeRules(){}
 public record Material(String id,long price,int license){}
 public static final List<Material> IMPORTS=List.of(
 new Material("minecraft:raw_iron",12,1),new Material("minecraft:raw_copper",8,1),
 new Material("minecraft:raw_gold",24,1),new Material("minecraft:coal",4,1),
 new Material("minecraft:sand",4,1),new Material("minecraft:clay_ball",3,1),
 new Material("minecraft:gravel",4,1),new Material("minecraft:oak_log",5,1),
 new Material("minecraft:redstone",5,2),new Material("minecraft:quartz",8,2),
 new Material("mekanism:raw_osmium",18,2),new Material("mekanism:raw_tin",12,2),
 new Material("mekanism:raw_lead",16,3),new Material("mekanism:raw_uranium",40,4));
 public static final List<Material> EXPORTS=List.of(
 new Material("minecraft:iron_ingot",7,1),new Material("minecraft:copper_ingot",5,1),
 new Material("minecraft:gold_ingot",13,1),new Material("minecraft:glass",2,1),
 new Material("minecraft:brick",3,1),new Material("mekanism:ingot_osmium",10,2),
 new Material("mekanism:ingot_tin",7,2),new Material("mekanism:ingot_lead",9,3),
 new Material("mekanism:ingot_uranium",22,4),new Material("mekanism:ingot_steel",12,2),
 new Material("immersiveengineering:ingot_steel",12,2),new Material("minecraft:paper",1,1));
 private static Material find(List<Material> list,String id){for(var m:list)if(m.id().equals(id))return m;return null;}
 public static long buy(String id){var m=find(IMPORTS,id);return m==null?0:m.price();}
 public static long sell(String id){var m=find(EXPORTS,id);return m==null?0:m.price();}
 public static int importLicense(String id){var m=find(IMPORTS,id);return m==null?Integer.MAX_VALUE:m.license();}
 public static int exportLicense(String id){var m=find(EXPORTS,id);return m==null?Integer.MAX_VALUE:m.license();}
}
