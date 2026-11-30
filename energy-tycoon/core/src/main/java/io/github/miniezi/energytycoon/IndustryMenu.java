package io.github.miniezi.energytycoon;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
public final class IndustryMenu extends AbstractContainerMenu {
 private final int[] words=new int[84];
 private final BlockPos pos;
 private final IndustryEntity entity;
 public IndustryMenu(int id,Inventory inv){this(id,inv,null,null);}
 public IndustryMenu(int id,Inventory inv,BlockPos pos,IndustryEntity entity){
  super(MarketRegistry.INDUSTRY.get(),id);this.pos=pos;this.entity=entity;
  for(int n=0;n<words.length;n++){final int i=n;addDataSlot(new DataSlot(){
   public int get(){return entity==null?words[i]:(int)(entity.metric(inv.player.getUUID(),i/4) >>> (16*(i%4)))&65535;}
   public void set(int v){words[i]=v&65535;}
  });}
 }
 public long value(int index){long result=0;for(int n=0;n<4;n++)result|=(long)words[index*4+n]<<(16*n);return result;}
 @Override public boolean stillValid(Player p){
  if(p.level().isClientSide)return true;
  return entity!=null&&pos!=null&&p.level().getBlockEntity(pos)==entity&&entity.permitted(p.getUUID())&&p.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)<=64;
 }
 @Override public ItemStack quickMoveStack(Player p,int slot){return ItemStack.EMPTY;}
 @Override public boolean clickMenuButton(Player p,int action){
  if(!(p instanceof ServerPlayer)||!stillValid(p))return false;
  boolean ok=action==0?entity.toggle(p.getUUID()):action==5||action==6?entity.budgetAction(p.getUUID(),action):action>=120?entity.selectChemical(p.getUUID(),action-120):action>=80?entity.selectFluid(p.getUUID(),action-80):action>=20?entity.select(p.getUUID(),action-20):false;
  broadcastChanges();return ok;
 }
}
