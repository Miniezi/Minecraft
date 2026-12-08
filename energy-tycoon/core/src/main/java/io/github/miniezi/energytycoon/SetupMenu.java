package io.github.miniezi.energytycoon;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
public final class SetupMenu extends AbstractContainerMenu {
 public SetupMenu(int id,Inventory inv){super(MarketRegistry.SETUP.get(),id);}
 @Override public boolean stillValid(Player p){return p.level().isClientSide||p instanceof ServerPlayer sp&&sp.hasPermissions(2)&&WorldEconomy.get(sp.server).mode()==WorldEconomy.Mode.UNSET;}
 @Override public ItemStack quickMoveStack(Player p,int slot){return ItemStack.EMPTY;}
 @Override public boolean clickMenuButton(Player p,int id){
  if(!(p instanceof ServerPlayer sp)||!stillValid(p)||id<0||id>2)return false;
  boolean ok=WorldEconomy.get(sp.server).choose(WorldEconomy.Mode.values()[id+1]);
  if(ok){sp.closeContainer();if(WorldEconomy.get(sp.server).skyblockEnabled()){for(var player:sp.server.getPlayerList().getPlayers())if(!IslandBootstrap.join(player))player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Площадка занята. Нужен пустой мир."));}}
  return ok;
 }
}
