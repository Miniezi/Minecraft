package io.github.miniezi.energytycoon;
public final class ImportPolicy {
 private ImportPolicy(){}
 public static final long[] RESERVES={0,50,100,250,500,1000,5000,10000,50000};
 public static final long[] BUDGETS={0,100,250,500,1000,5000,10000,50000,250000};
 public static int affordable(long balance,long reserve,long budget,long spent,long price,int requested){
  if(balance<0||reserve<0||budget<0||spent<0||price<=0||requested<=0)return 0;
  long available=balance>reserve?balance-reserve:0;
  if(budget>0)available=Math.min(available,spent>=budget?0:budget-spent);
  return (int)Math.min(requested,available/price);
 }
 public static int cycle(int index,int length){return Math.floorMod(index+1,length);}
}
