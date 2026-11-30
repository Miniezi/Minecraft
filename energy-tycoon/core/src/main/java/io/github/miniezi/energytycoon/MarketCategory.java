package io.github.miniezi.energytycoon;
public enum MarketCategory {
 START("Старт"), STORAGE("Хранение"), ALL("Все"), RAW("Сырьё"), BUILDING("Строительство"), INDUSTRY("Промышленность"), TOOLS("Инструменты");
 public final String label;
 MarketCategory(String label){this.label=label;}
 public boolean includes(String id){
  if(this==ALL)return true;
  if(id.startsWith("functionalstorage:")||id.startsWith("sophisticatedstorage:")||id.startsWith("ae2:"))return this==STORAGE;
  if(this==STORAGE)return false;
  if(this==START)return java.util.Set.of("minecraft:dirt","minecraft:grass_block","minecraft:oak_sapling","minecraft:oak_log","minecraft:bone_meal","minecraft:water_bucket","minecraft:lava_bucket","minecraft:wheat_seeds","minecraft:potato","minecraft:sugar_cane","minecraft:torch","minecraft:bread","minecraft:bucket","minecraft:iron_pickaxe","minecraft:furnace","minecraft:chest","minecraft:sand","minecraft:clay_ball","minecraft:cobblestone").contains(id);
  if(id.startsWith("minecraft:")){
   String path=id.substring(10);
   if(path.startsWith("raw_")||path.endsWith("_ingot")||java.util.Set.of("coal","redstone","stick","oak_log").contains(path))return this==RAW;
   if(java.util.Set.of("bucket","water_bucket","iron_pickaxe","iron_axe","furnace","chest","torch").contains(path))return this==TOOLS;
   return this==BUILDING;
  }
  if(id.startsWith("mekanism:")||id.startsWith("mekanismgenerators:")||id.startsWith("immersiveengineering:")||id.startsWith("energy_tycoon:")||id.startsWith("bigreactors:"))return this==INDUSTRY;
  return this==BUILDING;
 }
}
