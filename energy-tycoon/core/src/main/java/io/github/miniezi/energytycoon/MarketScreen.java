package io.github.miniezi.energytycoon;

import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class MarketScreen extends AbstractContainerScreen<MarketMenu> {
    private EditBox search;
    private int page;
    private MarketCategory category=MarketCategory.START;
    private final java.util.Map<Button,String> purchaseButtons=new java.util.HashMap<>();
    public MarketScreen(MarketMenu menu,Inventory inventory,Component title) { super(menu,inventory,title); imageWidth=300;imageHeight=248; }
    private List<Integer> filtered() {
        var result=new ArrayList<Integer>();
        String q=search==null?"":search.getValue().toLowerCase(Locale.ROOT);
        for(int i=0;i<menu.offers().size();i++) {
            var o=menu.offers().get(i);
            if(category.includes(o.id())&&(o.id().contains(q)||o.item().getDescription().getString().toLowerCase(Locale.ROOT).contains(q))) result.add(i);
        }
        return result;
    }
    @Override protected void init() {
        super.init();
        rows.clear();purchaseButtons.clear();
        search=new EditBox(font,leftPos+8,topPos+22,284,18,Component.literal("Поиск"));
        addRenderableWidget(search);
        search.setResponder(q->{page=0; rebuild();});
        addRenderableWidget(Button.builder(Component.literal(category.label),b->{category=MarketCategory.values()[(category.ordinal()+1)%MarketCategory.values().length];b.setMessage(Component.literal(category.label));page=0;rebuild();}).bounds(leftPos+8,topPos+43,130,20).build());
        rebuild();
    }
    private final List<Button> rows=new ArrayList<>();
    private void rebuild() {
        rows.forEach(this::removeWidget); rows.clear();purchaseButtons.clear();
        var indices=filtered();
        int max=Math.max(0,(indices.size()-1)/6); page=Math.min(page,max);
        for(int row=0;row<6 && page*6+row<indices.size();row++) {
            int i=indices.get(page*6+row);
            var o=menu.offers().get(i);
            int y=topPos+69+row*22;
            for(int j=0;j<3;j++) {
                int action=i*3+j;
                String label=new String[]{"1","16","64"}[j];
                var button=addRenderableWidget(Button.builder(Component.literal(label),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,action);}).bounds(leftPos+194+j*33,y,32,18).build());
                rows.add(button);purchaseButtons.put(button,o.id());
            }
        }
        rows.add(addRenderableWidget(Button.builder(Component.literal("<"),b->{page=Math.max(0,page-1);rebuild();}).bounds(leftPos+8,topPos+214,40,18).build()));
        rows.add(addRenderableWidget(Button.builder(Component.literal(">"),b->{page=Math.min(max,page+1);rebuild();}).bounds(leftPos+252,topPos+214,40,18).build()));
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int x,int y) { g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff161d24);g.fill(leftPos,topPos,leftPos+imageWidth,topPos+3,0xff69b7e5);for(int row=0;row<6;row++)g.fill(leftPos+5,topPos+67+row*22,leftPos+295,topPos+88+row*22,row%2==0?0xff26323d:0xff202a33); }
    @Override protected void renderLabels(GuiGraphics g,int x,int y) {
        g.drawString(font,"Промышленный рынок",8,7,0xffe6edf3);
        g.drawString(font,"Баланс: "+menu.displayedBalance(),145,49,0xffd080);
        var indices=filtered();
        for(int row=0;row<6&&page*6+row<indices.size();row++) {
            var o=menu.offers().get(indices.get(page*6+row));
            int yy=69+row*22;
            g.renderItem(new net.minecraft.world.item.ItemStack(o.item()),8,yy);
            String name=font.plainSubstrByWidth(o.item().getDescription().getString(),158);
            g.drawString(font,name,28,yy+1,0xffffff);
            g.drawString(font,Technology.allowed(menu.technologyMask(),o.id())?o.price()+" / шт. | L"+Equipment.required(o.id()):"Требуется исследование",28,yy+11,!Technology.allowed(menu.technologyMask(),o.id())||Equipment.required(o.id())>menu.displayedLicense()?0xffff7777:0xffffd080);
        }
        g.drawString(font,(page+1)+" / "+Math.max(1,(indices.size()+5)/6),125,220,0xffffff);
    }
    @Override public void render(GuiGraphics g,int x,int y,float partial) { purchaseButtons.forEach((b,required)->b.active=Equipment.required(required)<=menu.displayedLicense()&&Technology.allowed(menu.technologyMask(),required));super.render(g,x,y,partial); }
    @Override public boolean keyPressed(int key,int scan,int mods) {
        if(search!=null&&search.isFocused()&&key!=256) { search.keyPressed(key,scan,mods); return true; }
        return super.keyPressed(key,scan,mods);
    }
}
