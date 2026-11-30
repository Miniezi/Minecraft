package io.github.miniezi.energytycoon;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.arguments.LongArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
public final class BusinessCommands {
 private BusinessCommands(){}
 @FunctionalInterface interface Operation {boolean apply(WorldEconomy d,java.util.UUID id);}
 private static int run(CommandSourceStack s,Operation op)throws com.mojang.brigadier.exceptions.CommandSyntaxException{
  var id=s.getPlayerOrException().getUUID();var d=WorldEconomy.get(s.getServer());
  if(d.mode()==WorldEconomy.Mode.UNSET||!op.apply(d,id)){s.sendFailure(Component.literal("Условия не выполнены."));return 0;}
  s.sendSuccess(()->Component.literal("Готово. Баланс: "+d.balance(id)),false);return 1;
 }
 public static LiteralArgumentBuilder<CommandSourceStack> tree(){
  return Commands.literal("business")
   .then(Commands.literal("status").executes(c->{
    var s=c.getSource();var id=s.getPlayerOrException().getUUID();var d=WorldEconomy.get(s.getServer());
    if(d.mode()==WorldEconomy.Mode.UNSET)return 0;
    s.sendSuccess(()->Component.literal("Лицензия: "+Progression.stage(d.license(id)).name()+" | Баланс: "+d.balance(id)+" | Долг: "+d.debt(id)+" | FE: "+d.totalEnergy(id)+" | Контракт: "+d.contractIndex(id)+" / 5"),false);return 1;
   }))
   .then(Commands.literal("license").executes(c->run(c.getSource(),WorldEconomy::unlock)))
   .then(Commands.literal("claim").executes(c->run(c.getSource(),WorldEconomy::claimContract)))
   .then(Commands.literal("borrow").then(Commands.argument("amount",LongArgumentType.longArg(1)).executes(c->run(c.getSource(),(d,id)->d.borrow(id,LongArgumentType.getLong(c,"amount"))))))
   .then(Commands.literal("repay").then(Commands.argument("amount",LongArgumentType.longArg(1)).executes(c->run(c.getSource(),(d,id)->d.repay(id,LongArgumentType.getLong(c,"amount"))))));
 }
}
