package io.github.miniezi.energytycoon;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class DailyLedgerTest {
 @Test void rotates(){assertEquals(LedgerWindow.slot(1),LedgerWindow.slot(15));assertFalse(LedgerWindow.matches(15,1));assertTrue(LedgerWindow.matches(15,15));assertFalse(LedgerWindow.matches(-1,-1));}
 @Test void slots(){for(int i=0;i<14;i++)assertEquals(i,LedgerWindow.slot(i));}
}
