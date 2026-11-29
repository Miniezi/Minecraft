package io.github.miniezi.energytycoon;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
public final class CompanyMenu extends AbstractContainerMenu {
 private final int[] words=new int[4*(43+2*TradeRules.EXPORTS.size())];
 private final net.minecraft.core.BlockPos pos;
 public CompanyMenu(int id,Inventory inv){this(id,inv,null);}
 public CompanyMenu(int id,Inventory inv,net.minecraft.core.BlockPos pos){
  super(MarketRegistry.COMPANY.get(),id);this.pos=pos;
  for(int n=0;n<words.length;n++){
   final int i=n;
   addDataSlot(new DataSlot(){
    public int get(){if(inv.player instanceof ServerPlayer sp)return (int)(metric(sp,i/4) >>> (16*(i%4)))&65535;return words[i];}
    public void set(int v){words[i]=v&65535;}
   });
  }
 }
 private long metric(ServerPlayer sp,int index){
  var d=WorldEconomy.get(sp.server);var u=sp.getUUID();
  if(d.mode()==WorldEconomy.Mode.UNSET)return 0;
  if(index>=11&&index<39)return d.daily(u,(index-11)/2,(index-11)%2==0);
  if(index>=43&&index<43+2*TradeRules.EXPORTS.size()){
   var m=TradeRules.EXPORTS.get((index-43)/2);
   return (index-43)%2==0?d.quoteExport(m.id(),m.price(),d.day()):d.marketVolume(m.id());
  }
  return switch(index){case 0->d.balance(u);case 1->d.debt(u);case 2->d.totalEnergy(u);case 3->d.license(u);case 4->d.tier(u);case 5->d.contractProgress(u);case 6->d.questIndex(u);case 7->d.contractIndex(u);case 8->d.income(u);case 9->d.expenses(u);case 10->d.day();case 39->d.supplyIndex(u);case 40->d.supplyDelivered(u);case 41->d.exportedItems(u);case 42->d.importedItems(u);default->0;};
 }
 public long value(int index){long result=0;for(int n=0;n<4;n++)result|=(long)words[index*4+n]<<(16*n);return result;}
 @Override public boolean stillValid(Player p){return p.level().isClientSide||p instanceof ServerPlayer sp&&WorldEconomy.get(sp.server).mode()!=WorldEconomy.Mode.UNSET&&(pos==null||(p.level().getBlockState(pos).is(MarketRegistry.COMPUTER.get())&&p.distanceToSqr(pos.getX()+0.5,pos.getY()+0.5,pos.getZ()+0.5)<=64));}
 @Override public ItemStack quickMoveStack(Player p,int slot){return ItemStack.EMPTY;}
 @Override public boolean clickMenuButton(Player p,int action){
  if(!(p instanceof ServerPlayer sp)||!stillValid(p))return false;
  var d=WorldEconomy.get(sp.server);var u=sp.getUUID();
  boolean ok=switch(action){case 0->d.unlock(u);case 1->d.upgrade(u);case 2->d.claimContract(u);case 3->d.borrow(u,Progression.loanLimit(d.license(u)));case 4->d.debt(u)>0&&d.balance(u)>0&&d.repay(u,Math.min(d.balance(u),d.debt(u)));case 5->d.claimQuest(u);case 6->d.claimSupply(u);default->false;};
  sp.sendSystemMessage(Component.literal(ok?"Операция выполнена.":"Условия не выполнены."));
  broadcastChanges();return ok;
 }
}
