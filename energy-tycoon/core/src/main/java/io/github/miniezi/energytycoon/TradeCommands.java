package io.github.miniezi.energytycoon;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.arguments.LongArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
public final class TradeCommands {
 private TradeCommands(){}
 public static LiteralArgumentBuilder<CommandSourceStack> tree(){
  return Commands.literal("trade")
   .then(Commands.literal("offer").then(Commands.argument("player",EntityArgument.player()).then(Commands.argument("amount",LongArgumentType.longArg(1,1000000000L)).executes(c->{
    var p=c.getSource().getPlayerOrException();var q=EntityArgument.getPlayer(c,"player");var d=WorldEconomy.get(p.server);long amount=LongArgumentType.getLong(c,"amount");
    if(!d.offerPayment(p.getUUID(),q.getUUID(),amount,p.server.overworld().getGameTime()))return 0;
    q.sendSystemMessage(Component.literal("Предложение платежа "+amount+" от "+p.getScoreboardName()+". /etcore trade accept "+p.getScoreboardName()));return 1;
   }))))
   .then(Commands.literal("accept").then(Commands.argument("player",EntityArgument.player()).executes(c->{
    var p=c.getSource().getPlayerOrException();var q=EntityArgument.getPlayer(c,"player");return WorldEconomy.get(p.server).acceptPayment(q.getUUID(),p.getUUID(),p.server.overworld().getGameTime())?1:0;
   })))
   .then(Commands.literal("cancel").then(Commands.argument("player",EntityArgument.player()).executes(c->{
    var p=c.getSource().getPlayerOrException();return WorldEconomy.get(p.server).cancelPayment(p.getUUID(),EntityArgument.getPlayer(c,"player").getUUID())?1:0;
   })))
   .then(Commands.literal("history").executes(c->{
    var p=c.getSource().getPlayerOrException();var d=WorldEconomy.get(p.server);if(d.mode()==WorldEconomy.Mode.UNSET)return 0;
    for(int i=6;i>=0;i--){final int ago=i;c.getSource().sendSuccess(()->Component.literal("День "+(d.day()-ago)+": +"+d.daily(p.getUUID(),ago,true)+" / -"+d.daily(p.getUUID(),ago,false)),false);}return 1;
   }));
 }
}
