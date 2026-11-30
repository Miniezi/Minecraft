package io.github.miniezi.energytycoon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.network.chat.Component;
public final class TradeHub {
 private TradeHub(){}
 public static final int X=-512,Z=0,Y=IslandLayout.Y;
 private static BlockPos pos(int x,int y,int z){return new BlockPos(X+x,Y+y,Z+z);}
 public static boolean contains(BlockPos p){return Math.abs((long)p.getX()-X)<=16&&Math.abs((long)p.getZ()-Z)<=16;}
 public static boolean visit(ServerPlayer p){
  var d=WorldEconomy.get(p.server);if(!d.skyblockEnabled()||d.mode()==WorldEconomy.Mode.UNSET)return false;
  var level=p.server.overworld();
  if(!ensure(level)){p.sendSystemMessage(Component.literal("Хаб недоступен: площадка занята."));return false;}
  p.teleportTo(level,X+0.5,Y+1,Z+0.5,p.getYRot(),p.getXRot());return true;
 }
 private static boolean ensure(ServerLevel level){
  if(!level.getBlockState(pos(0,0,0)).is(Blocks.POLISHED_DEEPSLATE)){
   for(int x=-10;x<=10;x++)for(int z=-10;z<=10;z++)for(int y=0;y<=3;y++)if(!level.getBlockState(pos(x,y,z)).isAir())return false;
   for(int x=-10;x<=10;x++)for(int z=-10;z<=10;z++){
    level.setBlockAndUpdate(pos(x,0,z),(x==0||z==0?Blocks.POLISHED_DEEPSLATE:Blocks.STONE_BRICKS).defaultBlockState());
    if(Math.abs(x)==10||Math.abs(z)==10)level.setBlockAndUpdate(pos(x,1,z),Blocks.IRON_BARS.defaultBlockState());
   }
   level.setBlockAndUpdate(pos(-3,1,0),MarketRegistry.BLOCK.get().defaultBlockState());
   level.setBlockAndUpdate(pos(3,1,0),MarketRegistry.COMPUTER.get().defaultBlockState());
   for(int x:new int[]{-7,7})for(int z:new int[]{-7,7})level.setBlockAndUpdate(pos(x,1,z),Blocks.SEA_LANTERN.defaultBlockState());
  }
  MerchantNPC.spawn(level,X,Z);
  return level.getBlockState(pos(0,0,0)).isFaceSturdy(level,pos(0,0,0),Direction.UP)&&level.getBlockState(pos(0,1,0)).isAir()&&level.getBlockState(pos(0,2,0)).isAir();
 }
}
