package io.github.miniezi.energytycoon;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

@Mod("energy_tycoon")
public final class EnergyTycoon {
    public EnergyTycoon(net.neoforged.bus.api.IEventBus modBus) { MarketRegistry.register(modBus); NeoForge.EVENT_BUS.addListener(this::registerCommands); }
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
    }
}
