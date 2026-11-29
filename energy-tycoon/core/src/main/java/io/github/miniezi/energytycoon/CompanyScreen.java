package io.github.miniezi.energytycoon;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class CompanyScreen extends AbstractContainerScreen<CompanyMenu>{
 private int tab=0;
 private int plan=0;
 private final java.util.List<Button> actions=new java.util.ArrayList<>();
 public CompanyScreen(CompanyMenu m,Inventory i,Component t){super(m,i,t);imageWidth=300;imageHeight=244;}
 @Override protected void init(){
  super.init();actions.clear();
  addRenderableWidget(Button.builder(Component.literal("Главная / История / Гид"),b->{tab=(tab+1)%3;for(var a:actions)a.visible=tab==0;}).bounds(leftPos+164,topPos+4,124,18).build());
  String[] labels={"Лицензия","Улучшить сеть","Контракт","Взять кредит","Погасить долг","Награда квеста"};
  for(int i=0;i<labels.length;i++){final int a=i;actions.add(addRenderableWidget(Button.builder(Component.literal(labels[i]),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,a);}).bounds(leftPos+12+(i%2)*138,topPos+166+(i/2)*24,132,20).build()));actions.get(i).visible=tab==0;}
 }
 @Override public boolean keyPressed(int key,int scan,int mods){
  if(tab==2&&(key==262||key==263)){plan=Math.floorMod(plan+(key==262?1:-1),PowerGuide.PLANS.size());return true;}
  return super.keyPressed(key,scan,mods);
 }
 @Override protected void renderBg(GuiGraphics g,float t,int x,int y){g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff20252b);}
 @Override protected void renderLabels(GuiGraphics g,int mouseX,int mouseY){
  g.drawString(font,title,12,8,0xffffff);
  if(tab==2){
   var p=PowerGuide.PLANS.get(plan);
   g.drawString(font,p.title(),12,31,0xffe6be75);
   g.drawString(font,"Лицензия: "+(p.license()+1),12,48,menu.value(3)>=p.license()?0xff75b68b:0xffc97e78);
   int y=72;for(String line:p.instructions()){g.drawString(font,font.plainSubstrByWidth(line,276),12,y,0xffffff);y+=22;}
   g.drawString(font,"Стрелки влево/вправо — следующая станция",12,224,0xffaaaaaa);return;
  }
  if(tab==1){
   g.drawString(font,"Движение денег — 14 суток",12,29,0xffffff);
   long max=1;for(int n=11;n<39;n++)max=Math.max(max,menu.value(n));
   for(int i=0;i<14;i++){
    int ago=13-i;int x=14+i*19;
    int a=(int)(140.0*menu.value(11+ago*2)/max),b=(int)(140.0*menu.value(12+ago*2)/max);
    g.fill(x,190-a,x+7,190,0xff75b68b);g.fill(x+8,190-b,x+15,190,0xffc97e78);
    g.drawString(font,Integer.toString(ago),x,195,0xffcccccc);
   }
   g.drawString(font,"Максимум: "+max,12,44,0xffcccccc);
   g.drawString(font,"Зелёный: поступления",12,210,0xff75b68b);
   g.drawString(font,"Красный: списания",12,221,0xffc97e78);
   g.drawString(font,"Сегодня: +"+menu.value(11)+" / -"+menu.value(12),12,232,0xffffff);
   return;
  }
  String[] rows={"Баланс: "+menu.value(0),"Долг: "+menu.value(1),"Продано FE: "+menu.value(2),"Лицензия: "+menu.value(3),"Сеть: уровень "+menu.value(4),"Контракт FE: "+menu.value(5),"Квесты: "+menu.value(6)+" / "+Milestones.QUESTS.size(),"Поступления: "+menu.value(8),"Списания: "+menu.value(9)};
  for(int i=0;i<rows.length;i++)g.drawString(font,rows[i],12,22+12*i,0xffe6be75);
  int level=(int)menu.value(3);
  if(level+1<Progression.count()){
   var next=Progression.stage(level+1);
   g.drawString(font,"Лицензия: "+next.price()+" монет / "+next.requiredFE()+" FE",12,134,0xffffff);
  }
  int contract=(int)menu.value(7);
  if(contract>=0&&contract<5){
   var c=Progression.contract(contract);
   g.drawString(font,"Цель контракта: "+c.requiredFE()+" FE",12,146,0xffffff);
  }
 }
}
