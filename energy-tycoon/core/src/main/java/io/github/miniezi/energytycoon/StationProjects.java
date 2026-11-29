package io.github.miniezi.energytycoon;
import java.util.List;
import java.util.HashSet;
public final class StationProjects {
 private StationProjects(){}
 public record Material(String id,int count){}
 public record Project(String name,int license,int width,int depth,int height,String note,List<Material> materials){}
 private static Material m(String id,int count){return new Material(id,count);}
 public static final List<Project> PROJECTS=List.of(
  new Project("Ветровой парк",0,25,25,24,"Четыре независимые установки IE",List.of(m("immersiveengineering:windmill",4),m("immersiveengineering:dynamo",4),m("immersiveengineering:connector_lv",12),m("immersiveengineering:wirecoil_copper",32),m("minecraft:stone_bricks",256),m("energy_tycoon:grid_terminal",1))),
  new Project("Дизельная электростанция",2,25,21,12,"Генератор, топливный цех и склад",List.of(m("immersiveengineering:heavy_engineering",24),m("immersiveengineering:light_engineering",24),m("immersiveengineering:generator",4),m("immersiveengineering:radiator",12),m("mekanism:basic_mechanical_pipe",64),m("mekanism:advanced_universal_cable",48),m("minecraft:stone_bricks",512),m("energy_tycoon:grid_terminal",1))),
  new Project("Паротурбинный комплекс",3,31,31,25,"Резерв материалов для турбины и обвязки",List.of(m("mekanismgenerators:turbine_casing",240),m("mekanismgenerators:turbine_rotor",8),m("mekanismgenerators:turbine_blade",16),m("mekanismgenerators:rotational_complex",1),m("mekanismgenerators:saturating_condenser",16),m("mekanismgenerators:turbine_vent",32),m("mekanismgenerators:turbine_valve",4),m("mekanism:elite_universal_cable",64))),
  new Project("Атомный энергоблок",4,41,41,30,"Реакторная зона и резерв охлаждения",List.of(m("mekanismgenerators:fission_reactor_casing",256),m("mekanismgenerators:fission_fuel_assembly",32),m("mekanismgenerators:control_rod_assembly",8),m("mekanismgenerators:fission_reactor_port",8),m("mekanismgenerators:reactor_glass",64),m("mekanism:ultimate_universal_cable",64),m("minecraft:stone_bricks",1024))),
  new Project("Термоядерный комплекс",5,49,49,32,"Реактор, лазерный пуск, топливные линии",List.of(m("mekanismgenerators:fusion_reactor_frame",64),m("mekanismgenerators:fusion_reactor_controller",1),m("mekanismgenerators:fusion_reactor_port",6),m("mekanismgenerators:laser_focus_matrix",1),m("mekanism:laser",8),m("mekanism:laser_amplifier",4),m("mekanism:ultimate_universal_cable",128),m("minecraft:stone_bricks",2048))));
 public static long estimate(Project p,java.util.function.ToLongFunction<String> price){
  long total=0;var seen=new HashSet<String>();
  for(var m:p.materials()){
   long unit=price.applyAsLong(m.id());
   if(unit<=0||m.count()<=0||!seen.add(m.id()))return -1;
   total=Math.addExact(total,Math.multiplyExact(unit,m.count()));
  }
  return total;
 }
 public static long nominalPrice(String id){
  if(id.equals("minecraft:stone_bricks"))return 4;
  for(var e:Equipment.CATALOG)if(e.id().equals(id))return e.price();
  return -1;
 }
}
