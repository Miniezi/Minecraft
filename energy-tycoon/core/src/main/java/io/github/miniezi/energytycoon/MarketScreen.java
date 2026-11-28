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
    public MarketScreen(MarketMenu menu,Inventory inventory,Component title) { super(menu,inventory,title); imageWidth=270;imageHeight=200; }
    private List<Integer> filtered() {
        var result=new ArrayList<Integer>();
        String q=search==null?"":search.getValue().toLowerCase(Locale.ROOT);
        for(int i=0;i<menu.offers().size();i++) {
            var o=menu.offers().get(i);
            if(o.id().contains(q)||o.item().getDescription().getString().toLowerCase(Locale.ROOT).contains(q)) result.add(i);
        }
        return result;
    }
    @Override protected void init() {
        super.init();
        search=new EditBox(font,leftPos+8,topPos+22,254,18,Component.literal("Поиск"));
        addRenderableWidget(search);
        search.setResponder(q->{page=0; rebuild();});
        rebuild();
    }
    private final List<Button> rows=new ArrayList<>();
    private void rebuild() {
        rows.forEach(this::removeWidget); rows.clear();
        var indices=filtered();
        int max=Math.max(0,(indices.size()-1)/6); page=Math.min(page,max);
        for(int row=0;row<6 && page*6+row<indices.size();row++) {
            int i=indices.get(page*6+row);
            var o=menu.offers().get(i);
            int y=topPos+45+row*20;
            for(int j=0;j<3;j++) {
                int action=i*3+j;
                String label=new String[]{"1","16","64"}[j];
                rows.add(addRenderableWidget(Button.builder(Component.literal(label),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,action);}).bounds(leftPos+164+j*33,y,32,18).build()));
            }
        }
        rows.add(addRenderableWidget(Button.builder(Component.literal("<"),b->{page=Math.max(0,page-1);rebuild();}).bounds(leftPos+8,topPos+174,40,18).build()));
        rows.add(addRenderableWidget(Button.builder(Component.literal(">"),b->{page=Math.min(max,page+1);rebuild();}).bounds(leftPos+222,topPos+174,40,18).build()));
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int x,int y) { g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff20252b); }
    @Override protected void renderLabels(GuiGraphics g,int x,int y) {
        g.drawString(font,title,8,7,0xffffff);
        var indices=filtered();
        for(int row=0;row<6&&page*6+row<indices.size();row++) {
            var o=menu.offers().get(indices.get(page*6+row));
            int yy=45+row*20;
            g.renderItem(new net.minecraft.world.item.ItemStack(o.item()),8,yy);
            String name=font.plainSubstrByWidth(o.item().getDescription().getString(),95);
            g.drawString(font,name,28,yy+1,0xffffff);
            g.drawString(font,o.price()+" / шт.",28,yy+10,0xffd080);
        }
        g.drawString(font,(page+1)+" / "+Math.max(1,(indices.size()+5)/6),105,180,0xffffff);
    }
    @Override public void render(GuiGraphics g,int x,int y,float partial) { super.render(g,x,y,partial); }
    @Override public boolean keyPressed(int key,int scan,int mods) {
        if(search!=null&&search.isFocused()&&key!=256) { search.keyPressed(key,scan,mods); return true; }
        return super.keyPressed(key,scan,mods);
    }
}
