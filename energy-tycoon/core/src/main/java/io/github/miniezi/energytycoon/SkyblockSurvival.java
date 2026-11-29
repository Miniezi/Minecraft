package io.github.miniezi.energytycoon;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
public final class SkyblockSurvival {
 private SkyblockSurvival(){}
 public static void tick(PlayerTickEvent.Post e){
  if(!(e.getEntity() instanceof ServerPlayer p))return;
  var d=WorldEconomy.get(p.server);
  if(!d.skyblockEnabled())return;
  p.getFoodData().setFoodLevel(20);
  p.getFoodData().setSaturation(5f);
  p.getFoodData().setExhaustion(0f);
 }
 public static void respawn(PlayerEvent.PlayerRespawnEvent e){
  if(!(e.getEntity() instanceof ServerPlayer p))return;
  var d=WorldEconomy.get(p.server);
  if(d.skyblockEnabled()&&d.mode()!=WorldEconomy.Mode.UNSET&&d.island(p.getUUID())>=0)
   IslandBootstrap.join(p);
 }
}
