package io.github.miniezi.energytycoon;
import java.util.List;
public final class SupplyContracts {
 private SupplyContracts(){}
 public record Order(String item,String name,long count,long bonus,int license){}
 public static final List<Order> ORDERS=List.of(
  new Order("minecraft:iron_ingot","Сталь и железо",256,300,1),
  new Order("minecraft:copper_ingot","Кабельная промышленность",1024,1200,1),
  new Order("minecraft:glass","Строительное остекление",4096,3500,2),
  new Order("minecraft:brick","Промышленное строительство",8192,9000,2),
  new Order("minecraft:gold_ingot","Электроника",16384,35000,3),
  new Order("minecraft:iron_ingot","Тяжёлое машиностроение",65536,120000,4),
  new Order("minecraft:copper_ingot","Национальная электросеть",262144,500000,5));
 public static long advance(long delivered,long target,int amount){
  if(delivered<0||target<0||amount<0)throw new IllegalArgumentException("delivery");
  return delivered>=target?target:delivered+Math.min(target-delivered,amount);
 }
}
