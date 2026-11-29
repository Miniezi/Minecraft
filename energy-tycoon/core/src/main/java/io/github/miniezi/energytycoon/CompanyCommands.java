package io.github.miniezi.energytycoon;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
public final class CompanyCommands {
 private CompanyCommands(){}
 public static LiteralArgumentBuilder<CommandSourceStack> tree(){
  return Commands.literal("firm")
   .then(Commands.literal("name").then(Commands.argument("name",StringArgumentType.greedyString()).executes(c->{
    var p=c.getSource().getPlayerOrException();var d=WorldEconomy.get(p.server);
    if(d.mode()==WorldEconomy.Mode.COOPERATIVE&&!p.hasPermissions(2))return 0;
    return d.rename(p.getUUID(),StringArgumentType.getString(c,"name"))?1:0;
   })))
   .then(Commands.literal("stats").executes(c->{
    var p=c.getSource().getPlayerOrException();var d=WorldEconomy.get(p.server);var u=p.getUUID();
    if(d.mode()==WorldEconomy.Mode.UNSET)return 0;
    c.getSource().sendSuccess(()->Component.literal(d.companyName(u)+" | Поступления: "+d.income(u)+" | Списания: "+d.expenses(u)+" | Чистый поток: "+d.net(u)),false);return 1;
   }))
   .then(Commands.literal("ranking").executes(c->{
    var d=WorldEconomy.get(c.getSource().getServer());if(d.mode()==WorldEconomy.Mode.UNSET)return 0;
    int i=0;for(var r:d.ranking()){if(++i>10)break;final int n=i;c.getSource().sendSuccess(()->Component.literal(n+". "+r.name()+" | "+r.balance()+" монет | "+r.energy()+" FE"),false);}return 1;
   }))
   .then(Commands.literal("invite").then(Commands.argument("player",EntityArgument.player()).executes(c->{
    var p=c.getSource().getPlayerOrException();var target=EntityArgument.getPlayer(c,"player");var d=WorldEconomy.get(p.server);
    if(!d.invite(p.getUUID(),target.getUUID(),p.server.overworld().getGameTime()))return 0;
    target.sendSystemMessage(Component.literal("Приглашение в альянс от "+p.getScoreboardName()+". /etcore firm accept "+p.getScoreboardName()));return 1;
   })))
   .then(Commands.literal("accept").then(Commands.argument("player",EntityArgument.player()).executes(c->{
    var p=c.getSource().getPlayerOrException();var target=EntityArgument.getPlayer(c,"player");var d=WorldEconomy.get(p.server);
    return d.accept(target.getUUID(),p.getUUID(),p.server.overworld().getGameTime())?1:0;
   })))
   .then(Commands.literal("revoke").then(Commands.argument("player",EntityArgument.player()).executes(c->{
    var p=c.getSource().getPlayerOrException();return WorldEconomy.get(p.server).revoke(p.getUUID(),EntityArgument.getPlayer(c,"player").getUUID())?1:0;
   })));
 }
}
