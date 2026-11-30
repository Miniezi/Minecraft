package io.github.miniezi.energytycoon;
public final class MerchantReputation {
 private MerchantReputation(){}
 public static final int[] THRESHOLDS={0,3,8,15,25};
 public static final int[] DISCOUNTS={0,5,10,15,20};
 public static final String[] TITLES={"Новый клиент","Постоянный клиент","Партнёр","Надёжный поставщик","Почётный партнёр"};
 public static int rank(int points){int r=0;for(int n=1;n<THRESHOLDS.length;n++)if(points>=THRESHOLDS[n])r=n;return r;}
 public static long price(long base,int points){return Math.max(1,(base*(100-DISCOUNTS[rank(points)])+99)/100);}
 public static int bonusStock(int points){return rank(points);}
}
