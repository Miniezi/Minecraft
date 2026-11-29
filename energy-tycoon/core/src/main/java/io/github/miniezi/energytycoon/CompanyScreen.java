package io.github.miniezi.energytycoon;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class CompanyScreen extends AbstractContainerScreen<CompanyMenu>{
 private int tab=0;
 private int plan=0;
 private int project=0,materialPage=0;
 private Button projectNext,projectPrev,materialNext;
 private Button supplyClaim;
 private final java.util.List<Button> actions=new java.util.ArrayList<>();
 public CompanyScreen(CompanyMenu m,Inventory i,Component t){super(m,i,t);imageWidth=300;imageHeight=244;}
 @Override protected void init(){
  super.init();actions.clear();
  addRenderableWidget(Button.builder(Component.literal("Разделы >"),b->{tab=(tab+1)%5;for(var a:actions)a.visible=tab==0;supplyClaim.visible=tab==3;projectNext.visible=projectPrev.visible=materialNext.visible=tab==4;}).bounds(leftPos+164,topPos+4,124,18).build());
  String[] labels={"Лицензия","Улучшить сеть","Контракт","Взять кредит","Погасить долг","Награда квеста"};
  for(int i=0;i<labels.length;i++){final int a=i;actions.add(addRenderableWidget(Button.builder(Component.literal(labels[i]),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,a);}).bounds(leftPos+12+(i%2)*138,topPos+166+(i/2)*24,132,20).build()));actions.get(i).visible=tab==0;}
  supplyClaim=addRenderableWidget(Button.builder(Component.literal("Получить премию за поставку"),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,6);}).bounds(leftPos+12,topPos+200,276,22).build());
  supplyClaim.visible=tab==3;
  projectPrev=addRenderableWidget(Button.builder(Component.literal("< Проект"),b->{project=Math.floorMod(project-1,StationProjects.PROJECTS.size());materialPage=0;}).bounds(leftPos+12,topPos+210,86,20).build());
  projectNext=addRenderableWidget(Button.builder(Component.literal("Проект >"),b->{project=(project+1)%StationProjects.PROJECTS.size();materialPage=0;}).bounds(leftPos+200,topPos+210,88,20).build());
  materialNext=addRenderableWidget(Button.builder(Component.literal("Материалы >"),b->{materialPage=(materialPage+1)%((StationProjects.PROJECTS.get(project).materials().size()+4)/5);}).bounds(leftPos+102,topPos+210,94,20).build());
  projectNext.visible=projectPrev.visible=materialNext.visible=tab==4;
 }
 @Override public boolean keyPressed(int key,int scan,int mods){
  if(tab==2&&(key==262||key==263)){plan=Math.floorMod(plan+(key==262?1:-1),PowerGuide.PLANS.size());return true;}
  return super.keyPressed(key,scan,mods);
 }
 @Override protected void renderBg(GuiGraphics g,float t,int x,int y){g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff20252b);}
 @Override protected void renderLabels(GuiGraphics g,int mouseX,int mouseY){
  g.drawString(font,title,12,8,0xffffff);
  if(tab==4){
   var p=StationProjects.PROJECTS.get(project);
   g.drawString(font,p.name(),12,30,0xffe6be75);
   g.drawString(font,"Площадка: "+p.width()+" x "+p.depth()+" x "+p.height(),12,46,0xffffff);
   g.drawString(font,font.plainSubstrByWidth(p.note(),276),12,61,0xffaaaaaa);
   g.drawString(font,"Лицензия: "+(p.license()+1),12,76,menu.value(3)>=p.license()?0xff75b68b:0xffc97e78);
   long estimate=StationProjects.estimate(p,StationProjects::nominalPrice);
   g.drawString(font,"Ориентир бюджета: "+(estimate<0?"нет цены":estimate+" монет"),12,91,0xffe6be75);
   for(int i=0;i<5;i++){
    int n=materialPage*5+i;if(n>=p.materials().size())break;
    var m=p.materials().get(n);var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(m.id()));
    String label=item==net.minecraft.world.item.Items.AIR?"[нет] "+m.id():item.getDescription().getString();
    g.drawString(font,font.plainSubstrByWidth(label,220),12,110+i*16,item==net.minecraft.world.item.Items.AIR?0xffc97e78:0xffffff);
    g.drawString(font,"x"+m.count(),244,110+i*16,0xffe6be75);
   }
   g.drawString(font,"Смета, не точная схема мультиблока",12,194,0xffaaaaaa);return;
  }
  if(tab==3){
   g.drawString(font,"Промышленные поставки",12,31,0xffe6be75);
   g.drawString(font,"Всего экспорт: "+menu.value(41)+" шт.",12,49,0xffffff);
   g.drawString(font,"Всего импорт: "+menu.value(42)+" шт.",12,64,0xffffff);
   int index=(int)menu.value(39);
   if(index>=SupplyContracts.ORDERS.size()){g.drawString(font,"Все контракты выполнены",12,90,0xff75b68b);return;}
   var order=SupplyContracts.ORDERS.get(Math.max(0,index));
   g.drawString(font,order.name(),12,87,0xffe6be75);
   var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(order.item()));
   g.drawString(font,item.getDescription(),12,104,0xffffff);
   g.drawString(font,menu.value(40)+" / "+order.count()+" шт.",12,122,0xffffff);
   g.fill(12,138,288,148,0xff343b43);
   int bar=(int)(276.0*Math.min(order.count(),menu.value(40))/order.count());
   if(bar>0)g.fill(12,138,12+bar,148,0xff75b68b);
   g.drawString(font,"Премия: "+order.bonus()+" монет",12,160,0xffe6be75);
   g.drawString(font,"Лицензия: "+(order.license()+1),12,175,menu.value(3)>=order.license()?0xff75b68b:0xffc97e78);
   return;
  }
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
