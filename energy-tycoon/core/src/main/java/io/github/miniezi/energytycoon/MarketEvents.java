package io.github.miniezi.energytycoon;
import java.util.List;
import java.util.Set;
public final class MarketEvents {
 private MarketEvents(){}
 public record Event(String name,String description,int percent,Set<String> products){}
 public static final List<Event> EVENTS=List.of(
 new Event("Стабильный рынок","Обычные условия торговли",100,Set.of()),
 new Event("Строительный бум","Повышенный спрос на стекло и кирпич",150,Set.of("minecraft:glass","minecraft:brick")),
 new Event("Электрификация","Повышенный спрос на медь и железо",140,Set.of("minecraft:copper_ingot","minecraft:iron_ingot")),
 new Event("Промышленный заказ","Повышенный спрос на сталь и осмий",160,Set.of("mekanism:ingot_steel","immersiveengineering:ingot_steel","mekanism:ingot_osmium")),
 new Event("Избыток металлов","Снижение спроса на медь, железо и золото",75,Set.of("minecraft:copper_ingot","minecraft:iron_ingot","minecraft:gold_ingot")),
 new Event("Топливный сезон","Повышенный спрос на биодизель и этанол",150,Set.of("immersiveengineering:biodiesel","immersiveengineering:ethanol")));
 public static int index(long day){return (int)Math.floorMod(Math.floorDiv(day,3),EVENTS.size());}
 public static int daysLeft(long day){return 3-(int)Math.floorMod(day,3);}
 public static long quote(String id,long base,long day){
  if(base<=0)return 0;var e=EVENTS.get(index(day));
  return e.products().contains(id)?Math.max(1,base*e.percent()/100):base;
 }
}
