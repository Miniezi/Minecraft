package io.github.miniezi.energytycoon;
import java.util.List;
public final class Technology {
 private Technology(){}
 public record Node(String name,String description,long price,int license,int prerequisites){}
 public static final List<Node> NODES=List.of(
 new Node("Возобновляемая энергетика","Солнечные панели и ветрогенераторы Mekanism",400,0,0),
 new Node("Переработка руд","Дробление, обогащение и электрические печи",600,0,0),
 new Node("Химическая промышленность","Электролиз, химические установки и рассол",3500,1,2),
 new Node("Топливная энергетика","Газовые генераторы, дизель и биотопливо",5000,2,4),
 new Node("Паровые турбины","Промышленные турбины и котлы",18000,3,8),
 new Node("Глубокая переработка","Химическое обогащение и очистка руд",22000,3,4),
 new Node("Ядерные реакторы","Деление и реакторы Extreme Reactors",120000,4,16|32),
 new Node("Термоядерный синтез","Термоядерные реакторы и лазерный запуск",1200000,5,64),
 new Node("Цифровая автоматизация","AE2: сети, хранение и автокрафт",8000,2,2|512),
 new Node("Промышленное хранение","Складские ящики, контроллеры, уплотнение и жидкости",1200,1,2));
 public static final int[] SECONDS={60,90,180,240,360,360,600,900,240,120};
 public static final long[] FE={50000,75000,500000,2000000,10000000,15000000,100000000,1000000000,3000000,150000};
 public static final int[] IRON={4,8,16,24,64,64,128,256,32,16};
 public static final int[] COPPER={8,4,24,32,64,64,128,256,64,24};
 public static int bit(int n){return 1<<n;}
 public static boolean unlocked(int mask,int n){return n<0||(mask&bit(n))!=0;}
 public static boolean allowed(int mask,String id){return unlocked(mask,required(id));}
 public static int required(String id){
  int colon=id.indexOf(':');if(colon<0)return -1;String mod=id.substring(0,colon),p=id.substring(colon+1);
  if(mod.equals("bigreactors")||mod.equals("extremereactors"))return p.contains("turbine")?4:6;
  if(mod.equals("energy_tycoon")&&p.startsWith("chemical_"))return 2;
  if(mod.equals("functionalstorage"))return 9;
  if(mod.equals("ae2"))return p.equals("certus_quartz_crystal")||p.equals("certus_quartz_dust")||p.equals("charged_certus_quartz_crystal")||p.equals("fluix_crystal")||p.equals("fluix_dust")?-1:8;
  if(mod.equals("mekanismgenerators")){
   if(p.contains("fusion")||p.contains("laser_focus")||p.contains("tritium")||p.contains("dt_fuel")||p.contains("deuterium"))return 7;
   if(p.contains("fission")||p.contains("fuel_assembly")||p.contains("control_rod")||p.contains("reactor_glass")||p.contains("safety_valve"))return 6;
   if(p.contains("turbine")||p.contains("rotational_complex")||p.contains("saturating_condenser")||p.contains("electromagnetic_coil"))return 4;
   if(p.contains("gas_burning")||p.contains("bio_generator"))return 3;
   if(p.contains("solar")||p.contains("wind_generator"))return 0;
  }
  if(mod.equals("mekanism")){
   if(p.contains("laser"))return 7;
   if(p.contains("solar_neutron_activator")||p.contains("isotopic_centrifuge")||p.equals("heavy_water")||p.contains("radioactive")||p.contains("fissile")||p.contains("nuclear_waste")||p.contains("fuel_reprocessor"))return 6;
   if(p.contains("boiler")||p.contains("superheating")||p.contains("pressure_disperser"))return 4;
   if(p.contains("purification")||p.contains("chemical_injection")||p.contains("chemical_dissolution")||p.contains("chemical_washer")||p.contains("chemical_crystallizer")||p.contains("injecting_factory")||p.contains("purifying_factory"))return 5;
   if(p.contains("electrolytic")||p.contains("chemical_infuser")||p.contains("chemical_oxidizer")||p.contains("rotary_condensentrator")||p.contains("pressurized_reaction")||p.contains("thermal_evaporation")||p.contains("chemical_tank")||p.contains("pressurized_tube")||p.equals("brine"))return 2;
   if(p.contains("crusher")||p.contains("enrichment_chamber")||p.contains("energized_smelter")||p.contains("factory"))return 1;
  }
  if(mod.equals("immersiveengineering")){
   if(p.contains("diesel")||p.contains("fermenter")||p.contains("squeezer")||p.contains("refinery")||p.equals("ethanol")||p.equals("plant_oil")||p.equals("biodiesel"))return 3;
   if(p.contains("excavator")||p.contains("crusher")||p.contains("arc_furnace")||p.contains("metal_press"))return 5;
  }
  return -1;
 }
}
