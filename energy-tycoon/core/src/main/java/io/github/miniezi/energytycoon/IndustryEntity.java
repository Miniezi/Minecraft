package io.github.miniezi.energytycoon;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
public final class IndustryEntity extends BlockEntity {
 private UUID owner;
 private String selected="minecraft:raw_iron";
 private long tick=Long.MIN_VALUE;
 private int moved;
 private int fluidSelection=0;
 private long fluidTick=Long.MIN_VALUE;
 private int fluidMoved=0;
 private boolean enabled=true;
 public boolean enabled(){return enabled;}
 public int kind(){if(getBlockState().is(IndustryRegistry.CHEM_IMPORT.get()))return 6;if(getBlockState().is(IndustryRegistry.CHEM_EXPORT.get()))return 7;if(getBlockState().is(IndustryRegistry.LAB.get()))return 5;if(getBlockState().is(IndustryRegistry.FLUID_IMPORT.get()))return 3;if(getBlockState().is(IndustryRegistry.FLUID_EXPORT.get()))return 4;return getBlockState().is(IndustryRegistry.GRID.get())?0:getBlockState().is(IndustryRegistry.IMPORT.get())?1:2;}
 public static final java.util.List<String> IMPORTS=TradeRules.IMPORTS.stream().map(TradeRules.Material::id).toList();
 public int selection(){return Math.max(0,IMPORTS.indexOf(selected));}
 public boolean budgetAction(UUID id,int action){if(!permitted(id)||(kind()!=1&&kind()!=3&&kind()!=6))return false;var d=data();if(action==5)d.cycleReserve(owner);else if(action==6)d.cycleBudget(owner);else return false;return true;}
 public boolean toggle(UUID id){if(!permitted(id))return false;enabled=!enabled;setChanged();return true;}
 public boolean select(UUID id,int n){if(!permitted(id)||kind()!=1||n<0||n>=IMPORTS.size())return false;String idName=IMPORTS.get(n);if(data().license(owner)<TradeRules.importLicense(idName)||!data().technologyAllowed(owner,idName)||net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(idName))==net.minecraft.world.item.Items.AIR)return false;selected=idName;setChanged();return true;}
 public long metric(UUID id,int n){if(!permitted(id))return 0;var d=data();return switch(n){case 0->kind();case 1->enabled?1:0;case 2->selection();case 3->d.balance(owner);case 4->d.totalEnergy(owner);case 5->Economy.gridLimit(d.tier(owner));case 6->d.recentPower(owner,((ServerLevel)level).getServer().overworld().getGameTime());case 7->d.reserveIndex(owner);case 8->d.budgetIndex(owner);case 9->d.importSpent(owner);case 10->d.license(owner);case 11->fluidSelection;case 12->fluidMoved;case 13->d.researchRate(owner,kind()>=3?1:0);case 14->d.day();case 15->d.researchNode(owner)+1;case 16->d.researchEnergyLeft(owner);case 17->d.researchSeconds(owner);case 18->d.skyblockEnabled()?d.technologyMask(owner):65535;case 19->chemicalSelection;case 20->chemicalMoved;default->0;};}
 public IndustryEntity(BlockPos p,BlockState s){super(IndustryRegistry.ENTITY.get(),p,s);}
 public void claim(UUID id){if(owner==null){owner=id;setChanged();}}
 private int chemicalSelection,chemicalMoved;
 private long chemicalTick=Long.MIN_VALUE;
 public final ChemicalPort chemicals=new ChemicalPort(this);
 UUID ownerId(){return owner;}
 WorldEconomy tradeData(){return data();}
 int chemicalSelection(){return chemicalSelection;}
 int chemicalRemaining(){var d=data();if(d==null)return 0;long now=level.getGameTime();if(now!=chemicalTick){chemicalTick=now;chemicalMoved=0;}return Math.max(0,d.researchRate(owner,1)-chemicalMoved);}
 void chemicalMove(int n){chemicalMoved+=n;}
 public boolean selectChemical(UUID id,int n){if(!permitted(id)||kind()!=6||n<0||n>=ChemicalTrade.PRODUCTS.size())return false;var d=data();var p=ChemicalTrade.PRODUCTS.get(n);if(!ChemicalTrade.allowed(d.license(owner),d.skyblockEnabled()?d.technologyMask(owner):65535,p)||ChemicalPort.chemical(p)==mekanism.api.MekanismAPI.EMPTY_CHEMICAL)return false;chemicalSelection=n;setChanged();return true;}
 private WorldEconomy data(){
  if(owner==null || isRemoved() || !(level instanceof ServerLevel sl)) return null;
  var d=WorldEconomy.get(sl.getServer()); return d.mode()==WorldEconomy.Mode.UNSET?null:d;
 }
 public boolean permitted(UUID id){var d=data(); return d!=null&&(owner.equals(id)||d.mode()==WorldEconomy.Mode.COOPERATIVE);}
 public String status(UUID id){
  if(!permitted(id)) return "Терминал недоступен.";
  var d=data();return "Баланс: "+d.balance(owner)+" | Сеть: "+Economy.gridLimit(d.tier(owner))+" FE/t | Всего FE: "+d.totalEnergy(owner)+" | Импорт: "+selected;
 }
 public String configure(UUID id,ItemStack stack){
  if(!permitted(id))return "Нет доступа.";
  String item=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
  if(TradeRules.buy(item)<=0||data().license(owner)<TradeRules.importLicense(item)||!data().technologyAllowed(owner,item))return "Этот товар нельзя импортировать.";
  selected=item;setChanged();return "Импорт: "+selected;
 }
 private int limit(int request,boolean simulate){
  if(level==null||request<=0)return 0;
  long now=level.getGameTime();
  if(now!=tick){tick=now;moved=0;}
  return Math.min(request,Math.max(0,data().researchRate(owner,0)-moved));
 }
 public boolean selectFluid(UUID id,int n){
  if(!permitted(id)||kind()!=3||n<0||n>=FluidTrade.PRODUCTS.size())return false;
  var p=FluidTrade.PRODUCTS.get(n);if(data().license(owner)<p.license()||!data().technologyAllowed(owner,p.id())||fluid(p)==net.minecraft.world.level.material.Fluids.EMPTY)return false;
  fluidSelection=n;setChanged();return true;
 }
 private net.minecraft.world.level.material.Fluid fluid(FluidTrade.Product p){return net.minecraft.core.registries.BuiltInRegistries.FLUID.get(net.minecraft.resources.ResourceLocation.parse(p.id()));}
 private int remainingFluid(){if(level==null)return 0;long now=level.getGameTime();if(now!=fluidTick){fluidTick=now;fluidMoved=0;}return Math.max(0,data().researchRate(owner,1)-fluidMoved);}
 public final net.neoforged.neoforge.fluids.capability.IFluidHandler fluids=new net.neoforged.neoforge.fluids.capability.IFluidHandler(){
  public int getTanks(){return 1;}
  public net.neoforged.neoforge.fluids.FluidStack getFluidInTank(int tank){return drain(getTankCapacity(tank),FluidAction.SIMULATE);}
  public int getTankCapacity(int tank){return data()==null?FluidTrade.RATE:data().researchRate(owner,1);}
  public boolean isFluidValid(int tank,net.neoforged.neoforge.fluids.FluidStack stack){
   var d=data();if(kind()!=4||d==null||stack.isEmpty())return false;
   for(var p:FluidTrade.PRODUCTS)if(p.sell()>0&&d.license(owner)>=p.license()&&stack.getFluid()==fluid(p))return net.neoforged.neoforge.fluids.FluidStack.isSameFluidSameComponents(stack,new net.neoforged.neoforge.fluids.FluidStack(fluid(p),1));
   return false;
  }
  public int fill(net.neoforged.neoforge.fluids.FluidStack resource,FluidAction action){
   var d=data();if(!enabled||d==null||!isFluidValid(0,resource))return 0;
   for(var p:FluidTrade.PRODUCTS)if(resource.getFluid()==fluid(p)&&p.sell()>0){
    int n=FluidTrade.units(resource.getAmount(),remainingFluid());long cost=(long)n*MarketEvents.quote(p.id(),p.sell(),d.day());
    if(n==0||d.balance(owner)>Long.MAX_VALUE-cost)return 0;
    if(action.execute()){d.credit(owner,cost);d.recordRush(owner,p.id(),n,true);fluidMoved+=n*FluidTrade.UNIT;}
    return n*FluidTrade.UNIT;
   }return 0;
  }
  public net.neoforged.neoforge.fluids.FluidStack drain(net.neoforged.neoforge.fluids.FluidStack resource,FluidAction action){
   if(resource.isEmpty())return net.neoforged.neoforge.fluids.FluidStack.EMPTY;
   var p=FluidTrade.PRODUCTS.get(fluidSelection);
   if(!net.neoforged.neoforge.fluids.FluidStack.isSameFluidSameComponents(resource,new net.neoforged.neoforge.fluids.FluidStack(fluid(p),1)))return net.neoforged.neoforge.fluids.FluidStack.EMPTY;
   return drain(resource.getAmount(),action);
  }
  public net.neoforged.neoforge.fluids.FluidStack drain(int amount,FluidAction action){
   var d=data();if(kind()!=3||!enabled||d==null)return net.neoforged.neoforge.fluids.FluidStack.EMPTY;
   var p=FluidTrade.PRODUCTS.get(fluidSelection);var f=fluid(p);
   if(f==net.minecraft.world.level.material.Fluids.EMPTY||d.license(owner)<p.license()||!d.technologyAllowed(owner,p.id()))return net.neoforged.neoforge.fluids.FluidStack.EMPTY;
   int n=d.affordableImport(owner,p.buy(),FluidTrade.units(amount,remainingFluid()));
   if(n<=0)return net.neoforged.neoforge.fluids.FluidStack.EMPTY;
   if(action.execute()){if(!d.payFluidImport(owner,p.buy(),n))return net.neoforged.neoforge.fluids.FluidStack.EMPTY;fluidMoved+=n*FluidTrade.UNIT;}
   return new net.neoforged.neoforge.fluids.FluidStack(f,n*FluidTrade.UNIT);
  }
 };
 public final IEnergyStorage power=new IEnergyStorage(){
  public int receiveEnergy(int max,boolean simulate){var d=data();return d==null||!enabled?0:kind()==5?d.receiveResearch(owner,max,simulate):d.receive(owner,max,((ServerLevel)level).getServer().overworld().getGameTime(),simulate);}
  public int extractEnergy(int max,boolean simulate){return 0;}
  public int getEnergyStored(){return 0;}
  public int getMaxEnergyStored(){var d=data();return d==null?0:(int)Economy.gridLimit(d.tier(owner));}
  public boolean canExtract(){return false;}
  public boolean canReceive(){return enabled&&data()!=null&&(kind()!=5||data().researchNode(owner)>=0);}
 };
 public final IItemHandler items=new IItemHandler(){
  public int getSlots(){return 1;}
  public ItemStack getStackInSlot(int slot){check(slot);return extractItem(slot,64,true);}
  private void check(int slot){if(slot!=0)throw new IndexOutOfBoundsException();}
  public int getSlotLimit(int slot){check(slot);return 64;}
  public boolean isItemValid(int slot,ItemStack stack){check(slot);return getBlockState().is(IndustryRegistry.EXPORT.get())&&TradeRules.sell(id(stack))>0&&plain(stack);}
  private String id(ItemStack stack){return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();}
  private boolean plain(ItemStack stack){return ItemStack.isSameItemSameComponents(stack,new ItemStack(stack.getItem()));}
  public ItemStack insertItem(int slot,ItemStack stack,boolean simulate){
   check(slot);var d=data();if(d==null||!enabled||!isItemValid(slot,stack)||d.license(owner)<TradeRules.exportLicense(id(stack)))return stack;
   int n=limit(stack.getCount(),simulate);long day=((ServerLevel)level).getServer().overworld().getGameTime()/24000;long price=d.quoteExport(id(stack),TradeRules.sell(id(stack)),day);
   if(n==0||d.balance(owner)>Long.MAX_VALUE-price*n)return stack;
   if(!simulate){d.credit(owner,price*n);d.recordExport(id(stack),n,day);d.recordSupply(owner,id(stack),n);moved+=n;}
   return stack.copyWithCount(stack.getCount()-n);
  }
  public ItemStack extractItem(int slot,int amount,boolean simulate){
   check(slot);var d=data();if(d==null||!enabled||!getBlockState().is(IndustryRegistry.IMPORT.get()))return ItemStack.EMPTY;
   long price=TradeRules.buy(selected);if(price<=0||d.license(owner)<TradeRules.importLicense(selected)||!d.technologyAllowed(owner,selected))return ItemStack.EMPTY;
   var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(selected));
   if(item==net.minecraft.world.item.Items.AIR)return ItemStack.EMPTY;
   int n=d.affordableImport(owner,price,Math.min(limit(amount,simulate),new ItemStack(item).getMaxStackSize()));
   if(n<=0)return ItemStack.EMPTY;
   if(!simulate){if(!d.payImport(owner,price,n))return ItemStack.EMPTY;moved+=n;}
   return new ItemStack(item,n);
  }
 };
 @Override protected void saveAdditional(CompoundTag t,HolderLookup.Provider p){super.saveAdditional(t,p);if(owner!=null)t.putUUID("owner",owner);t.putString("selected",selected);t.putBoolean("enabled",enabled);t.putInt("fluidSelection",fluidSelection);t.putInt("chemicalSelection",chemicalSelection);}
 @Override protected void loadAdditional(CompoundTag t,HolderLookup.Provider p){super.loadAdditional(t,p);owner=t.hasUUID("owner")?t.getUUID("owner"):null;if(t.contains("selected"))selected=t.getString("selected");enabled=!t.contains("enabled")||t.getBoolean("enabled");chemicalSelection=Math.max(0,Math.min(ChemicalTrade.PRODUCTS.size()-1,t.getInt("chemicalSelection")));fluidSelection=Math.max(0,Math.min(FluidTrade.PRODUCTS.size()-1,t.getInt("fluidSelection")));}
}
