package io.github.miniezi.energytycoon;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SupplyContractsTest{
 @Test void caps(){assertEquals(10,SupplyContracts.advance(8,10,16));assertEquals(9,SupplyContracts.advance(8,10,1));assertEquals(10,SupplyContracts.advance(10,10,16));}
 @Test void validates(){assertThrows(IllegalArgumentException.class,()->SupplyContracts.advance(0,10,-1));}
 @Test void catalog(){for(var o:SupplyContracts.ORDERS){assertTrue(TradeRules.sell(o.item())>0);assertTrue(o.count()>0);assertTrue(o.bonus()>0);assertTrue(o.license()<Progression.count());}}
}
