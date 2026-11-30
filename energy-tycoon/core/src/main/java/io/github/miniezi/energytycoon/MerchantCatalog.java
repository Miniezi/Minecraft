package io.github.miniezi.energytycoon;
import java.util.List;
public final class MerchantCatalog {
 private MerchantCatalog(){}
 public record Offer(String id,long price,int stock,int license){}
 public record Specialist(String name,List<Offer> pool){}
 private static Offer o(String id,long p,int s,int l){return new Offer(id,p,s,l);}
 public static final List<Specialist> TYPES=List.of(
 new Specialist("Инженер-изобретатель",List.of(o("mekanism:speed_upgrade",240,4,1),o("mekanism:energy_upgrade",180,4,1),o("mekanism:gas_upgrade",350,3,2),o("mekanism:filter_upgrade",500,2,2),o("mekanism:anchor_upgrade",2500,1,3),o("mekanism:muffling_upgrade",150,4,1))),
 new Specialist("Коллекционер редкостей",List.of(o("minecraft:echo_shard",1200,2,2),o("minecraft:heart_of_the_sea",2500,1,2),o("minecraft:nether_star",12000,1,4),o("minecraft:elytra",25000,1,4),o("minecraft:shulker_shell",900,4,2),o("minecraft:enchanted_golden_apple",6000,1,3))),
 new Specialist("Архитектор",List.of(o("minecraft:sea_lantern",30,32,0),o("minecraft:pearlescent_froglight",45,32,0),o("minecraft:ochre_froglight",45,32,0),o("minecraft:verdant_froglight",45,32,0),o("minecraft:chiseled_bookshelf",25,16,0),o("minecraft:decorated_pot",40,8,0))),
 new Specialist("Поставщик экспедиций",List.of(o("minecraft:prismarine_shard",20,32,1),o("minecraft:blaze_rod",45,16,1),o("minecraft:ghast_tear",180,4,2),o("minecraft:phantom_membrane",100,8,1),o("minecraft:nautilus_shell",250,4,1),o("minecraft:dragon_breath",300,4,3))));
 public record Request(String id,int count,long reward,int license){}
 public static final List<List<Request>> REQUESTS=List.of(
  List.of(new Request("minecraft:iron_ingot",32,280,1),new Request("minecraft:copper_ingot",64,400,1),new Request("mekanism:ingot_steel",32,480,2)),
  List.of(new Request("minecraft:gold_ingot",32,520,1),new Request("minecraft:lapis_lazuli",64,380,1),new Request("minecraft:quartz",64,600,2)),
  List.of(new Request("minecraft:glass",64,190,1),new Request("minecraft:brick",64,260,1),new Request("minecraft:stone_bricks",64,300,1)),
  List.of(new Request("minecraft:paper",64,100,1),new Request("minecraft:bread",32,160,1),new Request("minecraft:coal",64,320,1)));
 public static Request request(int type,long cycle){
  var pool=REQUESTS.get(type);return pool.get((int)Math.floorMod(cycle+type,pool.size()));
 }
 public static final int SLOTS=4;
 public static long cycle(long day){return Math.floorDiv(day,3);}
 public static Offer offer(int type,int slot,long cycle){
  if(type<0||type>=TYPES.size()||slot<0||slot>=SLOTS)throw new IllegalArgumentException("merchant");
  var pool=TYPES.get(type).pool();
  int offset=(int)Math.floorMod(cycle+type*2L,pool.size());
  return pool.get((offset+slot)%pool.size());
 }
 public static boolean exclusive(String id){return TYPES.stream().flatMap(t->t.pool().stream()).anyMatch(o->o.id().equals(id));}
}
