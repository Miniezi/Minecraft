package io.github.miniezi.energytycoon;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class CompanyScreen extends AbstractContainerScreen<CompanyMenu>{
 public CompanyScreen(CompanyMenu m,Inventory i,Component t){super(m,i,t);imageWidth=300;imageHeight=286;}
 @Override protected void init(){
  super.init();String[] labels={"Следующая лицензия","Улучшить сеть","Получить награду","Взять максимальный кредит","Погасить доступную сумму","Получить награду за квест"};
  for(int i=0;i<labels.length;i++){final int a=i;addRenderableWidget(Button.builder(Component.literal(labels[i]),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,a);}).bounds(leftPos+12,topPos+134+i*23,276,20).build());}
 }
 @Override protected void renderBg(GuiGraphics g,float t,int x,int y){g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff20252b);}
 @Override protected void renderLabels(GuiGraphics g,int x,int y){
  g.drawString(font,title,12,8,0xffffff);
  String[] rows={"Баланс: "+menu.value(0),"Долг: "+menu.value(1),"Продано FE: "+menu.value(2),"Лицензия: "+menu.value(3),"Сеть: уровень "+menu.value(4),"Контракт FE: "+menu.value(5),"Квесты: "+menu.value(6)+" / "+Milestones.QUESTS.size(),"Поступления: "+menu.value(8),"Списания: "+menu.value(9)};
  for(int i=0;i<rows.length;i++)g.drawString(font,rows[i],12,22+12*i,0xffe6be75);
 }
}
