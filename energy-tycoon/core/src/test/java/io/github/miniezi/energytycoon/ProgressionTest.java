package io.github.miniezi.energytycoon;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ProgressionTest {
 @Test void repayment(){assertEquals(550,Progression.repayment(500));assertEquals(2,Progression.repayment(1));}
 @Test void prices(){assertEquals(7,Progression.exportPrice(7,0));assertEquals(3,Progression.exportPrice(7,6400));assertTrue(Progression.exportPrice(7,Long.MAX_VALUE)>0);}
 @Test void stages(){assertEquals(6,Progression.count());assertThrows(IllegalArgumentException.class,()->Progression.stage(6));}
 @Test void contract(){assertEquals(20,Progression.contract(0).bonus());assertThrows(IllegalArgumentException.class,()->Progression.contract(5));}
}
