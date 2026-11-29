package io.github.miniezi.energytycoon;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class IndustryScreen extends AbstractContainerScreen<IndustryMenu>{
 private final java.util.List<Button> imports=new java.util.ArrayList<>();
 private Button toggle,reserve,budget,prev,next;
 private int page=0;
 public IndustryScreen(IndustryMenu m,Inventory i,Component t){super(m,i,t);imageWidth=280;imageHeight=244;}
 private void action(int n){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,n);}
 @Override protected void init(){
  super.init();imports.clear();
  toggle=addRenderableWidget(Button.builder(Component.literal("Вкл / выкл"),b->action(0)).bounds(leftPos+12,topPos+210,256,22).build());
  reserve=addRenderableWidget(Button.builder(Component.literal("Резерв"),b->action(5)).bounds(leftPos+12,topPos+157,126,20).build());
  budget=addRenderableWidget(Button.builder(Component.literal("Бюджет"),b->action(6)).bounds(leftPos+142,topPos+157,126,20).build());
  prev=addRenderableWidget(Button.builder(Component.literal("<"),b->page=Math.floorMod(page-1,(IndustryEntity.IMPORTS.size()+3)/4)).bounds(leftPos+12,topPos+88,24,16).build());
  next=addRenderableWidget(Button.builder(Component.literal(">"),b->page=(page+1)%((IndustryEntity.IMPORTS.size()+3)/4)).bounds(leftPos+244,topPos+88,24,16).build());
  String[] names={"","","",""};
  for(int n=0;n<4;n++){final int a=n;imports.add(addRenderableWidget(Button.builder(Component.literal(names[n]),b->action(20+page*4+a)).bounds(leftPos+12+(n%2)*130,topPos+105+(n/2)*24,126,20).build()));}
 }
 @Override public void render(GuiGraphics g,int x,int y,float t){
  for(int i=0;i<imports.size();i++){
   var button=imports.get(i);int index=page*4+i;
   button.visible=menu.value(0)==1&&index<IndustryEntity.IMPORTS.size();
   if(index<IndustryEntity.IMPORTS.size()){
    String id=IndustryEntity.IMPORTS.get(index);
    var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(id));
    button.setMessage(Component.literal(font.plainSubstrByWidth(item.getDescription().getString(),116)));
    button.active=item!=net.minecraft.world.item.Items.AIR&&menu.value(10)>=TradeRules.importLicense(id);
   }
  }
  prev.visible=next.visible=menu.value(0)==1;
  reserve.visible=budget.visible=menu.value(0)==1;
  long r=ImportPolicy.RESERVES[Math.max(0,Math.min(ImportPolicy.RESERVES.length-1,(int)menu.value(7)))];
  long b=ImportPolicy.BUDGETS[Math.max(0,Math.min(ImportPolicy.BUDGETS.length-1,(int)menu.value(8)))];
  reserve.setMessage(Component.literal("Резерв: "+r));
  budget.setMessage(Component.literal("Бюджет: "+(b==0?"∞":b)));
  toggle.setMessage(Component.literal(menu.value(1)==1?"Остановить терминал":"Запустить терминал"));
  super.render(g,x,y,t);
 }
 @Override protected void renderBg(GuiGraphics g,float t,int x,int y){g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff20252b);}
 @Override protected void renderLabels(GuiGraphics g,int x,int y){
  int kind=(int)menu.value(0);
  g.drawString(font,title,12,8,0xffffff);
  g.drawString(font,menu.value(1)==1?"В работе":"Остановлен",12,27,menu.value(1)==1?0xff75b68b:0xffc97e78);
  g.drawString(font,"Баланс: "+menu.value(3),12,43,0xffe6be75);
  if(kind==0){g.drawString(font,"Лимит: "+menu.value(5)+" FE/t",12,60,0xffffff);g.drawString(font,"Продано: "+menu.value(4)+" FE",12,77,0xffffff);g.drawString(font,"Тариф: 100 000 FE / монета",12,94,0xffffff);g.drawString(font,"Мощность сети: "+menu.value(6)+" FE/t",12,112,0xff75b68b);}
  else if(kind==1){int n=Math.max(0,Math.min(IndustryEntity.IMPORTS.size()-1,(int)menu.value(2)));String id=IndustryEntity.IMPORTS.get(n);var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(id));g.drawString(font,"Товар: "+item.getDescription().getString(),12,60,0xffffff);g.drawString(font,"Цена: "+TradeRules.buy(id)+" / шт.",12,77,0xffffff);g.drawString(font,"Расход за сутки: "+menu.value(9),12,187,0xffe6be75);g.drawString(font,"Страница "+(page+1)+" / "+((IndustryEntity.IMPORTS.size()+3)/4),98,92,0xffaaaaaa);}
  else {g.drawString(font,"Автоматическая продажа через трубы",12,60,0xffffff);g.drawString(font,"До 16 предметов за тик",12,77,0xffffff);g.drawString(font,"Цена зависит от дневного спроса",12,94,0xffffff);}
 }
}
