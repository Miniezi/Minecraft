package io.github.miniezi.energytycoon;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class IslandLayoutTest {
 @Test void spacing(){assertEquals(512,IslandLayout.center(1).x());assertFalse(IslandLayout.contains(0,512,0));}
 @Test void bounds(){assertTrue(IslandLayout.contains(0,128,128));assertFalse(IslandLayout.contains(0,129,0));}
}
