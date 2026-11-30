package io.github.miniezi.energytycoon;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
public final class StarterKit {
 private StarterKit(){}
 public static void give(ServerPlayer p){
  var d=WorldEconomy.get(p.server);
  if(!d.claimKit(p.getUUID()))return;
  for(var stack:new ItemStack[]{new ItemStack(Items.STONE_PICKAXE),new ItemStack(Items.STONE_AXE),new ItemStack(Items.TORCH,8),new ItemStack(Items.DIRT,16),new ItemStack(Items.LAVA_BUCKET),new ItemStack(Items.WATER_BUCKET),new ItemStack(Items.OAK_SAPLING,2),new ItemStack(Items.BONE_MEAL,8),new ItemStack(Items.WHEAT_SEEDS,4),new ItemStack(Items.POTATO),new ItemStack(Items.SUGAR_CANE),new ItemStack(Items.BREAD,8)})
   if(!p.getInventory().add(stack)&&!stack.isEmpty())p.drop(stack,false);
 }
}
