package io.github.miniezi.energytycoon;
import net.minecraft.nbt.CompoundTag;
public final class DailyLedger {
 private DailyLedger(){}
 public static final int DAYS=LedgerWindow.DAYS;
 public static void record(CompoundTag history,String account,long day,long amount,boolean income){
  var rows=history.getCompound(account);
  String slot=Long.toString(LedgerWindow.slot(day));
  var row=rows.getCompound(slot);
  if(!row.contains("day")||row.getLong("day")!=day){row=new CompoundTag();row.putLong("day",day);}
  String field=income?"in":"out";
  row.putLong(field,FinanceMath.add(row.getLong(field),amount));
  rows.put(slot,row);history.put(account,rows);
 }
 public static long read(CompoundTag history,String account,long day,boolean income){
  if(day<0)return 0;
  var row=history.getCompound(account).getCompound(Long.toString(LedgerWindow.slot(day)));
  return row.contains("day")&&LedgerWindow.matches(row.getLong("day"),day)?row.getLong(income?"in":"out"):0;
 }
}
