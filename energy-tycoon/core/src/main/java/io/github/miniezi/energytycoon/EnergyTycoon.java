package io.github.miniezi.energytycoon;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

@Mod("energy_tycoon")
public final class EnergyTycoon {
    public EnergyTycoon(net.neoforged.bus.api.IEventBus modBus) { MarketRegistry.register(modBus); IndustryRegistry.register(modBus); NeoForge.EVENT_BUS.addListener(this::registerCommands); NeoForge.EVENT_BUS.addListener(IslandBootstrap::login); NeoForge.EVENT_BUS.addListener(SkyblockSurvival::tick); NeoForge.EVENT_BUS.addListener(SkyblockSurvival::respawn); NeoForge.EVENT_BUS.addListener(IslandProtection::onBreak); NeoForge.EVENT_BUS.addListener(IslandProtection::onPlace); NeoForge.EVENT_BUS.addListener(IslandProtection::onUse); NeoForge.EVENT_BUS.addListener(IslandProtection::onAttack); NeoForge.EVENT_BUS.addListener(MerchantNPC::interact); NeoForge.EVENT_BUS.addListener(IslandOreGenerator::tick); NeoForge.EVENT_BUS.addListener(IslandOreGenerator::protect); }
    private void registerCommands(RegisterCommandsEvent event) {
        var mode = Commands.literal("mode").requires(s -> s.hasPermission(2));
        for (var option : WorldEconomy.Mode.values()) {
            if (option == WorldEconomy.Mode.UNSET) continue;
            mode.then(Commands.literal(option.name().toLowerCase(java.util.Locale.ROOT)).executes(ctx -> {
                var data = WorldEconomy.get(ctx.getSource().getServer());
                if (!data.choose(option)) {
                    ctx.getSource().sendFailure(Component.literal("Режим уже выбран."));
                    return 0;
                }
                ctx.getSource().sendSuccess(() -> Component.literal("Режим: " + option), true);
                return 1;
            }));
        }
        event.getDispatcher().register(Commands.literal("etcore")
            .then(mode)
            .then(Commands.literal("skyblock_enable").requires(s->s.hasPermission(2)).executes(c->{
                var sp=c.getSource().getPlayerOrException();
                var d=WorldEconomy.get(sp.server);d.enableSkyblock();IslandBootstrap.rules(sp);
                if(d.mode()==WorldEconomy.Mode.UNSET)sp.openMenu(new net.minecraft.world.SimpleMenuProvider((id,inv,p)->new SetupMenu(id,inv),Component.literal("ENERGY TYCOON")));
                else for(var p:sp.server.getPlayerList().getPlayers())if(d.island(p.getUUID())<0)IslandBootstrap.join(p);
                return 1;
            }))
            .then(Commands.literal("setup").requires(s->s.hasPermission(2)).executes(c->{
                var sp=c.getSource().getPlayerOrException();
                if(WorldEconomy.get(sp.server).mode()!=WorldEconomy.Mode.UNSET)return 0;
                sp.openMenu(new net.minecraft.world.SimpleMenuProvider((id,inv,p)->new SetupMenu(id,inv),Component.literal("ENERGY TYCOON")));return 1;
            }))
            .then(Commands.literal("company").executes(c->{
                var sp=c.getSource().getPlayerOrException();
                if(WorldEconomy.get(sp.server).mode()==WorldEconomy.Mode.UNSET)return 0;
                sp.openMenu(new net.minecraft.world.SimpleMenuProvider((id,inv,p)->new CompanyMenu(id,inv),Component.literal("Управление компанией")));return 1;
            }))
            .then(Commands.literal("merchants").requires(s->s.hasPermission(2)).executes(c->{
                var p=c.getSource().getPlayerOrException();var d=WorldEconomy.get(p.server);
                if(d.mode()==WorldEconomy.Mode.UNSET||d.island(p.getUUID())<0)return 0;
                var center=IslandLayout.center(d.island(p.getUUID()));
                return MerchantNPC.spawn(p.server.overworld(),center.x(),center.z());
            }))
            .then(TestCommands.tree())
            .then(BusinessCommands.tree())
            .then(CompanyCommands.tree())
            .then(TradeCommands.tree())
            .then(IslandCommands.tree())
            .then(Commands.literal("grid_upgrade").executes(ctx -> {
                var player=ctx.getSource().getPlayerOrException();
                var d=WorldEconomy.get(ctx.getSource().getServer());
                if(d.mode()==WorldEconomy.Mode.UNSET || !d.upgrade(player.getUUID())) return 0;
                ctx.getSource().sendSuccess(()->Component.literal("Сеть: "+Economy.gridLimit(d.tier(player.getUUID()))+" FE/t"),false);return 1;
            }))
            .then(Commands.literal("transfer").then(Commands.argument("player",net.minecraft.commands.arguments.EntityArgument.player()).then(Commands.argument("amount",com.mojang.brigadier.arguments.LongArgumentType.longArg(1)).executes(ctx -> {
                var p=ctx.getSource().getPlayerOrException();
                var target=net.minecraft.commands.arguments.EntityArgument.getPlayer(ctx,"player");
                var d=WorldEconomy.get(ctx.getSource().getServer());
                if(!d.transfer(p.getUUID(),target.getUUID(),com.mojang.brigadier.arguments.LongArgumentType.getLong(ctx,"amount")))return 0;
                ctx.getSource().sendSuccess(()->Component.literal("Перевод выполнен."),false);return 1;
            }))))
            .then(Commands.literal("balance").executes(ctx -> {
                var data = WorldEconomy.get(ctx.getSource().getServer());
                if (data.mode() == WorldEconomy.Mode.UNSET) {
                    ctx.getSource().sendFailure(Component.literal("Администратор должен выбрать режим мира."));
                    return 0;
                }
                var player = ctx.getSource().getPlayerOrException();
                long balance = data.balance(player.getUUID());
                ctx.getSource().sendSuccess(() -> Component.literal("Баланс: " + balance), false);
                return 1;
            })));
        QuickCommands.register(event.getDispatcher());
    }
}
