package io.github.miniezi.energytycoon;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class MarketRegistry {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks("energy_tycoon");
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems("energy_tycoon");
    private static final DeferredRegister<MenuType<?>> MENUS=DeferredRegister.create(Registries.MENU,"energy_tycoon");
    public static final net.neoforged.neoforge.registries.DeferredBlock<MarketBlock> BLOCK=BLOCKS.register("market_terminal",()->new MarketBlock(BlockBehaviour.Properties.of().strength(3)));
    public static final net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.BlockItem> ITEM=ITEMS.registerSimpleBlockItem("market_terminal",BLOCK);
    public static final net.neoforged.neoforge.registries.DeferredHolder<MenuType<?>,MenuType<MarketMenu>> MENU=MENUS.register("market",()->new MenuType<>(MarketMenu::new,FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredHolder<MenuType<?>,MenuType<SetupMenu>> SETUP=MENUS.register("setup",()->new MenuType<>(SetupMenu::new,FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredHolder<MenuType<?>,MenuType<CompanyMenu>> COMPANY=MENUS.register("company",()->new MenuType<>(CompanyMenu::new,FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredBlock<CompanyBlock> COMPUTER=BLOCKS.register("company_computer",()->new CompanyBlock(BlockBehaviour.Properties.of().strength(3)));
    public static final net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.BlockItem> COMPUTER_ITEM=ITEMS.registerSimpleBlockItem("company_computer",COMPUTER);
    public static final net.neoforged.neoforge.registries.DeferredHolder<MenuType<?>,MenuType<IndustryMenu>> INDUSTRY=MENUS.register("industry",()->new MenuType<>(IndustryMenu::new,FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredHolder<MenuType<?>,MenuType<MerchantMenu>> MERCHANT=MENUS.register("merchant",()->new MenuType<>(MerchantMenu::new,FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredBlock<ResearchBlock> RESEARCH=BLOCKS.register("research_center",()->new ResearchBlock(BlockBehaviour.Properties.of().strength(3)));
    public static final net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.BlockItem> RESEARCH_ITEM=ITEMS.registerSimpleBlockItem("research_center",RESEARCH);
    public static final net.neoforged.neoforge.registries.DeferredHolder<MenuType<?>,MenuType<ResearchMenu>> RESEARCH_MENU=MENUS.register("research",()->new MenuType<>(ResearchMenu::new,FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredHolder<MenuType<?>,MenuType<IslandStyleMenu>> ISLAND_STYLE=MENUS.register("island_style",()->new MenuType<>(IslandStyleMenu::new,FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredBlock<ExchangeBlock> EXCHANGE=BLOCKS.register("exchange_terminal",()->new ExchangeBlock(BlockBehaviour.Properties.of().strength(3)));
    public static final net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.BlockItem> EXCHANGE_ITEM=ITEMS.registerSimpleBlockItem("exchange_terminal",EXCHANGE);
    public static final net.neoforged.neoforge.registries.DeferredHolder<MenuType<?>,MenuType<ExchangeMenu>> EXCHANGE_MENU=MENUS.register("exchange",()->new MenuType<>(ExchangeMenu::new,FeatureFlags.DEFAULT_FLAGS));
    public static void register(IEventBus bus) { BLOCKS.register(bus); ITEMS.register(bus); MENUS.register(bus); }
}
