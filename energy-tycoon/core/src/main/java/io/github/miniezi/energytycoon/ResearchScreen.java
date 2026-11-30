package io.github.miniezi.energytycoon;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class ResearchScreen extends AbstractContainerScreen<ResearchMenu>{
 private int selected=0;private Button study;
 private final java.util.List<Button> nodes=new java.util.ArrayList<>();
 public ResearchScreen(ResearchMenu m,Inventory i,Component t){super(m,i,t);imageWidth=316;imageHeight=304;}
 @Override protected void init(){
  super.init();nodes.clear();
  for(int n=0;n<Technology.NODES.size();n++){final int k=n;nodes.add(addRenderableWidget(Button.builder(Component.empty(),b->selected=k).bounds(leftPos+8,topPos+31+22*n,146,20).build()));}
  study=addRenderableWidget(Button.builder(Component.literal("Изучить"),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,selected);}).bounds(leftPos+164,topPos+272,144,22).build());
 }
 @Override public void render(GuiGraphics g,int x,int y,float t){
  for(int n=0;n<nodes.size();n++){String prefix=Technology.unlocked(menu.mask(),n)?"[+] ":"";nodes.get(n).setMessage(Component.literal(font.plainSubstrByWidth(prefix+Technology.NODES.get(n).name(),136)));nodes.get(n).active=n!=selected;}
  var tech=Technology.NODES.get(selected);
  study.active=menu.active()<0&&!Technology.unlocked(menu.mask(),selected)&&(menu.mask()&tech.prerequisites())==tech.prerequisites()&&menu.license()>=tech.license()&&menu.balance()>=tech.price();
  study.setMessage(Component.literal(Technology.unlocked(menu.mask(),selected)?"Изучено":menu.active()>=0?"Исследование идёт":"Начать"));
  super.render(g,x,y,t);
 }
 @Override protected void renderBg(GuiGraphics g,float t,int x,int y){
  g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff161d24);
  g.fill(leftPos,topPos,leftPos+imageWidth,topPos+3,0xff69b7e5);
  g.fill(leftPos+160,topPos+30,leftPos+310,topPos+265,0xff26323d);
 }
 @Override protected void renderLabels(GuiGraphics g,int x,int y){
  var tech=Technology.NODES.get(selected);
  g.drawString(font,"Центр исследований",8,10,0xffe6edf3);
  g.drawString(font,""+Integer.bitCount(menu.mask())+"/"+Technology.NODES.size(),280,10,0xff69b7e5);
  g.drawWordWrap(font,Component.literal(tech.name()),166,38,136,0xff69b7e5);
  g.drawWordWrap(font,Component.literal(tech.description()),166,65,136,0xffe6edf3);
  g.drawString(font,"Цена: "+tech.price(),166,105,0xffe6be75);
  g.drawString(font,"Лицензия: "+tech.license(),166,119,menu.license()>=tech.license()?0xff79d4a3:0xffdc9e72);
  g.drawString(font,"Необходимые технологии:",166,135,0xffa6b8c5);
  int yy=149;for(int n=0;n<Technology.NODES.size();n++)if((tech.prerequisites()&Technology.bit(n))!=0){g.drawString(font,font.plainSubstrByWidth(Technology.NODES.get(n).name(),136),166,yy,Technology.unlocked(menu.mask(),n)?0xff79d4a3:0xffdc9e72);yy+=13;}
  g.drawString(font,"Fe: "+Technology.IRON[selected]+" / Cu: "+Technology.COPPER[selected],166,181,0xffe6be75);
  g.drawString(font,"Баланс: "+menu.balance(),166,195,0xffe6be75);
  g.drawString(font,"Потребление FE: "+Technology.FE[selected],166,209,0xff69b7e5);
  g.drawString(font,"Время: "+Technology.SECONDS[selected]+" с",166,222,0xffa6b8c5);
  if(menu.active()>=0){g.drawString(font,"Осталось: "+menu.seconds()+" с",166,238,0xff79d4a3);g.drawString(font,"Нужно подать FE: "+menu.energyLeft(),166,251,0xff79d4a3);}
  g.drawString(font,"Один проект на компанию",8,260,0xffa6b8c5);
  if(menu.active()>=0)g.drawString(font,font.plainSubstrByWidth(Technology.NODES.get(menu.active()).name(),146),8,276,0xff69b7e5);
 }
}
