package io.github.miniezi.energytycoon;

public final class Progression {
 private Progression(){}
 public record Stage(String name,long price,long requiredFE){}
 private static final Stage[] STAGES={
  new Stage("Стартап",0,0),new Stage("Паровая энергетика",1000,10000000),
  new Stage("Топливная промышленность",10000,100000000),
  new Stage("Тяжёлая промышленность",75000,1000000000),
  new Stage("Атомная энергетика",500000,10000000000L),
  new Stage("Термоядерная энергетика",5000000,100000000000L)};
 public static int count(){return STAGES.length;}
 public static Stage stage(int level){if(level<0||level>=count())throw new IllegalArgumentException("stage");return STAGES[level];}
 public record Contract(long requiredFE,long bonus,int requiredLevel){}
 public static Contract contract(int index){
  if(index<0||index>=5)throw new IllegalArgumentException("contract");
  long amount=10000000L;
  for(int i=0;i<index;i++)amount*=10;
  return new Contract(amount,amount/500000,index);
 }
 public static long loanLimit(int stage){return 500L*(stage+1)*(stage+1);}
 public static long repayment(long principal){if(principal<=0)throw new IllegalArgumentException("principal");return Math.addExact(principal,Math.addExact(principal,9)/10);}
 public static long exportPrice(long base,long volume){
  if(base<=0||volume<0)throw new IllegalArgumentException("price");
  return Math.max(1,base*100/(100+Math.min(300,volume/64)));
 }
}
