package io.github.miniezi.energytycoon;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.GameRules;
public final class IslandCommands {
 private IslandCommands(){}
 public static LiteralArgumentBuilder<CommandSourceStack> tree(){
  return Commands.literal("island").then(Commands.literal("home").executes(c->{
   var s=c.getSource();var p=s.getPlayerOrException();var server=s.getServer();
   var d=WorldEconomy.get(server);var level=server.overworld();
   if(d.mode()==WorldEconomy.Mode.UNSET){s.sendFailure(Component.literal("Выберите режим мира."));return 0;}
   int i=d.island(p.getUUID());
   if(i<0){s.sendFailure(Component.literal("Администратор должен создать остров."));return 0;}
   var center=IslandLayout.center(i);p.teleportTo(level,center.x()+0.5,IslandLayout.Y+1,center.z()+0.5,p.getYRot(),p.getXRot());return 1;
  })).then(Commands.literal("create").requires(s->s.hasPermission(2)).then(Commands.argument("player",net.minecraft.commands.arguments.EntityArgument.player()).executes(c->{
   var s=c.getSource();var p=net.minecraft.commands.arguments.EntityArgument.getPlayer(c,"player");var server=s.getServer();var level=server.overworld();
   var d=WorldEconomy.get(server);if(d.mode()==WorldEconomy.Mode.UNSET||d.island(p.getUUID())>=0)return 0;
   return IslandBootstrap.join(p)?1:0;
  })));
 }
}
