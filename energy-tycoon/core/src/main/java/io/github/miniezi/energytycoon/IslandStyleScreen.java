package io.github.miniezi.energytycoon;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class IslandStyleScreen extends AbstractContainerScreen<IslandStyleMenu>{
 private int selected=0;
 private final java.util.List<Button> buttons=new java.util.ArrayList<>();
 public IslandStyleScreen(IslandStyleMenu m,Inventory i,Component t){super(m,i,t);imageWidth=316;imageHeight=244;}
 @Override protected void init(){
  super.init();buttons.clear();
  for(int n=0;n<IslandStyle.values().length;n++){final int k=n;
   buttons.add(addRenderableWidget(Button.builder(Component.literal(IslandStyle.values()[n].title),b->selected=k).bounds(leftPos+12,topPos+31+n*31,140,25).build()));
  }
  addRenderableWidget(Button.builder(Component.literal("Создать остров"),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,selected);}).bounds(leftPos+12,topPos+210,292,22).build());
 }
 @Override public void render(GuiGraphics g,int x,int y,float t){for(int n=0;n<buttons.size();n++)buttons.get(n).active=n!=selected;super.render(g,x,y,t);}
 @Override protected void renderBg(GuiGraphics g,float t,int x,int y){g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff161d24);g.fill(leftPos,topPos,leftPos+imageWidth,topPos+3,0xff69b7e5);}
 private boolean path(int x,int z){
  if(x==0&&z==0)return true;
  return switch(IslandStyle.values()[selected]){
   case CLASSIC->Math.abs(x)<=1&&Math.abs(z)<=1;
   case INDUSTRIAL->(x==0&&Math.abs(z)<=2)||(z==0&&Math.abs(x)<=2);
   case ROCKY->(Math.abs(x)==5&&Math.abs(z)<=1)||(Math.abs(x)==4&&z==-1);
   case FARM->(z==-4&&Math.abs(x)<=2)||(x==0&&z>=-3&&z<=-1);
  };
 }
 @Override protected void renderLabels(GuiGraphics g,int x,int y){
  g.drawString(font,"Выберите стартовый остров",12,10,0xffe6edf3);
  g.fill(160,28,304,184,0xff26323d);
  for(int z=-7;z<=7;z++)for(int xx=-7;xx<=7;xx++)if(xx*xx+z*z<=56){
   int color=path(xx,z)?0xff939da5:0xff638e43;
   if(xx>=2&&xx<=3&&z>=-3&&z<=-2)color=0xff4c9ac5;
   if(xx==-3&&z==-2)color=0xff315f3b;
   if(xx==4&&z==1)color=0xff5d6167;
   int px=232+xx*8,py=100+z*8;g.fill(px,py,px+7,py+7,color);
  }
  g.drawWordWrap(font,Component.literal(IslandStyle.values()[selected].description),12,165,140,0xffa6b8c5);
  g.drawString(font,"Равные стартовые условия",12,194,0xff79d4a3);
 }
}
