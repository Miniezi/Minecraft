package io.github.miniezi.energytycoon;
import java.util.List;
public final class Research {
 private Research(){}
 public record Track(String name,String unit,int base,int step,long price,int license){
  public int rate(int level){return base+step*Math.max(0,Math.min(3,level));}
  public long cost(int level){return price*(1L<<Math.max(0,Math.min(3,level)));}
 }
 public static final List<Track> TRACKS=List.of(new Track("Предметная логистика","шт./t",16,16,2500,1),new Track("Жидкостная логистика","mB/t",4000,4000,3500,1));
 public static final int[] RADII={128,160,192,224};
 public static final long[] LAND_COST={0,15000,100000,500000};
}
