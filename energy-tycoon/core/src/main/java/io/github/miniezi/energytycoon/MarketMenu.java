package io.github.miniezi.energytycoon;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public final class MarketMenu extends AbstractContainerMenu {
    private final BlockPos pos;
    private final int[] accountWords=new int[6];
    public long displayedBalance(){long v=0;for(int i=0;i<4;i++)v|=(long)accountWords[i]<<(16*i);return v;}
    public int technologyMask(){return accountWords[5];}
    public int displayedLicense(){return accountWords[4];}
    private int accountWord(Inventory inv,int index){
        if(!(inv.player instanceof ServerPlayer sp))return accountWords[index];
        var d=WorldEconomy.get(sp.server);
        if(d.mode()==WorldEconomy.Mode.UNSET)return 0;
        if(index==5)return d.skyblockEnabled()?d.technologyMask(sp.getUUID()):65535;
        return index==4?d.license(sp.getUUID()):(int)(d.balance(sp.getUUID())>>>(index*16))&65535;
    }
    private final List<MarketCatalog.Offer> offers;
    public MarketMenu(int id, Inventory inv) { this(id,inv,null); }
    public MarketMenu(int id, Inventory inv, BlockPos pos) {
        super(MarketRegistry.MENU.get(),id);
        this.pos=pos;
        this.offers=MarketCatalog.offers();
        for(int i=0;i<accountWords.length;i++){
            final int n=i;
            addDataSlot(new net.minecraft.world.inventory.DataSlot(){
                public int get(){return accountWord(inv,n);}
                public void set(int v){accountWords[n]=v&65535;}
            });
        }
    }
    public List<MarketCatalog.Offer> offers() { return offers; }
    @Override public boolean stillValid(Player player) {
        return pos==null ? player.level().isClientSide : player.level().getBlockState(pos).is(MarketRegistry.BLOCK.get()) && player.distanceToSqr(pos.getX()+0.5,pos.getY()+0.5,pos.getZ()+0.5)<=64;
    }
    @Override public ItemStack quickMoveStack(Player player,int index) { return ItemStack.EMPTY; }
    @Override public boolean clickMenuButton(Player player,int button) {
        if (!(player instanceof ServerPlayer sp) || !stillValid(player) || button<0) return false;
        int index=button/3;
        int amount=switch(button%3) { case 0 -> 1; case 1 -> 16; default -> 64; };
        if(index>=offers.size()) return false;
        var offer=offers.get(index);
        var data=WorldEconomy.get(sp.server);
        if(data.mode()==WorldEconomy.Mode.UNSET) return false;
        if(data.license(sp.getUUID())<Equipment.required(offer.id())){sp.sendSystemMessage(Component.literal("Нужна лицензия уровня "+Equipment.required(offer.id())));return false;}
        if(!data.technologyAllowed(sp.getUUID(),offer.id())){sp.sendSystemMessage(Component.literal("Сначала изучите технологию в исследовательском центре."));return false;}
        long cost=Economy.cost(offer.price(),amount);
        // Deliver only if there is sufficient room in the normal inventory.
        int room=0;
        var sample=new ItemStack(offer.item());
        for(var stack:sp.getInventory().items) {
            if(stack.isEmpty()) room+=sample.getMaxStackSize();
            else if(ItemStack.isSameItemSameComponents(stack,sample)) room+=Math.max(0,stack.getMaxStackSize()-stack.getCount());
        }
        if(room<amount || !data.debit(sp.getUUID(),cost)) {
            sp.sendSystemMessage(Component.literal("Недостаточно денег или места."));
            return false;
        }
        int remaining=amount;
        while(remaining>0) {
            int n=Math.min(remaining,sample.getMaxStackSize());
            var stack=new ItemStack(offer.item(),n);
            sp.getInventory().add(stack);
            if(!stack.isEmpty()) data.credit(sp.getUUID(),Economy.cost(offer.price(),stack.getCount()));
            remaining-=n;
        }
        sp.inventoryMenu.broadcastChanges();
        sp.sendSystemMessage(Component.literal("Баланс: "+data.balance(sp.getUUID())));
        return true;
    }
}
