package io.github.miniezi.energytycoon;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
public final class ResearchMenu extends AbstractContainerMenu {
 private final BlockPos pos;
 private final int[] words=new int[15];
 public ResearchMenu(int id,Inventory inv){this(id,inv,null);}
 public ResearchMenu(int id,Inventory inv,BlockPos pos){
  super(MarketRegistry.RESEARCH_MENU.get(),id);this.pos=pos;
  for(int n=0;n<words.length;n++){final int i=n;addDataSlot(new DataSlot(){
   public int get(){if(!(inv.player instanceof ServerPlayer p))return words[i];var d=WorldEconomy.get(p.server);
    if(i==0)return d.technologyMask(p.getUUID());if(i==1)return d.license(p.getUUID());
    if(i==6)return d.researchNode(p.getUUID())+1;
    if(i>=7&&i<=10)return (int)(d.researchSeconds(p.getUUID())>>>(16*(i-7)))&65535;
    if(i>=11)return (int)(d.researchEnergyLeft(p.getUUID())>>>(16*(i-11)))&65535;
    return (int)(d.balance(p.getUUID())>>>(16*(i-2)))&65535;}
   public void set(int v){words[i]=v&65535;}
  });}
 }
 public int active(){return words[6]-1;}
 private long packed(int start){long v=0;for(int n=0;n<4;n++)v|=(long)words[n+start]<<(16*n);return v;}
 public long seconds(){return packed(7);}
 public long energyLeft(){return packed(11);}
 private int count(ServerPlayer p,net.minecraft.world.item.Item item){int n=0;for(var stack:p.getInventory().items)if(stack.is(item))n+=stack.getCount();return n;}
 private void consume(ServerPlayer p,net.minecraft.world.item.Item item,int amount){for(var stack:p.getInventory().items)if(stack.is(item)&&amount>0){int n=Math.min(amount,stack.getCount());stack.shrink(n);amount-=n;}}
 public int mask(){return words[0];}
 public int license(){return words[1];}
 public long balance(){long v=0;for(int n=0;n<4;n++)v|=(long)words[n+2]<<(16*n);return v;}
 @Override public boolean stillValid(Player p){return p.level().isClientSide||p instanceof ServerPlayer sp&&WorldEconomy.get(sp.server).skyblockEnabled()&&pos!=null&&p.level().getBlockState(pos).is(MarketRegistry.RESEARCH.get())&&p.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)<=64;}
 @Override public ItemStack quickMoveStack(Player p,int slot){return ItemStack.EMPTY;}
 @Override public boolean clickMenuButton(Player p,int n){if(!(p instanceof ServerPlayer sp)||!stillValid(p))return false;
  if(n<0||n>=Technology.NODES.size())return false;
  var iron=net.minecraft.world.item.Items.IRON_INGOT;var copper=net.minecraft.world.item.Items.COPPER_INGOT;
  if(count(sp,iron)<Technology.IRON[n]||count(sp,copper)<Technology.COPPER[n]){sp.sendSystemMessage(Component.literal("Недостаточно железа или меди."));return false;}
  boolean ok=WorldEconomy.get(sp.server).study(sp.getUUID(),n);
  if(ok){consume(sp,iron,Technology.IRON[n]);consume(sp,copper,Technology.COPPER[n]);sp.inventoryMenu.broadcastChanges();}
  sp.sendSystemMessage(Component.literal(ok?"Исследование запущено.":"Не выполнены условия исследования."));broadcastChanges();return ok;
 }
}
