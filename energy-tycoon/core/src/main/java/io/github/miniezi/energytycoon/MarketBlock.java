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

public final class MarketBlock extends Block {
    public MarketBlock(Properties properties) { super(properties); }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer serverPlayer) {
            if (WorldEconomy.get(serverPlayer.server).mode() == WorldEconomy.Mode.UNSET) {
                player.sendSystemMessage(Component.literal("Сначала выберите режим мира."));
            } else {
                serverPlayer.openMenu(new SimpleMenuProvider((id,inv,p) -> new MarketMenu(id,inv,pos),Component.literal("Energy Market")));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
