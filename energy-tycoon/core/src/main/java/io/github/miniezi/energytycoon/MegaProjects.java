package io.github.miniezi.energytycoon;
import java.util.List;
public final class MegaProjects {
 private MegaProjects(){}
 public record Project(String name,long energy,long reward,int license,int tech,String item,long items,String chemical,long mb){}
 public static final List<Project> ALL=List.of(
 new Project("Региональная электросеть",100_000_000L,5000,2,2,"minecraft:iron_ingot",4096,"mekanism:oxygen",256000),
 new Project("Национальная энергосистема",1_000_000_000L,30000,3,4,"minecraft:copper_ingot",16384,"mekanism:steam",2000000),
 new Project("Промышленный комплекс",10_000_000_000L,200000,3,5,"mekanism:ingot_steel",65536,"mekanism:sulfuric_acid",8000000),
 new Project("Ядерная программа",100_000_000_000L,1000000,4,6,"mekanism:ingot_lead",131072,"mekanism:sodium",32000000),
 new Project("Международная энергосеть",1_000_000_000_000L,8000000,5,7,"minecraft:gold_ingot",262144,"mekanism:hydrogen",128000000),
 new Project("Энергетическая сверхкорпорация",10_000_000_000_000L,50000000,5,7,"minecraft:iron_ingot",1048576,"mekanism:ethene",512000000));
}
