package io.github.miniezi.energytycoon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.network.chat.Component;
public final class TradeHub {
 private TradeHub(){}
 public static final int X=-512,Z=-512,Y=IslandLayout.Y;
 private static BlockPos pos(int x,int y,int z){return new BlockPos(X+x,Y+y,Z+z);}
 public static boolean contains(BlockPos p){return (Math.abs((long)p.getX()-X)<=58&&Math.abs((long)p.getZ()-Z)<=58)||(Math.abs((long)p.getX()+512)<=40&&Math.abs((long)p.getZ())<=40);}
 public static boolean visit(ServerPlayer p){
  var d=WorldEconomy.get(p.server);if(!d.skyblockEnabled()||d.mode()==WorldEconomy.Mode.UNSET)return false;
  var level=p.server.overworld();
  if(!ensure(level)){p.sendSystemMessage(Component.literal("Хаб недоступен: площадка занята."));return false;}
  p.teleportTo(level,X+0.5,Y+1,Z+0.5,p.getYRot(),p.getXRot());return true;
 }
 private static void pavilion(ServerLevel l,int cx,int cz){
  for(int x=-7;x<=7;x++)for(int z=-7;z<=7;z++){
   l.setBlockAndUpdate(pos(cx+x,0,cz+z),Blocks.POLISHED_ANDESITE.defaultBlockState());
   l.setBlockAndUpdate(pos(cx+x,6,cz+z),(Math.abs(x)==7||Math.abs(z)==7?Blocks.CUT_COPPER:Blocks.GLASS).defaultBlockState());
   if(Math.abs(x)==7&&Math.abs(z)==7)for(int y=1;y<=5;y++)l.setBlockAndUpdate(pos(cx+x,y,cz+z),Blocks.POLISHED_DEEPSLATE.defaultBlockState());
   if((Math.abs(x)==7||Math.abs(z)==7)&&Math.abs(x)+Math.abs(z)>9&&Math.abs(x)+Math.abs(z)<14)for(int y=2;y<=4;y++)l.setBlockAndUpdate(pos(cx+x,y,cz+z),Blocks.GLASS_PANE.defaultBlockState());
  }
  for(int x:new int[]{-5,5})for(int z:new int[]{-5,5})l.setBlockAndUpdate(pos(cx+x,5,cz+z),Blocks.SEA_LANTERN.defaultBlockState());
 }
 private static boolean ensure(ServerLevel level){
  if(!level.getBlockState(pos(0,0,0)).is(Blocks.POLISHED_DEEPSLATE)){
   for(int x=-50;x<=50;x++)for(int z=-50;z<=50;z++)for(int y=0;y<=20;y++)if(!level.getBlockState(pos(x,y,z)).isAir())return false;
   for(int x=-50;x<=50;x++)for(int z=-50;z<=50;z++){
    boolean road=Math.abs(x)<=6||Math.abs(z)<=6;
    level.setBlock(pos(x,0,z),(road?Blocks.POLISHED_DEEPSLATE:Math.floorMod(x+z,8)==0?Blocks.POLISHED_ANDESITE:Blocks.STONE_BRICKS).defaultBlockState(),2);
    if(Math.abs(x)==50||Math.abs(z)==50)level.setBlock(pos(x,1,z),Blocks.IRON_BARS.defaultBlockState(),2);
   }
   HubArchitecture.city(level);
   level.setBlockAndUpdate(pos(-3,1,0),MarketRegistry.BLOCK.get().defaultBlockState());
   level.setBlockAndUpdate(pos(3,1,0),MarketRegistry.COMPUTER.get().defaultBlockState());
  }
  if(level.getBlockState(pos(0,0,6)).isFaceSturdy(level,pos(0,0,6),Direction.UP)&&level.getBlockState(pos(0,1,6)).isAir())level.setBlockAndUpdate(pos(0,1,6),MarketRegistry.RESEARCH.get().defaultBlockState());
  if(level.getBlockState(pos(27,0,29)).isFaceSturdy(level,pos(27,0,29),Direction.UP)&&level.getBlockState(pos(27,1,29)).isAir())level.setBlockAndUpdate(pos(27,1,29),MarketRegistry.EXCHANGE.get().defaultBlockState());
  MerchantNPC.spawn(level,X,Z);
  return level.getBlockState(pos(0,0,0)).isFaceSturdy(level,pos(0,0,0),Direction.UP)&&level.getBlockState(pos(0,1,0)).isAir()&&level.getBlockState(pos(0,2,0)).isAir();
 }
}
