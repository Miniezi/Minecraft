package io.github.miniezi.energytycoon;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
public final class MerchantMenu extends AbstractContainerMenu {
 private final Villager merchant;
 private final int type;
 private final long cycle;
 private final int[] words=new int[16];
 public MerchantMenu(int id,Inventory inv){this(id,inv,null,0,0);}
 public MerchantMenu(int id,Inventory inv,Villager merchant,int type,long cycle){
  super(MarketRegistry.MERCHANT.get(),id);this.merchant=merchant;this.type=type;this.cycle=cycle;
  for(int n=0;n<words.length;n++){final int i=n;addDataSlot(new DataSlot(){
   public int get(){if(!(inv.player instanceof ServerPlayer sp))return words[i];var d=WorldEconomy.get(sp.server);
    if(i==0)return type;if(i>=1&&i<=4)return (int)(cycle>>>(16*(i-1)))&65535;
    if(i>=5&&i<=8)return d.merchantRemaining(sp.getUUID(),type,i-5,cycle);
    if(i==9)return d.license(sp.getUUID());if(i==10)return MerchantCatalog.cycle(d.day())==cycle?1:0;if(i==11)return (int)(3-d.day()%3);if(i==12)return d.merchantOrderDone(sp.getUUID(),type,cycle)?1:0;if(i==13)return requestCount(sp);if(i==14)return d.merchantReputation(sp.getUUID(),type);if(i==15)return d.skyblockEnabled()?d.technologyMask(sp.getUUID()):65535;return 0;
   }
   public void set(int v){words[i]=v&65535;}
  });}
 }
 public int type(){return Math.min(MerchantCatalog.TYPES.size()-1,words[0]);}
 public long cycle(){long n=0;for(int i=1;i<=4;i++)n|=(long)words[i]<<(16*(i-1));return n;}
 public int stock(int slot){return words[5+slot];}
 public int license(){return words[9];}
 public boolean current(){return words[10]!=0;}
 public int days(){return words[11];}
 public boolean orderDone(){return words[12]!=0;}
 public int technologyMask(){return words[15];}
 public int reputation(){return words[14];}
 public int orderCount(){return words[13];}
 private int requestCount(ServerPlayer sp){
  var r=MerchantCatalog.request(type,cycle);var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse(r.id()));
  if(item==Items.AIR)return 0;var sample=new ItemStack(item);int count=0;
  for(var stack:sp.getInventory().items)if(ItemStack.isSameItemSameComponents(stack,sample))count+=stack.getCount();
  return Math.min(r.count(),count);
 }
 private boolean deliver(ServerPlayer sp,WorldEconomy d){
  var r=MerchantCatalog.request(type,cycle);
  if(requestCount(sp)<r.count()||!d.merchantOrderReward(sp.getUUID(),type,cycle))return false;
  var sample=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(r.id())));int left=r.count();
  for(var stack:sp.getInventory().items){if(left==0)break;if(ItemStack.isSameItemSameComponents(stack,sample)){int n=Math.min(left,stack.getCount());stack.shrink(n);left-=n;}}
  sp.inventoryMenu.broadcastChanges();broadcastChanges();return true;
 }
 @Override public boolean stillValid(Player p){return p.level().isClientSide||merchant!=null&&merchant.isAlive()&&merchant.level()==p.level()&&p.distanceToSqr(merchant)<=64;}
 @Override public ItemStack quickMoveStack(Player p,int slot){return ItemStack.EMPTY;}
 @Override public boolean clickMenuButton(Player p,int slot){
  if(!(p instanceof ServerPlayer sp)||!stillValid(p)||slot<0||slot>MerchantCatalog.SLOTS)return false;
  var d=WorldEconomy.get(sp.server);if(d.mode()==WorldEconomy.Mode.UNSET||MerchantCatalog.cycle(d.day())!=cycle)return false;
  if(slot==MerchantCatalog.SLOTS)return deliver(sp,d);
  var offer=MerchantCatalog.offer(type,slot,cycle);var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse(offer.id()));
  if(item==Items.AIR||!d.technologyAllowed(sp.getUUID(),offer.id()))return false;
  var stack=new ItemStack(item);
  boolean room=sp.getInventory().items.stream().anyMatch(s->s.isEmpty()||ItemStack.isSameItemSameComponents(s,stack)&&s.getCount()<s.getMaxStackSize());
  if(!room||!d.merchantPay(sp.getUUID(),type,slot,cycle))return false;
  sp.getInventory().add(stack);
  if(!stack.isEmpty()){d.merchantRefund(sp.getUUID(),type,slot,cycle);return false;}
  sp.inventoryMenu.broadcastChanges();broadcastChanges();return true;
 }
}
