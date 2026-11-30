package io.github.miniezi.energytycoon;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
public final class IslandOreGenerator {
 private IslandOreGenerator(){}
 private static BlockPos point(ServerPlayer p){
  var d=WorldEconomy.get(p.server);int i=d.island(p.getUUID());
  if(!d.skyblockEnabled()||i<0||p.level()!=p.server.overworld())return null;
  return StarterIsland.at(IslandLayout.center(i),4,1,1);
 }
 public static BlockState roll(int n){
  if(n<690)return Blocks.COBBLESTONE.defaultBlockState();
  if(n<800)return Blocks.COAL_ORE.defaultBlockState();
  if(n<880)return Blocks.IRON_ORE.defaultBlockState();
  if(n<930)return Blocks.COPPER_ORE.defaultBlockState();
  if(n<945)return Blocks.GOLD_ORE.defaultBlockState();
  return Blocks.REDSTONE_ORE.defaultBlockState();
 }
 public static void tick(PlayerTickEvent.Post e){
  if(!(e.getEntity() instanceof ServerPlayer p)||p.tickCount%20!=0)return;
  var pos=point(p);if(pos==null||p.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)>4096)return;
  var l=p.server.overworld();
  if(l.getBlockState(pos.below()).is(Blocks.BEDROCK)&&l.getBlockState(pos).isAir())l.setBlockAndUpdate(pos,roll(l.random.nextInt(1000)));
 }
 public static void protect(BlockEvent.BreakEvent e){
  if(!(e.getPlayer() instanceof ServerPlayer p))return;
  var pos=point(p);if(pos!=null&&e.getPos().equals(pos.below()))e.setCanceled(true);
 }
}
