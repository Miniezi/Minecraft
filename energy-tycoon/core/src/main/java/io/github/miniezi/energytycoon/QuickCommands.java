package io.github.miniezi.energytycoon;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
public final class QuickCommands {
 private QuickCommands(){}
 public static void register(CommandDispatcher<CommandSourceStack> d){
  var root=d.getRoot().getChild("etcore");
  d.register(Commands.literal("island").executes(c->{
   var p=c.getSource().getPlayerOrException();var data=WorldEconomy.get(p.server);
   if(!data.skyblockEnabled()||data.island(p.getUUID())<0||!IslandBootstrap.join(p)){c.getSource().sendFailure(Component.literal("Остров недоступен."));return 0;}return 1;
  }));
  d.register(Commands.literal("hub").executes(c->TradeHub.visit(c.getSource().getPlayerOrException())?1:0));
  for(String name:new String[]{"balance","company","business","firm","trade"}){
   if(d.getRoot().getChild(name)!=null)continue;
   var target=root.getChild(name);if(target==null)continue;
   var alias=Commands.literal(name).redirect(target);
   if(target.getCommand()!=null)alias.executes(target.getCommand());
   d.register(alias);
  }
  d.register(Commands.literal("shop").executes(c->TradeHub.visit(c.getSource().getPlayerOrException())?1:0));
  d.register(Commands.literal("ethelp").executes(c->{c.getSource().sendSuccess(()->Component.literal("/island — домой | /hub, /shop — торговый хаб | /balance — баланс | /company — компания | /firm, /trade, /business — управление"),false);return 1;}));
 }
}
