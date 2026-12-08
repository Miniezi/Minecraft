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
   .then(Commands.literal("sell").then(Commands.argument("player",EntityArgument.player()).then(Commands.argument("item",com.mojang.brigadier.arguments.StringArgumentType.word()).then(Commands.argument("count",com.mojang.brigadier.arguments.IntegerArgumentType.integer(1,64)).then(Commands.argument("price",LongArgumentType.longArg(1,1000000000L)).executes(c->{
    var p=c.getSource().getPlayerOrException();var q=EntityArgument.getPlayer(c,"player");var d=WorldEconomy.get(p.server);
    String id=com.mojang.brigadier.arguments.StringArgumentType.getString(c,"item");
    var loc=net.minecraft.resources.ResourceLocation.tryParse(id);
    if(loc==null||net.minecraft.core.registries.BuiltInRegistries.ITEM.get(loc)==net.minecraft.world.item.Items.AIR)return 0;
    int count=com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c,"count");long price=LongArgumentType.getLong(c,"price");
    if(!d.listResource(p.getUUID(),q.getUUID(),loc.toString(),count,price,p.server.overworld().getGameTime()))return 0;
    q.sendSystemMessage(Component.literal("Продажа: "+count+" "+loc+" за "+price+". /etcore trade buy "+p.getScoreboardName()+" "+loc+" "+count+" "+price));return 1;
   }))))))
   .then(Commands.literal("buy").then(Commands.argument("player",EntityArgument.player()).then(Commands.argument("item",com.mojang.brigadier.arguments.StringArgumentType.word()).then(Commands.argument("count",com.mojang.brigadier.arguments.IntegerArgumentType.integer(1,64)).then(Commands.argument("price",LongArgumentType.longArg(1,1000000000L)).executes(c->{
    var buyer=c.getSource().getPlayerOrException();var seller=EntityArgument.getPlayer(c,"player");var d=WorldEconomy.get(buyer.server);
    var offer=d.resourceOffer(seller.getUUID(),buyer.getUUID(),buyer.server.overworld().getGameTime());
    if(!offer.contains("item")||!offer.getString("item").equals(com.mojang.brigadier.arguments.StringArgumentType.getString(c,"item"))||offer.getInt("count")!=com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c,"count")||offer.getLong("price")!=LongArgumentType.getLong(c,"price"))return 0;
    if(!ResourceTrade.execute(seller,buyer,offer.getString("item"),offer.getInt("count"),offer.getLong("price")))return 0;
    d.removeResourceOffer(seller.getUUID(),buyer.getUUID());return 1;
   }))))))
   .then(Commands.literal("withdraw").then(Commands.argument("player",EntityArgument.player()).executes(c->{
    var p=c.getSource().getPlayerOrException();return WorldEconomy.get(p.server).removeResourceOffer(p.getUUID(),EntityArgument.getPlayer(c,"player").getUUID())?1:0;
   })))
   .then(Commands.literal("history").executes(c->{
    var p=c.getSource().getPlayerOrException();var d=WorldEconomy.get(p.server);if(d.mode()==WorldEconomy.Mode.UNSET)return 0;
    for(int i=6;i>=0;i--){final int ago=i;c.getSource().sendSuccess(()->Component.literal("День "+(d.day()-ago)+": +"+d.daily(p.getUUID(),ago,true)+" / -"+d.daily(p.getUUID(),ago,false)),false);}return 1;
   }));
 }
}
