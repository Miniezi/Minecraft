package io.github.miniezi.energytycoon;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
public final class IslandStyleMenu extends AbstractContainerMenu {
 public IslandStyleMenu(int id,Inventory inv){super(MarketRegistry.ISLAND_STYLE.get(),id);}
 @Override public boolean stillValid(Player p){return p.level().isClientSide||p instanceof ServerPlayer sp&&WorldEconomy.get(sp.server).skyblockEnabled()&&WorldEconomy.get(sp.server).mode()!=WorldEconomy.Mode.UNSET&&WorldEconomy.get(sp.server).island(sp.getUUID())<0;}
 @Override public ItemStack quickMoveStack(Player p,int n){return ItemStack.EMPTY;}
 @Override public boolean clickMenuButton(Player p,int n){
  if(!(p instanceof ServerPlayer sp)||!stillValid(p)||n<0||n>=IslandStyle.values().length)return false;
  boolean ok=IslandBootstrap.create(sp,IslandStyle.values()[n]);
  if(ok){sp.closeContainer();for(var other:sp.server.getPlayerList().getPlayers())if(other!=sp&&WorldEconomy.get(sp.server).mode()==WorldEconomy.Mode.COOPERATIVE&&WorldEconomy.get(sp.server).island(other.getUUID())>=0){other.closeContainer();IslandBootstrap.join(other);}}
  return ok;
 }
}
