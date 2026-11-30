package io.github.miniezi.energytycoon;
public final class OreProgression {
 private OreProgression(){}
 public static final long[] COST={0,1500,12000,80000,400000};
 public static final int[] LICENSE={0,1,2,3,4};
 public static final int[] INTERVAL={20,16,12,8,4};
 // Columns: stone, coal, copper, iron, redstone, gold, lapis, quartz, diamond, emerald.
 public static final int[][] WEIGHTS={
 {690,110,90,50,45,15,0,0,0,0},
 {570,110,110,85,65,30,30,0,0,0},
 {450,100,130,100,75,45,45,45,10,0},
 {350,90,140,120,90,65,55,60,25,5},
 {250,80,150,140,100,80,65,75,45,15}};
 public static int ore(int level,int roll){
  if(level<1||level>5||roll<0||roll>=1000)throw new IllegalArgumentException();
  for(int n=0;n<10;n++){roll-=WEIGHTS[level-1][n];if(roll<0)return n;}
  throw new IllegalStateException("weights");
 }
}
