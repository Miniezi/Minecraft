package io.github.miniezi.energytycoon;
public final class FinanceMath {
 private FinanceMath(){}
 public static long add(long a,long b){
  if(a<0||b<0)throw new IllegalArgumentException("negative");
  return a>Long.MAX_VALUE-b?Long.MAX_VALUE:a+b;
 }
 public static long net(long income,long expenses){return income-expenses;}
}
