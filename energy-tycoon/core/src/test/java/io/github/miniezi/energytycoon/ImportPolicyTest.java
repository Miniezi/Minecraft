package io.github.miniezi.energytycoon;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ImportPolicyTest{
 @Test void reserve(){assertEquals(5,ImportPolicy.affordable(150,100,0,0,10,16));assertEquals(0,ImportPolicy.affordable(90,100,0,0,10,16));}
 @Test void budget(){assertEquals(2,ImportPolicy.affordable(1000,100,100,80,10,16));assertEquals(0,ImportPolicy.affordable(1000,0,100,100,10,16));}
 @Test void unlimited(){assertEquals(16,ImportPolicy.affordable(1000,0,0,500,10,16));assertEquals(0,ImportPolicy.affordable(1000,0,0,0,0,16));}
}
