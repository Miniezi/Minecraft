package io.github.miniezi.energytycoon;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
public final class IslandProtection {
 private IslandProtection(){}
 private static boolean hubProtected(ServerPlayer p,BlockPos pos){return p.level().dimension()==Level.OVERWORLD&&WorldEconomy.get(p.server).skyblockEnabled()&&TradeHub.contains(pos)&&!p.hasPermissions(2);}
 private static boolean allowed(ServerPlayer player,BlockPos pos){
  if(player.level().dimension()!=Level.OVERWORLD||player.hasPermissions(2))return true;
  if(TradeHub.contains(pos))return true;
  return WorldEconomy.get(player.server).canInteract(player.getUUID(),pos.getX(),pos.getZ());
 }
 public static void onBreak(BlockEvent.BreakEvent e){
  if(e.getPlayer() instanceof ServerPlayer p&&(!allowed(p,e.getPos())||hubProtected(p,e.getPos())))e.setCanceled(true);
 }
 public static void onPlace(BlockEvent.EntityPlaceEvent e){
  if(e.getEntity() instanceof ServerPlayer p){
   if(!allowed(p,e.getPos())||hubProtected(p,e.getPos())){e.setCanceled(true);return;}
   var d=WorldEconomy.get(p.server);
   if(d.skyblockEnabled()&&d.mode()!=WorldEconomy.Mode.UNSET&&!p.isCreative()){
    String id=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(e.getPlacedBlock().getBlock()).toString();
    if(Equipment.required(id)>d.license(p.getUUID())||!d.technologyAllowed(p.getUUID(),id)){e.setCanceled(true);p.sendSystemMessage(net.minecraft.network.chat.Component.literal("Нужна промышленная лицензия или исследование."));}
   }
  }
 }
 public static void onUse(PlayerInteractEvent.RightClickBlock e){
  if(!(e.getEntity() instanceof ServerPlayer p))return;
  if(hubProtected(p,e.getPos())){
   var state=p.level().getBlockState(e.getPos());
   if(state.is(MarketRegistry.EXCHANGE.get())&&!p.isShiftKeyDown())return;
   boolean publicTerminal=state.is(MarketRegistry.BLOCK.get())||state.is(MarketRegistry.COMPUTER.get())||state.is(MarketRegistry.RESEARCH.get());
   if(!publicTerminal||!e.getItemStack().isEmpty())e.setCanceled(true);
   return;
  }
  if(!allowed(p,e.getPos())||(e.getFace()!=null&&(!allowed(p,e.getPos().relative(e.getFace()))||hubProtected(p,e.getPos().relative(e.getFace())))))e.setCanceled(true);
 }
 public static void onAttack(AttackEntityEvent e){
  if(e.getEntity() instanceof ServerPlayer p&&(!allowed(p,e.getTarget().blockPosition())||hubProtected(p,e.getTarget().blockPosition())))e.setCanceled(true);
 }
}
