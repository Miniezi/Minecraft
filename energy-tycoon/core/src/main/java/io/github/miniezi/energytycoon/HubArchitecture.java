package io.github.miniezi.energytycoon;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
public final class HubArchitecture {
 private HubArchitecture(){}
 private static void set(ServerLevel l,int x,int y,int z,Block b){l.setBlock(new BlockPos(TradeHub.X+x,TradeHub.Y+y,TradeHub.Z+z),b.defaultBlockState(),2);}
 public static void district(ServerLevel l,int cx,int cz,int w,int d,int h,Block wall,Block trim,Block glass){
  for(int x=-w;x<=w;x++)for(int z=-d;z<=d;z++){
   set(l,cx+x,0,cz+z,Blocks.POLISHED_ANDESITE);
   boolean edge=Math.abs(x)==w||Math.abs(z)==d;
   if(edge)for(int y=1;y<h;y++){
    boolean door=z==d&&Math.abs(x)<=2&&y<=3;
    if(door)continue;
    boolean pillar=(Math.abs(x)==w&&Math.abs(z)==d)||(Math.abs(z)==d&&Math.floorMod(x,5)==0)||(Math.abs(x)==w&&Math.floorMod(z,5)==0);
    set(l,cx+x,y,cz+z,pillar||y==1||y==h-1?trim:y>=3&&y<=h-3?glass:wall);
   }
   set(l,cx+x,h,cz+z,edge?trim:Blocks.DEEPSLATE_TILES);
   if(x%5==0&&z%5==0&&!edge)set(l,cx+x,h-1,cz+z,Blocks.SEA_LANTERN);
  }
  for(int x=-w-1;x<=w+1;x++)for(int z=-d-1;z<=d+1;z++)if(Math.abs(x)==w+1||Math.abs(z)==d+1)set(l,cx+x,h,cz+z,trim);
 }
 public static void city(ServerLevel l){
  district(l,-27,-27,15,12,10,Blocks.BRICKS,Blocks.POLISHED_DEEPSLATE,Blocks.GLASS_PANE);
  district(l,27,-27,15,12,12,Blocks.QUARTZ_BLOCK,Blocks.SMOOTH_STONE,Blocks.LIGHT_BLUE_STAINED_GLASS);
  district(l,-27,27,15,12,9,Blocks.BRICKS,Blocks.STONE_BRICKS,Blocks.GLASS_PANE);
  district(l,27,27,15,12,10,Blocks.POLISHED_ANDESITE,Blocks.CUT_COPPER,Blocks.GLASS_PANE);
  set(l,-27,1,-27,MarketRegistry.BLOCK.get());set(l,27,1,-27,MarketRegistry.RESEARCH.get());
  set(l,-27,1,27,MarketRegistry.COMPUTER.get());set(l,27,1,27,MarketRegistry.COMPUTER.get());
  for(int x:new int[]{-38,-16})for(int y=10;y<=19;y++)for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)if(Math.abs(dx)==1||Math.abs(dz)==1)set(l,x+dx,y,20+dz,y%5==0?Blocks.POLISHED_DEEPSLATE:Blocks.BRICKS);
  for(int x=-45;x<=45;x+=10)for(int z:new int[]{-8,8}){for(int y=1;y<=4;y++)set(l,x,y,z,Blocks.POLISHED_DEEPSLATE_WALL);set(l,x,5,z,Blocks.SEA_LANTERN);}
  for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++)if(Math.abs(x)==4||Math.abs(z)==4)set(l,x,0,z,Blocks.COPPER_BLOCK);
 }
}
