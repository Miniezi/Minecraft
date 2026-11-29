package io.github.miniezi.energytycoon;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
public final class StarterKit {
 private StarterKit(){}
 public static void give(ServerPlayer p){
  var d=WorldEconomy.get(p.server);
  if(!d.claimKit(p.getUUID()))return;
  for(var stack:new ItemStack[]{new ItemStack(Items.IRON_PICKAXE),new ItemStack(Items.IRON_AXE),new ItemStack(Items.TORCH,16),new ItemStack(Items.COBBLESTONE,64),new ItemStack(Items.BREAD,16)})
   if(!p.getInventory().add(stack)&&!stack.isEmpty())p.drop(stack,false);
 }
}
