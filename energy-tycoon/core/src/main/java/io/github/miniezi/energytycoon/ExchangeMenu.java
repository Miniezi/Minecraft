package io.github.miniezi.energytycoon;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
public final class ExchangeMenu extends AbstractContainerMenu{
 public static final int ROWS=64, WORDS=8;
 public static final long[] PRICES={10,25,50,100,250,500,1000,2500,5000,10000,50000,100000,500000,1000000};
 private final int[] data=new int[ROWS*WORDS];private final ExchangeLots.Lot[] snapshot=new ExchangeLots.Lot[ROWS];private final BlockPos pos;
 public ExchangeMenu(int id,Inventory inv){this(id,inv,null);}
 public ExchangeMenu(int id,Inventory inv,BlockPos pos){
  super(MarketRegistry.EXCHANGE_MENU.get(),id);this.pos=pos;
  if(inv.player instanceof ServerPlayer p){var e=WorldEconomy.get(p.server).exchange();for(int n=0;n<ROWS;n++)snapshot[n]=e.get(n);}
  for(int n=0;n<data.length;n++){final int i=n;addDataSlot(new DataSlot(){
   public int get(){if(!(inv.player instanceof ServerPlayer p))return data[i];var l=snapshot[i/WORDS];if(l==null)return 0;
    int item=BuiltInRegistries.ITEM.getId(BuiltInRegistries.ITEM.get(ResourceLocation.parse(l.item())));
    return switch(i%WORDS){case 0->1;case 1->item&65535;case 2->item>>>16;case 3->l.count();case 4->(int)l.price()&65535;case 5->(int)(l.price()>>>16)&65535;case 6->l.seller().equals(p.getUUID())?1:0;default->0;};}
   public void set(int v){data[i]=v&65535;}
  });}
 }
 public boolean present(int n){return data[n*WORDS]!=0;}
 public ItemStack item(int n){int i=n*WORDS;return new ItemStack(BuiltInRegistries.ITEM.byId(data[i+1]|data[i+2]<<16));}
 public int count(int n){return data[n*WORDS+3];}
 public long price(int n){int i=n*WORDS;return (long)data[i+4]|(long)data[i+5]<<16;}
 public boolean own(int n){return data[n*WORDS+6]!=0;}
 @Override public boolean stillValid(Player p){return p.level().isClientSide||p instanceof ServerPlayer sp&&pos!=null&&WorldEconomy.get(sp.server).mode()==WorldEconomy.Mode.FREE_MARKET&&p.level().getBlockState(pos).is(MarketRegistry.EXCHANGE.get())&&p.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)<=64;}
 @Override public ItemStack quickMoveStack(Player p,int n){return ItemStack.EMPTY;}
 @Override public boolean clickMenuButton(Player p,int n){
  if(!(p instanceof ServerPlayer sp)||!stillValid(p)||n<0)return false;var d=WorldEconomy.get(sp.server);boolean ok=false;
  if(n<ROWS){var l=snapshot[n];if(l!=null)ok=d.exchange().take(sp,d,n,l.serial(),l.seller().equals(sp.getUUID()));}
  else if(n>=100&&n<100+PRICES.length*3){int v=n-100;ok=d.exchange().list(sp,d,new int[]{1,16,64}[v%3],PRICES[v/3]);}
  if(ok)sp.closeContainer();else sp.sendSystemMessage(net.minecraft.network.chat.Component.literal("Операция недоступна. Проверьте товар, баланс и свободное место."));
  return ok;
 }
}
