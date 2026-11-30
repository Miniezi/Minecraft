package io.github.miniezi.energytycoon.mixin;
import io.github.miniezi.energytycoon.WorldEconomy;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(CraftingMenu.class)
public abstract class CraftingMenuMixin {
 @Inject(method="slotChangedCraftingGrid",at=@At("TAIL"))
 private static void energyTycoon$research(AbstractContainerMenu menu,Level level,Player player,CraftingContainer input,ResultContainer result,net.minecraft.world.item.crafting.RecipeHolder<net.minecraft.world.item.crafting.CraftingRecipe> recipe,CallbackInfo ci){
  if(!(player instanceof ServerPlayer sp)||sp.isCreative())return;
  var stack=result.getItem(0);if(stack.isEmpty())return;
  var d=WorldEconomy.get(sp.server);
  String id=BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
  if(!d.technologyAllowed(sp.getUUID(),id)){
   result.setItem(0,net.minecraft.world.item.ItemStack.EMPTY);
   menu.setRemoteSlot(0,net.minecraft.world.item.ItemStack.EMPTY);
   sp.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket(menu.containerId,menu.incrementStateId(),0,net.minecraft.world.item.ItemStack.EMPTY));
  }
 }
}
