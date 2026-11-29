package io.github.miniezi.energytycoon;
import java.util.Map;
import java.util.List;
public final class Equipment {
 private Equipment(){}
 public record Entry(String id,long price,int license){}
 public static final List<Entry> CATALOG=List.of(
  new Entry("minecraft:gold_ingot",32,0),new Entry("minecraft:glass_bottle",4,0),
  new Entry("minecraft:lava_bucket",60,0),new Entry("minecraft:obsidian",15,1),
  new Entry("minecraft:slime_ball",12,0),new Entry("minecraft:string",3,0),
  new Entry("minecraft:flint",2,0),new Entry("minecraft:bone_meal",3,0),
  new Entry("minecraft:wheat_seeds",3,0),new Entry("minecraft:potato",5,0),
  new Entry("minecraft:oak_sapling",5,0),new Entry("minecraft:sugar_cane",5,0),
  new Entry("minecraft:book",8,0),new Entry("minecraft:paper",2,0),new Entry("minecraft:leather",5,0),
  new Entry("minecraft:clay_ball",3,0),new Entry("minecraft:quartz",8,1),
  new Entry("minecraft:lapis_lazuli",5,0),new Entry("minecraft:diamond",100,1),
  new Entry("minecraft:iron_ingot",18,0),new Entry("minecraft:copper_ingot",12,0),
  new Entry("minecraft:stick",1,0),new Entry("minecraft:bucket",35,0),
  new Entry("minecraft:water_bucket",40,0),new Entry("minecraft:redstone",5,0),
  new Entry("minecraft:iron_pickaxe",35,0),new Entry("minecraft:iron_axe",35,0),
  new Entry("minecraft:furnace",25,0),new Entry("minecraft:chest",12,0),
  new Entry("minecraft:torch",2,0),new Entry("minecraft:oak_log",5,0),
  new Entry("immersiveengineering:windmill",75,0),new Entry("immersiveengineering:dynamo",65,0),
  new Entry("immersiveengineering:connector_lv",5,0),new Entry("immersiveengineering:wirecoil_copper",5,0),
  new Entry("immersiveengineering:hammer",15,0),new Entry("immersiveengineering:wirecutter",15,0),
  new Entry("mekanism:basic_universal_cable",5,0),
  new Entry("energy_tycoon:market_terminal",80,0),new Entry("energy_tycoon:company_computer",80,0),
  new Entry("energy_tycoon:grid_terminal",100,0),
  new Entry("energy_tycoon:import_terminal",120,1),new Entry("energy_tycoon:export_terminal",120,1),
  new Entry("mekanism:basic_mechanical_pipe",8,1),new Entry("mekanism:basic_logistical_transporter",8,1),
  new Entry("mekanism:metallurgic_infuser",180,1),new Entry("mekanism:enrichment_chamber",250,1),
  new Entry("mekanism:crusher",250,1),new Entry("mekanism:energized_smelter",220,1),
  new Entry("immersiveengineering:heavy_engineering",150,2),new Entry("immersiveengineering:light_engineering",80,2),
  new Entry("immersiveengineering:generator",350,2),new Entry("immersiveengineering:radiator",140,2),
  new Entry("mekanism:advanced_universal_cable",20,2),new Entry("mekanism:elite_universal_cable",60,3),
  new Entry("mekanism:purification_chamber",1500,3),new Entry("mekanism:chemical_injection_chamber",3000,3),
  new Entry("mekanismgenerators:turbine_casing",500,3),new Entry("mekanismgenerators:turbine_rotor",1500,3),
  new Entry("mekanismgenerators:turbine_blade",800,3),new Entry("mekanismgenerators:rotational_complex",2000,3),
  new Entry("mekanismgenerators:saturating_condenser",800,3),
  new Entry("mekanismgenerators:turbine_vent",750,3),
  new Entry("mekanismgenerators:turbine_valve",1000,3),
  new Entry("mekanism:electrolytic_separator",450,2),new Entry("mekanism:rotary_condensentrator",450,2),
  new Entry("mekanism:pressurized_reaction_chamber",700,2),new Entry("mekanism:thermal_evaporation_block",120,2),
  new Entry("mekanism:thermal_evaporation_controller",700,2),new Entry("mekanism:thermal_evaporation_valve",300,2),
  new Entry("mekanism:basic_pressurized_tube",10,1),new Entry("mekanism:ultimate_universal_cable",200,4),
  new Entry("mekanismgenerators:safety_valve",2500,4),new Entry("mekanismgenerators:control_rod_assembly",3500,4),
  new Entry("mekanismgenerators:reactor_glass",1400,4),new Entry("mekanismgenerators:laser_focus_matrix",30000,5),
  new Entry("mekanism:laser",8000,5),new Entry("mekanism:laser_amplifier",16000,5),
  new Entry("mekanismgenerators:fission_reactor_casing",1200,4),
  new Entry("mekanismgenerators:fission_fuel_assembly",3500,4),new Entry("mekanismgenerators:fission_reactor_port",2500,4),
  new Entry("mekanismgenerators:fusion_reactor_frame",10000,5),new Entry("mekanismgenerators:fusion_reactor_controller",50000,5),
  new Entry("mekanismgenerators:fusion_reactor_port",20000,5));
 public static int required(String id){for(var e:CATALOG)if(e.id().equals(id))return e.license();for(var m:TradeRules.IMPORTS)if(m.id().equals(id))return m.license();return 0;}
}
