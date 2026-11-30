package io.github.miniezi.energytycoon;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
public final class IndustryScreen extends AbstractContainerScreen<IndustryMenu>{
 private final java.util.List<Button> choices=new java.util.ArrayList<>();
 private Button toggle,reserve,budget,prev,next;
 private int page=0,lastKind=-1;
 public IndustryScreen(IndustryMenu m,Inventory i,Component t){super(m,i,t);imageWidth=316;imageHeight=244;}
 private void action(int n){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,n);}
 private int kind(){return (int)menu.value(0);}
 private boolean importing(){return kind()==1||kind()==3||kind()==6;}
 private int count(){return kind()==6?ChemicalTrade.PRODUCTS.size():kind()==3?FluidTrade.PRODUCTS.size():IndustryEntity.IMPORTS.size();}
 private int pages(){return Math.max(1,(count()+3)/4);}
 private String name(int n){if(kind()==6)return ChemicalTrade.PRODUCTS.get(n).name();if(kind()==3)return FluidTrade.PRODUCTS.get(n).name();var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse(IndustryEntity.IMPORTS.get(n)));return item==Items.AIR?"Недоступно":item.getDescription().getString();}
 private long price(int n){return kind()==6?ChemicalTrade.PRODUCTS.get(n).buy():kind()==3?FluidTrade.PRODUCTS.get(n).buy():TradeRules.buy(IndustryEntity.IMPORTS.get(n));}
 private boolean available(int n){if(kind()==6)return ChemicalTrade.allowed((int)menu.value(10),(int)menu.value(18),ChemicalTrade.PRODUCTS.get(n))&&ChemicalPort.chemical(ChemicalTrade.PRODUCTS.get(n))!=mekanism.api.MekanismAPI.EMPTY_CHEMICAL;if(kind()==3){var p=FluidTrade.PRODUCTS.get(n);return menu.value(10)>=p.license()&&Technology.allowed((int)menu.value(18),p.id())&&BuiltInRegistries.FLUID.get(ResourceLocation.parse(p.id()))!=net.minecraft.world.level.material.Fluids.EMPTY;}String id=IndustryEntity.IMPORTS.get(n);return menu.value(10)>=TradeRules.importLicense(id)&&Technology.allowed((int)menu.value(18),id)&&BuiltInRegistries.ITEM.get(ResourceLocation.parse(id))!=Items.AIR;}
 @Override protected void init(){
  super.init();choices.clear();
  toggle=addRenderableWidget(Button.builder(Component.literal("Пуск"),b->action(0)).bounds(leftPos+12,topPos+214,292,20).build());
  reserve=addRenderableWidget(Button.builder(Component.literal("Резерв"),b->action(5)).bounds(leftPos+12,topPos+183,144,20).build());
  budget=addRenderableWidget(Button.builder(Component.literal("Бюджет"),b->action(6)).bounds(leftPos+160,topPos+183,144,20).build());
  prev=addRenderableWidget(Button.builder(Component.literal("<"),b->page=Math.floorMod(page-1,pages())).bounds(leftPos+12,topPos+92,24,16).build());
  next=addRenderableWidget(Button.builder(Component.literal(">"),b->page=(page+1)%pages()).bounds(leftPos+280,topPos+92,24,16).build());
  for(int n=0;n<4;n++){final int a=n;choices.add(addRenderableWidget(Button.builder(Component.empty(),b->action((kind()==6?120:kind()==3?80:20)+page*4+a)).bounds(leftPos+12+(n%2)*148,topPos+112+(n/2)*25,144,22).build()));}
 }
 @Override public void render(GuiGraphics g,int x,int y,float t){
  if(lastKind!=kind()){lastKind=kind();page=0;}
  boolean imp=importing();
  for(int i=0;i<choices.size();i++){var b=choices.get(i);int n=page*4+i;b.visible=imp&&n<count();
   if(b.visible){String suffix=" | "+price(n);b.setMessage(Component.literal(font.plainSubstrByWidth(name(n),130-font.width(suffix))+suffix));b.active=available(n)&&n!=(int)menu.value(kind()==6?19:kind()==3?11:2);}}
  prev.visible=next.visible=reserve.visible=budget.visible=imp;
  long r=ImportPolicy.RESERVES[Math.max(0,Math.min(ImportPolicy.RESERVES.length-1,(int)menu.value(7)))];
  long b=ImportPolicy.BUDGETS[Math.max(0,Math.min(ImportPolicy.BUDGETS.length-1,(int)menu.value(8)))];
  reserve.setMessage(Component.literal("Резерв: "+r));budget.setMessage(Component.literal("Лимит: "+(b==0?"нет":b)));
  toggle.setMessage(Component.literal(menu.value(1)==1?"Остановить":"Запустить"));
  super.render(g,x,y,t);
 }
 @Override protected void renderBg(GuiGraphics g,float t,int x,int y){
  int accent=kind()>=3?0xff42a6c5:kind()==1?0xff6a91d4:kind()==2?0xffd18a60:0xff78b69b;
  g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff161d24);
  g.fill(leftPos,topPos,leftPos+imageWidth,topPos+3,accent);
  g.fill(leftPos+8,topPos+29,leftPos+308,topPos+85,0xff26323d);
  if(importing())g.fill(leftPos+8,topPos+174,leftPos+308,topPos+207,0xff26323d);
 }
 @Override protected void renderLabels(GuiGraphics g,int x,int y){
  String[] titles={"Электросеть","Импорт предметов","Экспорт предметов","Импорт жидкостей","Экспорт жидкостей","Питание лаборатории","Импорт химикатов","Экспорт химикатов"};
  g.drawString(font,titles[Math.max(0,Math.min(7,kind()))],12,11,0xffe6edf3);
  String state=menu.value(1)==1?"АКТИВЕН":"ПАУЗА";
  g.drawString(font,state,304-font.width(state),11,menu.value(1)==1?0xff79d4a3:0xffdc9e72);
  g.drawString(font,"Баланс: "+menu.value(3)+" мон.",16,37,0xfff0ce84);
  if(kind()==5){
   int n=(int)menu.value(15)-1;
   g.drawString(font,"Лимит приема: "+menu.value(5)+" FE/t",16,54,0xff69b7e5);
   g.drawString(font,"Энергия не продается в сеть",16,69,0xffa6b8c5);
   if(n<0||n>=Technology.NODES.size()){g.drawString(font,"Нет активного исследования",16,105,0xffe6be75);return;}
   g.drawString(font,font.plainSubstrByWidth(Technology.NODES.get(n).name(),280),16,105,0xffe6edf3);
   long goal=Technology.FE[n],left=menu.value(16);
   g.drawString(font,"Получено: "+Math.max(0,goal-left)+" / "+goal+" FE",16,125,0xffe6be75);
   g.fill(16,144,300,155,0xff26323d);
   g.fill(16,144,16+(int)(284.0*Math.max(0,goal-left)/goal),155,0xff69b7e5);
   g.drawString(font,"Осталось времени: "+menu.value(17)+" с",16,170,0xffa6b8c5);
  }else if(importing()){
   int n=Math.max(0,Math.min(count()-1,(int)menu.value(kind()==6?19:kind()==3?11:2)));
   if(kind()==1){var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse(IndustryEntity.IMPORTS.get(n)));g.renderItem(new ItemStack(item),16,56);}
   else{g.fill(16,54,30,75,0xff286987);g.fill(19,61,27,73,0xff68c6e8);}
   g.drawString(font,"Выбрано: "+font.plainSubstrByWidth(name(n),200),38,54,0xffe6edf3);
   g.drawString(font,price(n)+" мон. / "+(kind()!=1?"1000 mB":"шт.")+" | "+(menu.value(13)+(kind()!=1?" mB/t":" шт./t")),38,69,0xff92b7cc);
   g.drawString(font,"Ресурсы  "+(page+1)+"/"+pages(),110,96,0xffa6b8c5);
   g.drawString(font,"Расход сегодня: "+menu.value(9)+" мон.",16,170,0xfff0ce84);
  }else if(kind()==7){
   g.drawString(font,"Химические трубопроводы Mekanism",16,54,0xff9ed5e4);
   g.drawString(font,"До "+menu.value(13)+" mB/t",16,69,0xffa6b8c5);
   int n=0;for(var p:ChemicalTrade.PRODUCTS){int yy=91+n++*14;boolean ok=ChemicalTrade.allowed((int)menu.value(10),(int)menu.value(18),p);
    g.drawString(font,p.name(),16,yy,ok?0xffe6edf3:0xff87919a);g.drawString(font,"База: "+p.sell()+" мон.",202,yy,0xfff0ce84);}
  }else if(kind()==4){
   g.drawString(font,"Приём жидкости из труб",16,54,0xff9ed5e4);
   g.drawString(font,"До "+menu.value(13)+" mB/t | партии по 1000 mB",16,69,0xffa6b8c5);
   int n=0;for(var p:FluidTrade.PRODUCTS){if(p.sell()==0)continue;int yy=95+n++*15;boolean ok=menu.value(10)>=p.license()&&BuiltInRegistries.FLUID.get(ResourceLocation.parse(p.id()))!=net.minecraft.world.level.material.Fluids.EMPTY;
    g.drawString(font,p.name(),16,yy,ok?0xffe6edf3:0xff87919a);g.drawString(font,MarketEvents.quote(p.id(),p.sell(),menu.value(14))+" мон./ведро",202,yy,0xfff0ce84);}
  }else if(kind()==0){
   g.drawString(font,"Лимит: "+menu.value(5)+" FE/t",16,54,0xffe6edf3);g.drawString(font,"Текущая мощность: "+menu.value(6)+" FE/t",16,69,0xff79d4a3);
   g.drawString(font,"Продано: "+menu.value(4)+" FE",16,104,0xffe6edf3);g.drawString(font,"100 000 FE = 1 монета",16,122,0xfff0ce84);
  }else{g.drawString(font,"Приём продукции из труб",16,54,0xffe6edf3);g.drawString(font,"До "+menu.value(13)+" шт./t",16,69,0xffa6b8c5);g.drawString(font,"Цены изменяются по объёму продаж.",16,106,0xffe6edf3);}
 }
}
