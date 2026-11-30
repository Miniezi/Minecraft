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
 public static BlockState roll(int n){return roll(1,n);}
 public static BlockState roll(int level,int n){
  return switch(OreProgression.ore(level,n)){
   case 1->Blocks.COAL_ORE.defaultBlockState();case 2->Blocks.COPPER_ORE.defaultBlockState();
   case 3->Blocks.IRON_ORE.defaultBlockState();case 4->Blocks.REDSTONE_ORE.defaultBlockState();
   case 5->Blocks.GOLD_ORE.defaultBlockState();case 6->Blocks.LAPIS_ORE.defaultBlockState();
   case 7->Blocks.NETHER_QUARTZ_ORE.defaultBlockState();case 8->Blocks.DIAMOND_ORE.defaultBlockState();
   case 9->Blocks.EMERALD_ORE.defaultBlockState();default->Blocks.COBBLESTONE.defaultBlockState();
  };
 }
 public static void tick(PlayerTickEvent.Post e){
  if(!(e.getEntity() instanceof ServerPlayer p))return;
  int tier=WorldEconomy.get(p.server).oreLevel(p.getUUID());
  if(p.server.overworld().getGameTime()%OreProgression.INTERVAL[tier-1]!=0)return;
  var pos=point(p);if(pos==null||p.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)>4096)return;
  var l=p.server.overworld();
  if(l.getBlockState(pos.below()).is(Blocks.BEDROCK)&&l.getBlockState(pos).isAir())l.setBlockAndUpdate(pos,roll(tier,l.random.nextInt(1000)));
 }
 public static void protect(BlockEvent.BreakEvent e){
  if(!(e.getPlayer() instanceof ServerPlayer p))return;
  var pos=point(p);if(pos!=null&&e.getPos().equals(pos.below()))e.setCanceled(true);
 }
}
