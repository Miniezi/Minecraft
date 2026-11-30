package io.github.miniezi.energytycoon;
import mekanism.api.Action;
import mekanism.api.MekanismAPI;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import net.minecraft.resources.ResourceLocation;
public final class ChemicalPort implements IChemicalHandler {
 private final IndustryEntity be;
 public ChemicalPort(IndustryEntity be){this.be=be;}
 public static Chemical chemical(ChemicalTrade.Product p){return MekanismAPI.CHEMICAL_REGISTRY.get(ResourceLocation.parse(p.id()));}
 private boolean allowed(WorldEconomy d,ChemicalTrade.Product p){return d!=null&&ChemicalTrade.allowed(d.license(be.ownerId()),d.skyblockEnabled()?d.technologyMask(be.ownerId()):65535,p)&&chemical(p)!=MekanismAPI.EMPTY_CHEMICAL;}
 public int getChemicalTanks(){return 1;}
 public ChemicalStack getChemicalInTank(int tank){return extractChemical(tank,getChemicalTankCapacity(tank),Action.SIMULATE);}
 public void setChemicalInTank(int tank,ChemicalStack stack){/* virtual trade port: no direct mutation */}
 public long getChemicalTankCapacity(int tank){var d=be.tradeData();return tank!=0?0:d==null?4000:d.researchRate(be.ownerId(),1);}
 public boolean isValid(int tank,ChemicalStack stack){if(tank!=0||be.kind()!=7||stack.isEmpty())return false;var d=be.tradeData();for(var p:ChemicalTrade.PRODUCTS)if(allowed(d,p)&&stack.is(chemical(p)))return true;return false;}
 public ChemicalStack insertChemical(int tank,ChemicalStack stack,Action action){
  var d=be.tradeData();if(!be.enabled()||!isValid(tank,stack))return stack;
  for(var p:ChemicalTrade.PRODUCTS)if(stack.is(chemical(p))){
   int n=ChemicalTrade.units(stack.getAmount(),be.chemicalRemaining());long price=d.quoteExport(p.id(),p.sell(),d.day());long sum=price*n;
   if(n<=0||d.balance(be.ownerId())>Long.MAX_VALUE-sum)return stack;
   if(action.execute()){d.credit(be.ownerId(),sum);d.recordExport(p.id(),n,d.day());be.chemicalMove(n*1000);}
   return stack.copyWithAmount(stack.getAmount()-n*1000L);
  }return stack;
 }
 public ChemicalStack extractChemical(int tank,long amount,Action action){
  var d=be.tradeData();if(tank!=0||d==null||be.kind()!=6||!be.enabled())return ChemicalStack.EMPTY;
  var p=ChemicalTrade.PRODUCTS.get(be.chemicalSelection());if(!allowed(d,p))return ChemicalStack.EMPTY;
  int n=d.affordableImport(be.ownerId(),p.buy(),ChemicalTrade.units(amount,be.chemicalRemaining()));if(n<=0)return ChemicalStack.EMPTY;
  if(action.execute()){if(!d.payFluidImport(be.ownerId(),p.buy(),n))return ChemicalStack.EMPTY;be.chemicalMove(n*1000);}
  return new ChemicalStack(chemical(p),n*1000L);
 }
}
