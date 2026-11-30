package io.github.miniezi.energytycoon;
public final class LedgerWindow {
 private LedgerWindow(){}
 public static final int DAYS=14;
 public static int slot(long day){return Math.floorMod(day,DAYS);}
 public static boolean matches(long stored,long requested){return requested>=0&&stored==requested;}
}
