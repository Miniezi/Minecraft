package io.github.miniezi.energytycoon;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class DailyLedgerTest {
 @Test void recordsAndExpires(){
  var h=new CompoundTag();
  DailyLedger.record(h,"a",1,10,true);DailyLedger.record(h,"a",1,20,true);
  DailyLedger.record(h,"a",1,5,false);
  assertEquals(30,DailyLedger.read(h,"a",1,true));
  assertEquals(5,DailyLedger.read(h,"a",1,false));
  assertEquals(0,DailyLedger.read(h,"b",1,true));
  DailyLedger.record(h,"a",15,3,true);
  assertEquals(0,DailyLedger.read(h,"a",1,true));
  assertEquals(3,DailyLedger.read(h,"a",15,true));
 }
}
