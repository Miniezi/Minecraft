package io.github.miniezi.energytycoon;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
public final class CompanyBlock extends Block {
 public CompanyBlock(Properties p){super(p);}
 @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos pos,Player p,BlockHitResult h){
  if(p instanceof ServerPlayer sp && WorldEconomy.get(sp.server).mode()!=WorldEconomy.Mode.UNSET)
   sp.openMenu(new SimpleMenuProvider((id,inv,user)->new CompanyMenu(id,inv,pos),Component.literal("Управление компанией")));
  return InteractionResult.sidedSuccess(l.isClientSide);
 }
}
