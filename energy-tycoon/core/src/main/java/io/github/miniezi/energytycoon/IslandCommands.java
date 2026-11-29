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
   // Admin-only, explicit command. Refuse an occupied starter area.
   int candidate=d.nextIslandIndex();var center=IslandLayout.center(candidate);
   for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++)for(int y=0;y<=3;y++)
    if(!level.getBlockState(new BlockPos(center.x()+x,IslandLayout.Y+y,center.z()+z)).isAir()){s.sendFailure(Component.literal("Площадка занята. Используйте пустой мир."));return 0;}
   d.reserveIsland(p.getUUID());
   for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++)level.setBlockAndUpdate(new BlockPos(center.x()+x,IslandLayout.Y,center.z()+z),Blocks.STONE_BRICKS.defaultBlockState());
   level.setBlockAndUpdate(new BlockPos(center.x()-3,IslandLayout.Y+1,center.z()),MarketRegistry.BLOCK.get().defaultBlockState());
   level.setBlockAndUpdate(new BlockPos(center.x()+3,IslandLayout.Y+1,center.z()),IndustryRegistry.GRID.get().defaultBlockState());
   if(level.getBlockEntity(new BlockPos(center.x()+3,IslandLayout.Y+1,center.z())) instanceof IndustryEntity be)be.claim(p.getUUID());
   p.teleportTo(level,center.x()+0.5,IslandLayout.Y+1,center.z()+0.5,p.getYRot(),p.getXRot());
   return 1;
  })));
 }
}
