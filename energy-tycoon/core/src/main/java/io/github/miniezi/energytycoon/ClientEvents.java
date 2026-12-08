package io.github.miniezi.energytycoon;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
@EventBusSubscriber(modid="energy_tycoon",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class ClientEvents {
 @SubscribeEvent public static void register(RegisterMenuScreensEvent event) { event.register(MarketRegistry.MENU.get(),MarketScreen::new); event.register(MarketRegistry.EXCHANGE_MENU.get(),ExchangeScreen::new); event.register(MarketRegistry.RESEARCH_MENU.get(),ResearchScreen::new); event.register(MarketRegistry.SETUP.get(),SetupScreen::new); event.register(MarketRegistry.ISLAND_STYLE.get(),IslandStyleScreen::new); event.register(MarketRegistry.COMPANY.get(),CompanyScreen::new); event.register(MarketRegistry.INDUSTRY.get(),IndustryScreen::new); event.register(MarketRegistry.MERCHANT.get(),MerchantScreen::new); }
}
