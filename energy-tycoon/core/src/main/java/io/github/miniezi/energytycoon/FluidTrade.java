package io.github.miniezi.energytycoon;
import java.util.List;
public final class FluidTrade {
 private FluidTrade(){}
 public record Product(String id,String name,int buy,int sell,int license){}
 public static final List<Product> PRODUCTS=List.of(
 new Product("minecraft:water","Вода",1,0,1),
 new Product("minecraft:lava","Лава",12,2,1),
 new Product("immersiveengineering:creosote","Креозот",8,3,2),
 new Product("immersiveengineering:plant_oil","Растительное масло",12,5,2),
 new Product("immersiveengineering:ethanol","Этанол",16,8,2),
 new Product("immersiveengineering:biodiesel","Биодизель",32,24,2),
 new Product("mekanism:brine","Рассол",10,4,2),
 new Product("mekanism:heavy_water","Тяжёлая вода",40,12,4));
 public static final int UNIT=1000,RATE=4000;
 public static int units(int amount,int available){return Math.max(0,Math.min(amount,available))/UNIT;}
}
