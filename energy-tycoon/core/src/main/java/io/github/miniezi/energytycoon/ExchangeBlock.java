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
public final class ExchangeBlock extends Block {
 public ExchangeBlock(Properties p){super(p);}
 @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos pos,Player p,BlockHitResult h){
  if(p instanceof ServerPlayer sp){
   if(WorldEconomy.get(sp.server).mode()==WorldEconomy.Mode.FREE_MARKET)sp.openMenu(new SimpleMenuProvider((id,inv,user)->new ExchangeMenu(id,inv,pos),Component.literal("Биржа предприятий")));
   else sp.sendSystemMessage(Component.literal("Биржа доступна в режиме свободного рынка."));
  }return InteractionResult.sidedSuccess(l.isClientSide);
 }
 @Override protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack,BlockState s,Level l,BlockPos pos,Player p,net.minecraft.world.InteractionHand hand,BlockHitResult hit){
  return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
 }
}
