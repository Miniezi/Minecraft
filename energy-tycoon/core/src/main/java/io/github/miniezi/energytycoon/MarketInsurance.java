package io.github.miniezi.energytycoon;
import java.util.List;
public final class MarketInsurance {
 private MarketInsurance(){}
 public record Plan(String name,long premium,long cap,int license){}
 public static final List<Plan> PLANS=List.of(new Plan("Базовый",500,2000,1),new Plan("Промышленный",5000,20000,3),new Plan("Корпоративный",50000,200000,5));
 public static final int DAYS=18;
 public static long compensation(long nominal,long actual,int count,long remaining){
  if(nominal<=actual||actual<0||count<=0||remaining<=0)return 0;
  return Math.min(remaining,(nominal-actual)*count/2);
 }
}
