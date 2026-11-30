package io.github.miniezi.energytycoon;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
public final class TestCommands {
 private TestCommands(){}
 @FunctionalInterface private interface Operation {void run(WorldEconomy d,ServerPlayer p);}
 private static int run(CommandContext<CommandSourceStack> c,Operation op) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
  var p=c.getSource().getPlayerOrException();var d=WorldEconomy.get(p.server);
  if(d.mode()==WorldEconomy.Mode.UNSET){c.getSource().sendFailure(Component.literal("Сначала выберите режим мира."));return 0;}
  op.run(d,p);c.getSource().sendSuccess(()->Component.literal("[ET TEST] "+p.getScoreboardName()+" | Баланс: "+d.balance(p.getUUID())+" | Лицензия: "+d.license(p.getUUID())+" | Сеть: "+d.tier(p.getUUID())+" | FE: "+d.totalEnergy(p.getUUID())),true);return 1;
 }
 public static LiteralArgumentBuilder<CommandSourceStack> tree(){
  return Commands.literal("test").requires(s->s.hasPermission(2))
   .then(Commands.literal("status").executes(c->run(c,(d,p)->{})))
   .then(Commands.literal("money").then(Commands.argument("amount",LongArgumentType.longArg(0,1000000000000L)).executes(c->run(c,(d,p)->d.testBalance(p.getUUID(),LongArgumentType.getLong(c,"amount"))))))
   .then(Commands.literal("license").then(Commands.argument("level",IntegerArgumentType.integer(0,5)).executes(c->run(c,(d,p)->d.testLicense(p.getUUID(),IntegerArgumentType.getInteger(c,"level"))))))
   .then(Commands.literal("grid").then(Commands.argument("level",IntegerArgumentType.integer(1,5)).executes(c->run(c,(d,p)->d.testTier(p.getUUID(),IntegerArgumentType.getInteger(c,"level"))))))
   .then(Commands.literal("energy").then(Commands.argument("amount",LongArgumentType.longArg(0,1000000000000000L)).executes(c->run(c,(d,p)->d.testEnergy(p.getUUID(),LongArgumentType.getLong(c,"amount"))))))
   .then(Commands.literal("merchants_reset").executes(c->run(c,(d,p)->d.testMerchants(p.getUUID()))))
   .then(Commands.literal("debt_clear").executes(c->run(c,(d,p)->d.testDebt(p.getUUID()))))
   .then(Commands.literal("contracts_reset").executes(c->run(c,(d,p)->d.testContracts(p.getUUID()))))
   .then(Commands.literal("research_all").executes(c->run(c,(d,p)->d.testTechnology(p.getUUID(),true))))
   .then(Commands.literal("research_reset").executes(c->run(c,(d,p)->d.testTechnology(p.getUUID(),false))))
   .then(Commands.literal("endgame").executes(c->run(c,(d,p)->{var u=p.getUUID();d.testBalance(u,10000000);d.testLicense(u,5);d.testTier(u,5);d.testEnergy(u,100000000000L);d.testDebt(u);d.testTechnology(u,true);})))
   .then(Commands.literal("starter").executes(c->run(c,(d,p)->{var u=p.getUUID();d.testBalance(u,Economy.STARTING_BALANCE);d.testLicense(u,0);d.testTier(u,1);d.testEnergy(u,0);d.testDebt(u);d.testTechnology(u,false);d.testContracts(u);d.testMerchants(u);})));
 }
}
