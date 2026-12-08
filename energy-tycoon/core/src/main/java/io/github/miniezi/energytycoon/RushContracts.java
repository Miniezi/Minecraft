package io.github.miniezi.energytycoon;
import java.util.List;
public final class RushContracts {
 private RushContracts(){}
 public record Order(String name,String item,int amount,long bonus,int license,int days,boolean fluid){}
 public static final List<Order> ORDERS=List.of(
 new Order("Строительные материалы","minecraft:glass",256,350,1,2,false),
 new Order("Кабельное производство","minecraft:copper_ingot",512,900,1,2,false),
 new Order("Поставка металла","minecraft:iron_ingot",512,1200,1,2,false),
 new Order("Керамическое производство","minecraft:brick",1024,1300,1,2,false),
 new Order("Промышленная сталь","mekanism:ingot_steel",2048,6500,2,3,false),
 new Order("Топливный резерв","immersiveengineering:biodiesel",256,2200,2,2,true),
 new Order("Химический заказ","immersiveengineering:ethanol",512,2600,2,2,true),
 new Order("Тяжёлая промышленность","mekanism:ingot_lead",4096,18000,3,3,false),
 new Order("Атомная программа","mekanism:ingot_uranium",8192,90000,4,3,false));
 public static int offer(long day,int license){
  var eligible=new java.util.ArrayList<Integer>();
  for(int n=0;n<ORDERS.size();n++)if(ORDERS.get(n).license()<=license)eligible.add(n);
  return eligible.isEmpty()?-1:eligible.get((int)Math.floorMod(day,eligible.size()));
 }
 public static long advance(long delivered,int count,int target){return Math.min(target,Math.max(0,delivered)+Math.max(0,count));}
}
