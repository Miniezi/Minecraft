package io.github.miniezi.energytycoon;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.LeavesBlock;
public final class StarterIsland {
 private StarterIsland(){}
 public static BlockPos at(IslandLayout.Center c,int x,int y,int z){return new BlockPos(c.x()+x,IslandLayout.Y+y,c.z()+z);}
 private static void set(ServerLevel l,IslandLayout.Center c,int x,int y,int z,BlockState b){l.setBlock(at(c,x,y,z),b,3);}
 public static boolean clear(ServerLevel l,IslandLayout.Center c){
  for(int x=-8;x<=8;x++)for(int z=-8;z<=8;z++)for(int y=-7;y<=8;y++)if(!l.getBlockState(at(c,x,y,z)).isAir())return false;
  return true;
 }
 public static void build(ServerLevel l,IslandLayout.Center c){build(l,c,IslandStyle.CLASSIC);}
 public static void build(ServerLevel l,IslandLayout.Center c,IslandStyle style){
  for(int y=-6;y<=0;y++){
   int radius=7+y;
   for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++){
    if(x*x+z*z>radius*radius+radius)continue;
    int h=Math.floorMod(x*73+z*131+c.x()+c.z(),7);
    var b=y==0?Blocks.GRASS_BLOCK:y>=-2?Blocks.DIRT:h==0?Blocks.COBBLESTONE:h==1?Blocks.ANDESITE:Blocks.STONE;
    // Identical resource blocks and volume: styles only permute their positions.
    if(y==0&&style!=IslandStyle.CLASSIC&&Math.abs(x)>=5&&Math.abs(z)<=2){
     int sx=z,sz=x;
     set(l,c,sx,y,sz,b.defaultBlockState());
    }else set(l,c,x,y,z,b.defaultBlockState());
   }
  }
  for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)set(l,c,x,0,z,Blocks.COBBLESTONE.defaultBlockState());
  // Surface patterns are cosmetic variations of the same nine cobblestone blocks.
  if(style!=IslandStyle.CLASSIC){
   for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)if(x!=0||z!=0)set(l,c,x,0,z,Blocks.GRASS_BLOCK.defaultBlockState());
   int[][] pattern=switch(style){
    case INDUSTRIAL->new int[][]{{-2,0},{-1,0},{1,0},{2,0},{0,-2},{0,-1},{0,1},{0,2}};
    case ROCKY->new int[][]{{-5,-1},{-5,0},{-5,1},{-4,-1},{5,-1},{5,0},{5,1},{4,-1}};
    default->new int[][]{{-2,-4},{-1,-4},{0,-4},{1,-4},{2,-4},{0,-3},{0,-2},{0,-1}};
   };
   for(int[] p:pattern)set(l,c,p[0],0,p[1],Blocks.COBBLESTONE.defaultBlockState());
  }
  for(int y=1;y<=4;y++)set(l,c,-3,y,-2,Blocks.OAK_LOG.defaultBlockState());
  var leaf=Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE,1);
  for(int y=3;y<=5;y++)for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++){
   if(Math.abs(x)+Math.abs(z)>3||y==5&&Math.abs(x)+Math.abs(z)>1)continue;
   if(l.getBlockState(at(c,-3+x,y,-2+z)).isAir())set(l,c,-3+x,y,-2+z,leaf);
  }
  for(int x=2;x<=3;x++)for(int z=-3;z<=-2;z++)set(l,c,x,0,z,Blocks.WATER.defaultBlockState());
  set(l,c,-2,1,3,Blocks.CRAFTING_TABLE.defaultBlockState());
  set(l,c,-1,1,3,Blocks.CHEST.defaultBlockState());
  set(l,c,0,1,3,Blocks.FURNACE.defaultBlockState());
  set(l,c,2,1,3,Blocks.TORCH.defaultBlockState());
  set(l,c,-4,1,1,Blocks.OAK_SAPLING.defaultBlockState());
  set(l,c,4,0,1,Blocks.BEDROCK.defaultBlockState());
  set(l,c,4,0,2,Blocks.COBBLESTONE.defaultBlockState());
  set(l,c,5,0,1,Blocks.COBBLESTONE.defaultBlockState());
  set(l,c,4,1,1,Blocks.COBBLESTONE.defaultBlockState());
 }
}
