package io.github.miniezi.energytycoon;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class TradeRulesTest {
 @Test void noDirectArbitrage(){for(String id:new String[]{"minecraft:raw_iron","minecraft:raw_copper","minecraft:raw_gold","minecraft:coal","minecraft:glass","minecraft:iron_ingot"})assertTrue(TradeRules.sell(id)==0||TradeRules.buy(id)==0||TradeRules.sell(id)<TradeRules.buy(id));}
 @Test void processingMargin(){assertEquals(2,2*TradeRules.sell("minecraft:iron_ingot")-TradeRules.buy("minecraft:raw_iron"));}
 @Test void forbidden(){assertEquals(0,TradeRules.sell("minecraft:diamond_block"));assertEquals(0,TradeRules.buy("minecraft:command_block"));}
}
