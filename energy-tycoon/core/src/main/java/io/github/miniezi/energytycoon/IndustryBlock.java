package io.github.miniezi.energytycoon;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
public final class IndustryBlock extends BaseEntityBlock {
 public static final MapCodec<IndustryBlock> CODEC=simpleCodec(IndustryBlock::new);
 public IndustryBlock(Properties p){super(p);}
 @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
 @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new IndustryEntity(p,s);}
 @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
 @Override public void setPlacedBy(Level l,BlockPos p,BlockState s,LivingEntity placer,ItemStack stack){
  super.setPlacedBy(l,p,s,placer,stack);
  if(!l.isClientSide && placer instanceof Player player && l.getBlockEntity(p) instanceof IndustryEntity be) be.claim(player.getUUID());
 }
 @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player player,BlockHitResult hit){
  if(!l.isClientSide && l.getBlockEntity(p) instanceof IndustryEntity be){
   if(be.permitted(player.getUUID()))player.openMenu(new net.minecraft.world.SimpleMenuProvider((id,inv,user)->new IndustryMenu(id,inv,p,be),s.getBlock().getName()));
   else player.sendSystemMessage(Component.literal("Терминал недоступен."));
  }
  return InteractionResult.sidedSuccess(l.isClientSide);
 }
 @Override protected net.minecraft.world.ItemInteractionResult useItemOn(ItemStack stack,BlockState s,Level l,BlockPos p,Player player,net.minecraft.world.InteractionHand hand,BlockHitResult hit){
  if(s.is(IndustryRegistry.IMPORT.get()) && l.getBlockEntity(p) instanceof IndustryEntity be){
   if(!l.isClientSide) player.sendSystemMessage(Component.literal(be.configure(player.getUUID(),stack)));
   return net.minecraft.world.ItemInteractionResult.sidedSuccess(l.isClientSide);
  }
  return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
 }
}
