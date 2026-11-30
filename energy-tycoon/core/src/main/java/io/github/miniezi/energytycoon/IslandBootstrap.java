package io.github.miniezi.energytycoon;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.GameRules;
import net.minecraft.network.chat.Component;
public final class IslandBootstrap {
 private IslandBootstrap(){}
 public static boolean join(ServerPlayer p){
  var server=p.server;var level=server.overworld();var d=WorldEconomy.get(server);
  if(d.mode()==WorldEconomy.Mode.UNSET)return false;
  int i=d.island(p.getUUID());
  if(i>=0){
   var c=IslandLayout.center(i);var floor=new BlockPos(c.x(),IslandLayout.Y,c.z());
   if(!level.getBlockState(floor).isFaceSturdy(level,floor,net.minecraft.core.Direction.UP)||!level.getBlockState(floor.above()).isAir()||!level.getBlockState(floor.above(2)).isAir())return false;
   p.teleportTo(level,c.x()+0.5,IslandLayout.Y+1,c.z()+0.5,p.getYRot(),p.getXRot());p.getPersistentData().putBoolean("energy_tycoon_joined",true);return true;
  }
  if(d.nextIslandIndex()>=10000)return false;
  var c=IslandLayout.center(d.nextIslandIndex());
  for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++)for(int y=0;y<=3;y++)
   if(!level.getBlockState(new BlockPos(c.x()+x,IslandLayout.Y+y,c.z()+z)).isAir())return false;
  d.reserveIsland(p.getUUID());
  for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++)level.setBlockAndUpdate(new BlockPos(c.x()+x,IslandLayout.Y,c.z()+z),Blocks.STONE_BRICKS.defaultBlockState());
  level.setBlockAndUpdate(new BlockPos(c.x()-3,IslandLayout.Y+1,c.z()),MarketRegistry.BLOCK.get().defaultBlockState());
  level.setBlockAndUpdate(new BlockPos(c.x()+3,IslandLayout.Y+1,c.z()),IndustryRegistry.GRID.get().defaultBlockState());
  if(level.getBlockEntity(new BlockPos(c.x()+3,IslandLayout.Y+1,c.z())) instanceof IndustryEntity be)be.claim(p.getUUID());
  level.setBlockAndUpdate(new BlockPos(c.x(),IslandLayout.Y+1,c.z()-3),MarketRegistry.COMPUTER.get().defaultBlockState());
  level.setBlockAndUpdate(new BlockPos(c.x(),IslandLayout.Y+1,c.z()+3),Blocks.CRAFTING_TABLE.defaultBlockState());
  p.teleportTo(level,c.x()+0.5,IslandLayout.Y+1,c.z()+0.5,p.getYRot(),p.getXRot());
  MerchantNPC.spawn(level,c.x(),c.z());d.balance(p.getUUID());StarterKit.give(p);p.getPersistentData().putBoolean("energy_tycoon_joined",true);
  return true;
 }
 public static void login(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent e){
  if(!(e.getEntity() instanceof ServerPlayer p))return;
  var d=WorldEconomy.get(p.server);
  if(!d.skyblockEnabled())return;
  if(d.mode()==WorldEconomy.Mode.UNSET){
   if(p.hasPermissions(2))p.openMenu(new net.minecraft.world.SimpleMenuProvider((id,inv,user)->new SetupMenu(id,inv),Component.literal("ENERGY TYCOON")));
   else p.sendSystemMessage(Component.literal("Ожидается выбор режима администратором."));
  }else if(d.island(p.getUUID())<0||(d.mode()==WorldEconomy.Mode.COOPERATIVE&&!p.getPersistentData().getBoolean("energy_tycoon_joined"))){
   if(join(p))p.getPersistentData().putBoolean("energy_tycoon_joined",true);
   else p.sendSystemMessage(Component.literal("Не удалось создать остров. Обратитесь к администратору."));
  }
 }
 public static void rules(ServerPlayer p){
  var rules=p.server.overworld().getGameRules();
  rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
  rules.getRule(GameRules.RULE_KEEPINVENTORY).set(true,p.server);
 }
}
