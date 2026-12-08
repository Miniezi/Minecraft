package io.github.miniezi.energytycoon;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
public final class MerchantNPC {
 private MerchantNPC(){}
 private static final String TAG="energy_tycoon_merchant";
 public static int spawn(ServerLevel level,int cx,int cz){
  int made=0;
  VillagerProfession[] jobs={VillagerProfession.TOOLSMITH,VillagerProfession.LIBRARIAN,VillagerProfession.MASON,VillagerProfession.CARTOGRAPHER};
  for(int type=0;type<MerchantCatalog.TYPES.size();type++){
   int x=cx+(type%2==0?-4:4),z=cz+(type<2?-4:4);
   var pos=new BlockPos(x,IslandLayout.Y+1,z);
   if(!level.getBlockState(pos.below()).isFaceSturdy(level,pos.below(),net.minecraft.core.Direction.UP)||!level.getBlockState(pos).isAir()||!level.getBlockState(pos.above()).isAir())continue;
   if(!level.getEntitiesOfClass(Villager.class,new AABB(pos).inflate(2),v->v.getPersistentData().contains(TAG)).isEmpty())continue;
   var v=EntityType.VILLAGER.create(level);if(v==null)continue;
   v.moveTo(x+0.5,pos.getY(),z+0.5,0,0);
   v.setVillagerData(v.getVillagerData().setProfession(jobs[type]));
   v.setCustomName(Component.literal(MerchantCatalog.TYPES.get(type).name()));v.setCustomNameVisible(true);
   v.setNoAi(true);v.setInvulnerable(true);v.setPersistenceRequired();v.getPersistentData().putInt(TAG,type);
   if(level.addFreshEntity(v))made++;
  }
  return made;
 }
 public static void interact(PlayerInteractEvent.EntityInteract e){
  if(!(e.getTarget() instanceof Villager v)||!v.getPersistentData().contains(TAG))return;
  e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);
  if(!(e.getEntity() instanceof ServerPlayer p))return;
  var d=WorldEconomy.get(p.server);int type=v.getPersistentData().getInt(TAG);
  if(d.mode()==WorldEconomy.Mode.UNSET||type<0||type>=MerchantCatalog.TYPES.size()||p.distanceToSqr(v)>64)return;
  long cycle=MerchantCatalog.cycle(d.day());
  p.openMenu(new SimpleMenuProvider((id,inv,user)->new MerchantMenu(id,inv,v,type,cycle),Component.literal(MerchantCatalog.TYPES.get(type).name())));
 }
}
