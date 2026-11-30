package io.github.miniezi.energytycoon;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
public final class ExchangeLots {
 public static final int CAPACITY=64, PER_SELLER=8;
 private ExchangeLots(){}
 public record Lot(long serial,UUID seller,String item,int count,long price){}
 private final CompoundTag rows;
 public ExchangeLots(CompoundTag rows){this.rows=rows;}
 public Lot get(int slot){
  if(slot<0||slot>=CAPACITY)return null;
  var r=rows.getCompound("lot"+slot);if(!r.hasUUID("seller"))return null;
  return new Lot(r.getLong("serial"),r.getUUID("seller"),r.getString("item"),r.getInt("count"),r.getLong("price"));
 }
 public boolean list(ServerPlayer p,WorldEconomy d,int count,long price){
  if(d.mode()!=WorldEconomy.Mode.FREE_MARKET||count<1||count>64||price<1||price>1000000000L)return false;
  var stack=p.getMainHandItem();if(stack.isEmpty()||stack.getCount()<count||!ItemStack.isSameItemSameComponents(stack,new ItemStack(stack.getItem())))return false;
  String id=BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
  if(!d.technologyAllowed(p.getUUID(),id)||d.license(p.getUUID())<Equipment.required(id))return false;
  int free=-1,own=0;for(int n=0;n<CAPACITY;n++){var l=get(n);if(l==null&&free<0)free=n;else if(l!=null&&l.seller().equals(p.getUUID()))own++;}
  if(free<0||own>=PER_SELLER||rows.getLong("serial")==Long.MAX_VALUE)return false;
  long serial=rows.getLong("serial")+1;rows.putLong("serial",serial);
  var r=new CompoundTag();r.putLong("serial",serial);r.putUUID("seller",p.getUUID());r.putString("item",id);r.putInt("count",count);r.putLong("price",price);
  rows.put("lot"+free,r);stack.shrink(count);d.setDirty();p.inventoryMenu.broadcastChanges();return true;
 }
 public boolean take(ServerPlayer p,WorldEconomy d,int slot,long serial,boolean cancel){
  var l=get(slot);if(d.mode()!=WorldEconomy.Mode.FREE_MARKET||l==null||l.serial()!=serial||cancel!=l.seller().equals(p.getUUID()))return false;
  if(!cancel&&(!d.technologyAllowed(p.getUUID(),l.item())||d.license(p.getUUID())<Equipment.required(l.item())))return false;
  var loc=ResourceLocation.tryParse(l.item());if(loc==null)return false;
  var item=BuiltInRegistries.ITEM.get(loc);if(item==Items.AIR)return false;
  var sample=new ItemStack(item);int room=0;
  for(var s:p.getInventory().items){if(s.isEmpty())room+=sample.getMaxStackSize();else if(ItemStack.isSameItemSameComponents(s,sample))room+=Math.max(0,s.getMaxStackSize()-s.getCount());}
  if(room<l.count())return false;
  if(!cancel){if(d.balance(l.seller())>Long.MAX_VALUE-l.price()||!d.debit(p.getUUID(),l.price()))return false;d.credit(l.seller(),l.price());}
  rows.remove("lot"+slot);d.setDirty();
  int left=l.count();while(left>0){int n=Math.min(left,sample.getMaxStackSize());var stack=new ItemStack(item,n);p.getInventory().add(stack);if(!stack.isEmpty())p.drop(stack,false);left-=n;}
  p.inventoryMenu.broadcastChanges();return true;
 }
}
