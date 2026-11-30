package io.github.miniezi.energytycoon;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
public final class ResourceTrade {
 private ResourceTrade(){}
 public static boolean execute(ServerPlayer seller,ServerPlayer buyer,String id,int count,long price){
  if(seller==buyer||seller.server!=buyer.server||count<1||count>64||price<1)return false;
  var d=WorldEconomy.get(seller.server);
  if(d.mode()!=WorldEconomy.Mode.FREE_MARKET||!d.allied(seller.getUUID(),buyer.getUUID())||d.license(buyer.getUUID())<Equipment.required(id)||!d.technologyAllowed(buyer.getUUID(),id))return false;
  var location=ResourceLocation.tryParse(id);if(location==null)return false;
  Item item=BuiltInRegistries.ITEM.get(location);if(item==Items.AIR)return false;
  var sample=new ItemStack(item);
  int available=0,room=0;
  for(var s:seller.getInventory().items)if(ItemStack.isSameItemSameComponents(s,sample))available+=s.getCount();
  for(var s:buyer.getInventory().items){if(s.isEmpty())room+=sample.getMaxStackSize();else if(ItemStack.isSameItemSameComponents(s,sample))room+=Math.max(0,s.getMaxStackSize()-s.getCount());}
  if(available<count||room<count||!d.transfer(buyer.getUUID(),seller.getUUID(),price))return false;
  int remaining=count;
  for(var s:seller.getInventory().items){if(remaining==0)break;if(ItemStack.isSameItemSameComponents(s,sample)){int n=Math.min(remaining,s.getCount());s.shrink(n);remaining-=n;}}
  remaining=count;
  while(remaining>0){int n=Math.min(remaining,sample.getMaxStackSize());var stack=new ItemStack(item,n);buyer.getInventory().add(stack);if(!stack.isEmpty())buyer.drop(stack,false);remaining-=n;}
  seller.inventoryMenu.broadcastChanges();buyer.inventoryMenu.broadcastChanges();return true;
 }
}
