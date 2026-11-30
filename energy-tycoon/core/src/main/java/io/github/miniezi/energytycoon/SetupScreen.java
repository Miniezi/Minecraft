package io.github.miniezi.energytycoon;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class SetupScreen extends AbstractContainerScreen<SetupMenu>{
 public SetupScreen(SetupMenu m,Inventory i,Component t){super(m,i,t);imageWidth=300;imageHeight=180;}
 @Override protected void init(){
  super.init();
  String[] names={"Совместная компания","Конкуренция","Свободный рынок"};
  for(int i=0;i<3;i++){final int mode=i;addRenderableWidget(Button.builder(Component.literal(names[i]),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,mode);}).bounds(leftPos+16,topPos+30+i*40,268,22).build());}
 }
 @Override protected void renderBg(GuiGraphics g,float t,int x,int y){g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff20252b);}
 @Override protected void renderLabels(GuiGraphics g,int x,int y){g.drawString(font,title,16,10,0xffffff);g.drawString(font,"Выбор сохраняется на весь мир",16,158,0xffe6be75);}
}
