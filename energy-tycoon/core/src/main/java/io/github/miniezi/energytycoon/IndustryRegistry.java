package io.github.miniezi.energytycoon;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.*;
public final class IndustryRegistry {
 private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks("energy_tycoon");
 private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems("energy_tycoon");
 private static final DeferredRegister<BlockEntityType<?>> ENTITIES=DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,"energy_tycoon");
 public static final DeferredBlock<IndustryBlock> GRID=BLOCKS.register("grid_terminal",()->new IndustryBlock(BlockBehaviour.Properties.of().strength(3)));
 public static final DeferredBlock<IndustryBlock> EXPORT=BLOCKS.register("export_terminal",()->new IndustryBlock(BlockBehaviour.Properties.of().strength(3)));
 public static final DeferredBlock<IndustryBlock> IMPORT=BLOCKS.register("import_terminal",()->new IndustryBlock(BlockBehaviour.Properties.of().strength(3)));
 public static final DeferredItem<net.minecraft.world.item.BlockItem> GRID_ITEM=ITEMS.registerSimpleBlockItem("grid_terminal",GRID);
 public static final DeferredItem<net.minecraft.world.item.BlockItem> EXPORT_ITEM=ITEMS.registerSimpleBlockItem("export_terminal",EXPORT);
 public static final DeferredItem<net.minecraft.world.item.BlockItem> IMPORT_ITEM=ITEMS.registerSimpleBlockItem("import_terminal",IMPORT);
 public static final DeferredBlock<IndustryBlock> FLUID_IMPORT=BLOCKS.register("fluid_import_terminal",()->new IndustryBlock(BlockBehaviour.Properties.of().strength(3)));
 public static final DeferredBlock<IndustryBlock> FLUID_EXPORT=BLOCKS.register("fluid_export_terminal",()->new IndustryBlock(BlockBehaviour.Properties.of().strength(3)));
 public static final DeferredItem<net.minecraft.world.item.BlockItem> FLUID_IMPORT_ITEM=ITEMS.registerSimpleBlockItem("fluid_import_terminal",FLUID_IMPORT);
 public static final DeferredItem<net.minecraft.world.item.BlockItem> FLUID_EXPORT_ITEM=ITEMS.registerSimpleBlockItem("fluid_export_terminal",FLUID_EXPORT);
 public static final DeferredBlock<IndustryBlock> LAB=BLOCKS.register("research_power_terminal",()->new IndustryBlock(BlockBehaviour.Properties.of().strength(3)));
 public static final DeferredItem<net.minecraft.world.item.BlockItem> LAB_ITEM=ITEMS.registerSimpleBlockItem("research_power_terminal",LAB);
 public static final DeferredBlock<IndustryBlock> CHEM_IMPORT=BLOCKS.register("chemical_import_terminal",()->new IndustryBlock(BlockBehaviour.Properties.of().strength(3)));
 public static final DeferredBlock<IndustryBlock> CHEM_EXPORT=BLOCKS.register("chemical_export_terminal",()->new IndustryBlock(BlockBehaviour.Properties.of().strength(3)));
 public static final DeferredItem<net.minecraft.world.item.BlockItem> CHEM_IMPORT_ITEM=ITEMS.registerSimpleBlockItem("chemical_import_terminal",CHEM_IMPORT);
 public static final DeferredItem<net.minecraft.world.item.BlockItem> CHEM_EXPORT_ITEM=ITEMS.registerSimpleBlockItem("chemical_export_terminal",CHEM_EXPORT);
 public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<IndustryEntity>> ENTITY=ENTITIES.register("industry",()->BlockEntityType.Builder.of(IndustryEntity::new,GRID.get(),EXPORT.get(),IMPORT.get(),FLUID_IMPORT.get(),FLUID_EXPORT.get(),LAB.get(),CHEM_IMPORT.get(),CHEM_EXPORT.get()).build(null));
 public static void register(IEventBus bus) { BLOCKS.register(bus); ITEMS.register(bus); ENTITIES.register(bus); bus.addListener(IndustryRegistry::capabilities); }
 private static void capabilities(RegisterCapabilitiesEvent event) {
  event.registerBlockEntity(net.neoforged.neoforge.capabilities.BlockCapability.createSided(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("mekanism","chemical_handler"),mekanism.api.chemical.IChemicalHandler.class),ENTITY.get(),(be,side)->be.kind()==6||be.kind()==7?be.chemicals:null);
  event.registerBlockEntity(Capabilities.FluidHandler.BLOCK,ENTITY.get(),(be,side)->be.kind()==3||be.kind()==4?be.fluids:null);
  event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK,ENTITY.get(),(be,side)->be.kind()==0||be.kind()==5?be.power:null);
  event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,ENTITY.get(),(be,side)->be.kind()==1||be.kind()==2?be.items:null);
 }
}
