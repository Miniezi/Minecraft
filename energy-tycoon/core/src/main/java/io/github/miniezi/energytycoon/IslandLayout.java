package io.github.miniezi.energytycoon;
public final class IslandLayout {
 private IslandLayout(){}
 public static final int SPACING=512, RADIUS=128, Y=100;
 public record Center(int x,int z){}
 public static Center center(int index){
  if(index<0||index>=10000)throw new IllegalArgumentException("island index");
  return new Center((index%100)*SPACING,(index/100)*SPACING);
 }
 public static boolean contains(int index,int x,int z){
  var c=center(index);return Math.abs((long)x-c.x())<=RADIUS&&Math.abs((long)z-c.z())<=RADIUS;
 }
}
