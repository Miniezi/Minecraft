package io.github.miniezi.energytycoon;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class FinanceMathTest {
 @Test void saturates(){assertEquals(Long.MAX_VALUE,FinanceMath.add(Long.MAX_VALUE,1));}
 @Test void cashflow(){assertEquals(-10,FinanceMath.net(20,30));assertEquals(10,FinanceMath.net(30,20));}
}
