package io.github.miniezi.energytycoon;
import java.util.List;
public final class ChemicalTrade {
 private ChemicalTrade(){}
 public record Product(String id,String name,int buy,int sell,int license,int tech){}
 public static final List<Product> PRODUCTS=List.of(
 new Product("mekanism:hydrogen","Водород",8,3,2,2),
 new Product("mekanism:oxygen","Кислород",4,1,2,2),
 new Product("mekanism:chlorine","Хлор",12,5,2,2),
 new Product("mekanism:hydrogen_chloride","Хлороводород",24,10,3,5),
 new Product("mekanism:sulfuric_acid","Серная кислота",40,18,3,5),
 new Product("mekanism:ethene","Этилен",36,16,2,3),
 new Product("mekanism:steam","Пар",4,1,3,4),
 new Product("mekanism:sodium","Натрий",60,25,4,6));
 public static final int UNIT=1000;
 public static boolean allowed(int license,int mask,Product p){return license>=p.license()&&Technology.unlocked(mask,p.tech());}
 public static int units(long amount,int rate){return (int)(Math.max(0,Math.min(amount,rate))/UNIT);}
}
