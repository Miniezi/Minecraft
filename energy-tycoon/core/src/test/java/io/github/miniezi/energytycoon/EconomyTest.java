package io.github.miniezi.energytycoon;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class EconomyTest {
 @Test void energyRemainder() { assertEquals(new Economy.Settlement(1, 25), Economy.settle(50_025,50_000)); }
 @Test void noFreeEnergy() { assertEquals(new Economy.Settlement(0, 0), Economy.settle(0,0)); }
 @Test void rejectNegative() { assertThrows(IllegalArgumentException.class, () -> Economy.settle(-1,0)); }
 @Test void rejectOverflow() { assertThrows(ArithmeticException.class, () -> Economy.cost(Long.MAX_VALUE,2)); }
 @Test void price() { assertEquals(192, Economy.cost(12,16)); }
 @Test void limit() { assertEquals(256, Economy.gridLimit(1)); assertThrows(IllegalArgumentException.class, () -> Economy.gridLimit(0)); }
}
