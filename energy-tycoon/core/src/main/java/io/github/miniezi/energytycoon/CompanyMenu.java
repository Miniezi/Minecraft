package io.github.miniezi.energytycoon;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
public final class CompanyMenu extends AbstractContainerMenu {
 public static final int BANK=43+2*TradeRules.EXPORTS.size();
 public static final int PARTNERS=BANK+3;
 public static final int MAX_PARTNERS=32;
 public static final int PARTNER_WORDS=5;
 public static final int ORE=PARTNERS+1+MAX_PARTNERS*PARTNER_WORDS;
 private final int[] words=new int[4*(ORE+23)];
 private final java.util.List<java.util.UUID> peers=new java.util.ArrayList<>();
 private long peerRefresh=Long.MIN_VALUE;
 private void refreshPeers(ServerPlayer sp){
  long now=sp.server.overworld().getGameTime();
  if(peerRefresh==now)return;
  peerRefresh=now;
  // Stable slots for the lifetime of the menu; disconnected peers are never reassigned.
  for(var p:sp.server.getPlayerList().getPlayers())if(!p.getUUID().equals(sp.getUUID())&&!peers.contains(p.getUUID())&&peers.size()<MAX_PARTNERS)peers.add(p.getUUID());
 }
 private ServerPlayer peer(ServerPlayer sp,int index){return index>=0&&index<peers.size()?sp.server.getPlayerList().getPlayer(peers.get(index)):null;}
 private long peerMetric(ServerPlayer sp,WorldEconomy d,int index){
  refreshPeers(sp);
  if(index==PARTNERS)return d.mode()==WorldEconomy.Mode.FREE_MARKET?peers.size():0;
  int row=(index-PARTNERS-1)/PARTNER_WORDS,field=(index-PARTNERS-1)%PARTNER_WORDS;
  if(row<0||row>=peers.size()||d.mode()!=WorldEconomy.Mode.FREE_MARKET)return 0;
  var q=peer(sp,row);if(q==null)return 0;
  var u=sp.getUUID();var v=q.getUUID();long now=sp.server.overworld().getGameTime();
  if(field==0)return 1|(d.allied(u,v)?2:0)|(d.invited(v,u,now)?4:0)|(d.invited(u,v,now)?8:0)|(d.mayVisit(u,v)?16:0)|(d.mayVisit(v,u)?32:0);
  String name=q.getScoreboardName();
  long packed=0;for(int i=0;i<4;i++){int n=(field-1)*4+i;if(n<name.length())packed|=(long)name.charAt(n)<<(16*i);}
  return packed;
 }
 public String peerName(int row){StringBuilder b=new StringBuilder();for(int f=1;f<=4;f++){long n=value(PARTNERS+1+row*PARTNER_WORDS+f);for(int i=0;i<4;i++){char c=(char)(n>>>(16*i));if(c!=0)b.append(c);}}return b.toString();}
 public long peerFlags(int row){return value(PARTNERS+1+row*PARTNER_WORDS);}
 private boolean peerAction(ServerPlayer sp,WorldEconomy d,int action){
  int row=(action-32)/5,op=(action-32)%5;
  var q=peer(sp,row);if(q==null||d.mode()!=WorldEconomy.Mode.FREE_MARKET)return false;
  var u=sp.getUUID();var v=q.getUUID();long now=sp.server.overworld().getGameTime();
  return switch(op){
   case 0->{boolean ok=d.invite(u,v,now);if(ok)q.sendSystemMessage(Component.literal("Приглашение в альянс от "+sp.getScoreboardName()));yield ok;}
   case 1->d.accept(v,u,now);
   case 2->d.revoke(u,v);
   case 3->d.grant(u,v,!d.mayVisit(u,v));
   case 4->visit(sp,d,v);
   default->false;
  };
 }
 private boolean visit(ServerPlayer sp,WorldEconomy d,java.util.UUID v){
  if(!d.mayVisit(v,sp.getUUID())||d.island(v)<0)return false;
  var c=IslandLayout.center(d.island(v));var level=sp.server.overworld();
  var floor=new net.minecraft.core.BlockPos(c.x(),IslandLayout.Y,c.z());
  if(!level.getBlockState(floor).isFaceSturdy(level,floor,net.minecraft.core.Direction.UP)||!level.getBlockState(floor.above()).isAir()||!level.getBlockState(floor.above(2)).isAir())return false;
  sp.teleportTo(level,c.x()+0.5,IslandLayout.Y+1,c.z()+0.5,sp.getYRot(),sp.getXRot());return true;
 }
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
  if(index==ORE)return d.oreLevel(u);
  if(index==ORE+1)return d.researchLevel(u,0);
  if(index==ORE+2)return d.researchLevel(u,1);
  if(index==ORE+3)return d.landLevel(u);
  if(index>=ORE+4&&index<ORE+8)return d.merchantReputation(u,index-ORE-4);
  if(index==ORE+8)return d.rushIndex(u)+1;
  if(index==ORE+9)return d.rushOffer(u)+1;
  if(index==ORE+10)return d.rushDelivered(u);
  if(index==ORE+11)return d.rushDeadline(u);
  if(index==ORE+12)return d.rushCompleted(u);
  if(index==ORE+13)return d.rushAvailable(u)?1:0;
  if(index==ORE+14)return d.megaIndex(u);
  if(index==ORE+15)return d.megaActive(u)?1:0;
  if(index==ORE+16)return d.megaEnergy(u);
  if(index==ORE+17)return d.megaItems(u);
  if(index==ORE+18)return d.megaChemical(u);
  if(index==ORE+19)return d.technologyMask(u);
  if(index==ORE+20)return d.insurancePlan(u)+1;
  if(index==ORE+21)return d.insuranceEnd(u);
  if(index==ORE+22)return d.insurancePaid(u);
  if(index>=PARTNERS)return peerMetric(sp,d,index);
  if(index==BANK)return Progression.loanLimit(d.license(u));
  if(index==BANK+1)return d.recentPower(u,sp.server.overworld().getGameTime());
  if(index==BANK+2)return d.mode().ordinal();
  return switch(index){case 0->d.balance(u);case 1->d.debt(u);case 2->d.totalEnergy(u);case 3->d.license(u);case 4->d.tier(u);case 5->d.contractProgress(u);case 6->d.questIndex(u);case 7->d.contractIndex(u);case 8->d.income(u);case 9->d.expenses(u);case 10->d.day();case 39->d.supplyIndex(u);case 40->d.supplyDelivered(u);case 41->d.exportedItems(u);case 42->d.importedItems(u);default->0;};
 }
 public long value(int index){long result=0;for(int n=0;n<4;n++)result|=(long)words[index*4+n]<<(16*n);return result;}
 @Override public boolean stillValid(Player p){return p.level().isClientSide||p instanceof ServerPlayer sp&&WorldEconomy.get(sp.server).mode()!=WorldEconomy.Mode.UNSET&&(pos==null||(p.level().getBlockState(pos).is(MarketRegistry.COMPUTER.get())&&p.distanceToSqr(pos.getX()+0.5,pos.getY()+0.5,pos.getZ()+0.5)<=64));}
 @Override public ItemStack quickMoveStack(Player p,int slot){return ItemStack.EMPTY;}
 @Override public boolean clickMenuButton(Player p,int action){
  if(!(p instanceof ServerPlayer sp)||!stillValid(p))return false;
  var d=WorldEconomy.get(sp.server);var u=sp.getUUID();
  boolean ok=action>=32?peerAction(sp,d,action):switch(action){case 0->d.unlock(u);case 1->d.upgrade(u);case 2->d.claimContract(u);case 3->d.borrow(u,Progression.loanLimit(d.license(u)));case 4->d.debt(u)>0&&d.balance(u)>0&&d.repay(u,Math.min(d.balance(u),d.debt(u)));case 5->d.claimQuest(u);case 6->d.claimSupply(u);case 7->d.borrow(u,Math.max(1,Progression.loanLimit(d.license(u))/4));case 8->d.borrow(u,Math.max(1,Progression.loanLimit(d.license(u))/2));case 9->d.debt(u)>0&&d.balance(u)>0&&d.repay(u,Math.min(d.balance(u),Math.min(d.debt(u),100)));case 11->d.upgradeOre(u);case 12->d.researchUpgrade(u,0);case 13->d.researchUpgrade(u,1);case 14->d.expandLand(u);case 15->d.acceptRush(u);case 16->d.claimRush(u);case 17->d.clearRush(u);case 18->d.megaStart(u);case 19->d.megaClaim(u);case 20,21,22->d.insure(u,action-20);case 10->d.debt(u)>0&&d.balance(u)>0&&d.repay(u,Math.min(d.balance(u),Math.min(d.debt(u),1000)));default->false;};
  sp.sendSystemMessage(Component.literal(ok?"Операция выполнена.":"Условия не выполнены."));
  broadcastChanges();return ok;
 }
}
