package io.github.miniezi.energytycoon;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class CompanyScreen extends AbstractContainerScreen<CompanyMenu>{
 private int tab=0,peerIndex=0;
 private Button oreUpgrade,megaStart,megaClaim;
 private final java.util.List<Button> insuranceButtons=new java.util.ArrayList<>();
 private final java.util.List<Button> rushButtons=new java.util.ArrayList<>();
 private final java.util.List<Button> researchButtons=new java.util.ArrayList<>();
 private final java.util.List<Button> tabs=new java.util.ArrayList<>();
 private final java.util.List<Button> partnerButtons=new java.util.ArrayList<>(),bankButtons=new java.util.ArrayList<>();
 private void send(int action){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,action);}
 private int peerCount(){return Math.max(0,Math.min(CompanyMenu.MAX_PARTNERS,(int)menu.value(CompanyMenu.PARTNERS)));}
 private void changePeer(int delta){peerIndex=Math.floorMod(peerIndex+delta,Math.max(1,peerCount()));}
 private void showTabs(){
  for(var b:partnerButtons)b.visible=tab==6;
  for(var b:bankButtons)b.visible=tab==7;
  if(oreUpgrade!=null)oreUpgrade.visible=tab==8;
  for(var b:researchButtons)b.visible=tab==9;
  for(var b:rushButtons)b.visible=tab==11;
  megaStart.visible=megaClaim.visible=tab==12;
  for(var b:insuranceButtons)b.visible=tab==13;
  for(var a:actions)a.visible=tab==0;
  supplyClaim.visible=tab==3;projectNext.visible=projectPrev.visible=materialNext.visible=tab==4;
  exchangeNext.visible=exchangePrev.visible=exchangeMode.visible=tab==5;
  for(int n=0;n<tabs.size();n++)tabs.get(n).active=n!=tab;
 }
 private int plan=0;
 private int project=0,materialPage=0;
 private Button projectNext,projectPrev,materialNext;
 private Button supplyClaim,exchangeNext,exchangePrev,exchangeMode;
 private int exchangePage=0;
 private boolean exchangeImport=false;
 private final java.util.List<Button> actions=new java.util.ArrayList<>();
 public CompanyScreen(CompanyMenu m,Inventory i,Component t){super(m,i,t);imageWidth=396;imageHeight=244;}
 @Override protected void init(){
  super.init();actions.clear();partnerButtons.clear();bankButtons.clear();tabs.clear();researchButtons.clear();rushButtons.clear();insuranceButtons.clear();
  String[] nav={"Обзор","Финансы","Энергетика","Поставки","Проекты","Биржа","Партнёры","Банк","Остров","Развитие","Рынок","Заказы","Мегапроекты","Страхование"};
  for(int n=0;n<nav.length;n++){final int target=n;tabs.add(addRenderableWidget(Button.builder(Component.literal(nav[n]),b->{tab=target;showTabs();}).bounds(leftPos+304,topPos+5+n*17,84,16).build()));}
  oreUpgrade=addRenderableWidget(Button.builder(Component.literal("Улучшить генератор"),b->send(11)).bounds(leftPos+12,topPos+210,276,20).build());
  for(int n=0;n<3;n++){final int op=12+n;researchButtons.add(addRenderableWidget(Button.builder(Component.literal("Улучшить"),b->send(op)).bounds(leftPos+202,topPos+67+n*65,86,20).build()));}
  String[] rushActions={"Принять заказ","Получить премию","Отказаться"};
  for(int n=0;n<3;n++){final int op=15+n;rushButtons.add(addRenderableWidget(Button.builder(Component.literal(rushActions[n]),b->send(op)).bounds(leftPos+12+n*93,topPos+209,90,20).build()));}
  String[] labels={"Лицензия","Улучшить сеть","Контракт","Взять кредит","Погасить долг","Награда квеста"};
  for(int i=0;i<labels.length;i++){final int a=i;actions.add(addRenderableWidget(Button.builder(Component.literal(labels[i]),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,a);}).bounds(leftPos+12+(i%2)*138,topPos+166+(i/2)*24,132,20).build()));actions.get(i).visible=tab==0;}
  supplyClaim=addRenderableWidget(Button.builder(Component.literal("Получить премию за поставку"),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,6);}).bounds(leftPos+12,topPos+200,276,22).build());
  supplyClaim.visible=tab==3;
  projectPrev=addRenderableWidget(Button.builder(Component.literal("< Проект"),b->{project=Math.floorMod(project-1,StationProjects.PROJECTS.size());materialPage=0;}).bounds(leftPos+12,topPos+210,86,20).build());
  projectNext=addRenderableWidget(Button.builder(Component.literal("Проект >"),b->{project=(project+1)%StationProjects.PROJECTS.size();materialPage=0;}).bounds(leftPos+200,topPos+210,88,20).build());
  materialNext=addRenderableWidget(Button.builder(Component.literal("Материалы >"),b->{materialPage=(materialPage+1)%((StationProjects.PROJECTS.get(project).materials().size()+4)/5);}).bounds(leftPos+102,topPos+210,94,20).build());
  projectNext.visible=projectPrev.visible=materialNext.visible=tab==4;
  exchangePrev=addRenderableWidget(Button.builder(Component.literal("<"),b->{exchangePage=Math.floorMod(exchangePage-1,exchangePages());}).bounds(leftPos+12,topPos+210,44,20).build());
  exchangeNext=addRenderableWidget(Button.builder(Component.literal(">"),b->{exchangePage=(exchangePage+1)%exchangePages();}).bounds(leftPos+244,topPos+210,44,20).build());
  exchangeMode=addRenderableWidget(Button.builder(Component.literal("Импорт / Экспорт"),b->{exchangeImport=!exchangeImport;exchangePage=0;}).bounds(leftPos+65,topPos+210,170,20).build());
  exchangeNext.visible=exchangePrev.visible=exchangeMode.visible=tab==5;
  partnerButtons.add(addRenderableWidget(Button.builder(Component.literal("<"),b->changePeer(-1)).bounds(leftPos+12,topPos+55,35,20).build()));
  partnerButtons.add(addRenderableWidget(Button.builder(Component.literal(">"),b->changePeer(1)).bounds(leftPos+253,topPos+55,35,20).build()));
  String[] partnership={"Пригласить","Принять","Расторгнуть","Доступ на остров","Посетить"};
  for(int n=0;n<partnership.length;n++){final int op=n;partnerButtons.add(addRenderableWidget(Button.builder(Component.literal(partnership[n]),b->send(32+peerIndex*5+op)).bounds(leftPos+12+(n%2)*138,topPos+130+(n/2)*25,132,20).build()));}
  String[] bank={"Кредит 25%","Кредит 50%","Кредит 100%","Погасить 100","Погасить 1000","Погасить всё"};
  int[] ids={7,8,3,9,10,4};
  for(int n=0;n<bank.length;n++){final int op=ids[n];bankButtons.add(addRenderableWidget(Button.builder(Component.literal(bank[n]),b->send(op)).bounds(leftPos+12+(n%2)*138,topPos+140+(n/2)*27,132,22).build()));}
  megaStart=addRenderableWidget(Button.builder(Component.literal("Начать проект"),b->send(18)).bounds(leftPos+12,topPos+210,132,22).build());
  megaClaim=addRenderableWidget(Button.builder(Component.literal("Получить премию"),b->send(19)).bounds(leftPos+156,topPos+210,132,22).build());
  for(int n=0;n<MarketInsurance.PLANS.size();n++){final int k=n;insuranceButtons.add(addRenderableWidget(Button.builder(Component.literal("Оформить"),b->send(20+k)).bounds(leftPos+204,topPos+85+n*40,84,20).build()));}
  showTabs();
 }
 @Override public void render(GuiGraphics g,int x,int y,float t){
  if(tab==6&&partnerButtons.size()==7){
   if(peerIndex>=peerCount())peerIndex=0;
   long flags=peerCount()>0?menu.peerFlags(peerIndex):0;
   boolean online=(flags&1)!=0,allied=(flags&2)!=0;
   partnerButtons.get(0).active=partnerButtons.get(1).active=peerCount()>1;
   partnerButtons.get(2).active=online&&!allied&&(flags&8)==0;
   partnerButtons.get(3).active=online&&(flags&4)!=0;
   partnerButtons.get(4).active=online&&allied;
   partnerButtons.get(5).active=online&&allied;
   partnerButtons.get(5).setMessage(Component.literal((flags&16)!=0?"Закрыть доступ":"Разрешить визит"));
   partnerButtons.get(6).active=online&&(flags&32)!=0;
  }
  if(tab==7&&bankButtons.size()==6){
   for(int i=0;i<6;i++)bankButtons.get(i).active=i<3?menu.value(1)==0:menu.value(1)>0&&menu.value(0)>0;
  }
  int tier=Math.max(1,Math.min(5,(int)menu.value(CompanyMenu.ORE)));oreUpgrade.active=tier<5&&menu.value(0)>=OreProgression.COST[Math.min(4,tier)]&&menu.value(3)>=OreProgression.LICENSE[Math.min(4,tier)];
  for(int n=0;n<2;n++){var track=Research.TRACKS.get(n);int l=Math.max(0,Math.min(3,(int)menu.value(CompanyMenu.ORE+1+n)));researchButtons.get(n).active=l<3&&menu.value(0)>=track.cost(l)&&menu.value(3)>=track.license()+l;}
  int land=Math.max(0,Math.min(3,(int)menu.value(CompanyMenu.ORE+3)));researchButtons.get(2).active=land<3&&menu.value(0)>=Research.LAND_COST[Math.min(3,land+1)]&&menu.value(3)>=land+1;
  int active=(int)menu.value(CompanyMenu.ORE+8)-1;
  boolean valid=active>=0&&active<RushContracts.ORDERS.size();
  rushButtons.get(0).active=menu.value(CompanyMenu.ORE+13)==1;
  rushButtons.get(1).active=valid&&menu.value(10)<menu.value(CompanyMenu.ORE+11)&&menu.value(CompanyMenu.ORE+10)>=RushContracts.ORDERS.get(active).amount();
  rushButtons.get(2).active=valid;
  int mi=(int)menu.value(CompanyMenu.ORE+14);boolean ma=menu.value(CompanyMenu.ORE+15)==1;
  megaStart.active=false;megaClaim.active=false;
  if(mi>=0&&mi<MegaProjects.ALL.size()){var mp=MegaProjects.ALL.get(mi);megaStart.active=!ma&&menu.value(3)>=mp.license()&&Technology.unlocked((int)menu.value(CompanyMenu.ORE+19),mp.tech());megaClaim.active=ma&&menu.value(CompanyMenu.ORE+16)>=mp.energy()&&menu.value(CompanyMenu.ORE+17)>=mp.items()&&menu.value(CompanyMenu.ORE+18)>=mp.mb();}
  for(int n=0;n<insuranceButtons.size();n++){var p=MarketInsurance.PLANS.get(n);insuranceButtons.get(n).active=menu.value(CompanyMenu.ORE+20)==0&&menu.value(3)>=p.license()&&menu.value(0)>=p.premium()&&MarketEvents.EVENTS.get(MarketEvents.index(menu.value(10))).percent()>=100;}
  super.render(g,x,y,t);
 }
 private int exchangePages(){return ((exchangeImport?TradeRules.IMPORTS.size():TradeRules.EXPORTS.size())+5)/6;}
 @Override public boolean keyPressed(int key,int scan,int mods){
  if(tab==2&&(key==262||key==263)){plan=Math.floorMod(plan+(key==262?1:-1),PowerGuide.PLANS.size());return true;}
  return super.keyPressed(key,scan,mods);
 }
 @Override protected void renderBg(GuiGraphics g,float t,int x,int y){g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff161d24);g.fill(leftPos+298,topPos,leftPos+imageWidth,topPos+imageHeight,0xff26323d);g.fill(leftPos,topPos,leftPos+298,topPos+3,0xff69b7e5);}
 @Override protected void renderLabels(GuiGraphics g,int mouseX,int mouseY){
  g.drawString(font,title,12,8,0xffffff);
  if(tab==13){
   g.drawString(font,"Страхование рыночных рисков",12,29,0xff69b7e5);
   int active=(int)menu.value(CompanyMenu.ORE+20)-1;
   g.drawString(font,active<0?"Нет действующего полиса":"Полис: "+MarketInsurance.PLANS.get(active).name(),12,45,0xffe6edf3);
   g.drawString(font,active<0?"Срок: 18 суток":"Осталось суток: "+Math.max(0,menu.value(CompanyMenu.ORE+21)-menu.value(10)),12,59,0xffa6b8c5);
   for(int n=0;n<MarketInsurance.PLANS.size();n++){var p=MarketInsurance.PLANS.get(n);int y=78+n*40;g.fill(10,y-2,290,y+35,0xff26323d);g.drawString(font,p.name()+" / L"+p.license(),16,y,0xffe6edf3);g.drawString(font,"Цена: "+p.premium()+" / лимит: "+p.cap(),16,y+13,0xffe6be75);}
   g.drawString(font,"Компенсация: 50% потерь от события рынка",12,207,0xffa6b8c5);
   g.drawString(font,"Выплачено: "+menu.value(CompanyMenu.ORE+22),12,221,0xff79d4a3);return;
  }
  if(tab==12){
   int n=(int)menu.value(CompanyMenu.ORE+14);
   g.drawString(font,"Государственные мегапроекты",12,29,0xff69b7e5);
   if(n>=MegaProjects.ALL.size()){g.drawString(font,"Все мегапроекты завершены!",12,65,0xff79d4a3);return;}
   var p=MegaProjects.ALL.get(n);
   g.drawString(font,font.plainSubstrByWidth(p.name(),276),12,48,0xffe6edf3);
   g.drawString(font,"Премия: "+p.reward()+" мон. / L"+p.license(),12,62,0xffe6be75);
   String[] names={"Продажа электроэнергии",p.item(),p.chemical()};
   long[] values={menu.value(CompanyMenu.ORE+16),menu.value(CompanyMenu.ORE+17),menu.value(CompanyMenu.ORE+18)};
   long[] goals={p.energy(),p.items(),p.mb()};
   for(int i=0;i<3;i++){int y=81+i*39;g.drawString(font,font.plainSubstrByWidth(names[i],276),12,y,0xffe6edf3);g.drawString(font,values[i]+" / "+goals[i]+(i==0?" FE":i==1?" шт.":" mB"),12,y+11,0xffa6b8c5);g.fill(12,y+23,288,y+30,0xff26323d);g.fill(12,y+23,12+(int)(276.0*Math.min(values[i],goals[i])/goals[i]),y+30,0xff69b7e5);}
   g.drawString(font,menu.value(CompanyMenu.ORE+15)==1?"Проект активен":"Нужно начать проект",12,198,0xffe6be75);return;
  }
  if(tab==11){
   int active=(int)menu.value(CompanyMenu.ORE+8)-1,offer=(int)menu.value(CompanyMenu.ORE+9)-1;
   int index=active>=0?active:offer;
   g.drawString(font,"Срочные промышленные заказы",12,29,0xff69b7e5);
   g.drawString(font,"Выполнено: "+menu.value(CompanyMenu.ORE+12),12,45,0xffa6b8c5);
   if(index<0||index>=RushContracts.ORDERS.size()){g.drawString(font,"Нужна промышленная лицензия",12,80,0xffe6be75);return;}
   var o=RushContracts.ORDERS.get(index);long done=active>=0?menu.value(CompanyMenu.ORE+10):0;
   g.fill(10,60,290,189,0xff26323d);
   g.drawString(font,o.name(),16,68,0xffe6edf3);
   g.drawString(font,font.plainSubstrByWidth(o.item(),260),16,84,0xffa6b8c5);
   g.drawString(font,done+" / "+o.amount()+(o.fluid()?" ведер":" шт."),16,102,0xffe6edf3);
   g.fill(16,119,284,129,0xff161d24);
   int bar=(int)(268.0*Math.min(done,o.amount())/o.amount());if(bar>0)g.fill(16,119,16+bar,129,0xff69b7e5);
   g.drawString(font,"Премия: "+o.bonus()+" мон.",16,140,0xffe6be75);
   long left=active>=0?menu.value(CompanyMenu.ORE+11)-menu.value(10):o.days();
   g.drawString(font,left<=0?"Срок истек":"Срок: "+left+" суток",16,156,left<=0?0xffdc9e72:0xffa6b8c5);
   g.drawString(font,active>=0?"Экспортируйте продукцию через терминал":"Примите заказ для начала поставок",16,172,0xffa6b8c5);
   return;
  }
  if(tab==10){
   long day=menu.value(10);var e=MarketEvents.EVENTS.get(MarketEvents.index(day));
   g.fill(10,26,290,99,0xff26323d);
   g.drawString(font,"Текущая ситуация на рынке",16,33,0xff69b7e5);
   g.drawString(font,e.name(),16,49,0xffe6edf3);
   g.drawString(font,font.plainSubstrByWidth(e.description(),264),16,64,0xffe6be75);
   g.drawString(font,"До смены: "+MarketEvents.daysLeft(day)+" суток",16,80,0xffa6b8c5);
   g.drawString(font,"Репутация у торговцев",12,111,0xff69b7e5);
   for(int n=0;n<MerchantCatalog.TYPES.size();n++){
    int y=128+n*25;int p=(int)menu.value(CompanyMenu.ORE+4+n);int rank=MerchantReputation.rank(p);
    g.fill(10,y-3,290,y+20,0xff26323d);
    g.drawString(font,font.plainSubstrByWidth(MerchantCatalog.TYPES.get(n).name(),180),16,y,0xffe6edf3);
    g.drawString(font,p+"/25",204,y,0xffe6be75);
    g.drawString(font,MerchantReputation.TITLES[rank],16,y+11,0xffa6b8c5);
    g.drawString(font,"-"+MerchantReputation.DISCOUNTS[rank]+"%",253,y+11,0xff79d4a3);
   }return;
  }
  if(tab==9){
   g.drawString(font,"Исследования и территория",12,29,0xff69b7e5);
   for(int n=0;n<2;n++){
    var t=Research.TRACKS.get(n);int l=Math.max(0,Math.min(3,(int)menu.value(CompanyMenu.ORE+1+n)));int y=48+n*65;
    g.fill(10,y-4,290,y+53,0xff26323d);
    g.drawString(font,t.name()+" "+l+"/3",16,y,0xffe6edf3);
    g.drawString(font,t.rate(l)+" "+t.unit(),16,y+15,0xff69b7e5);
    g.drawString(font,l==3?"Максимум":"Цена: "+t.cost(l)+" / L"+(t.license()+l),16,y+30,0xffe6be75);
   }
   int l=Math.max(0,Math.min(3,(int)menu.value(CompanyMenu.ORE+3)));int side=2*Research.RADII[l]+1;
   g.fill(10,174,290,231,0xff26323d);g.drawString(font,"Территория "+l+"/3",16,178,0xffe6edf3);
   g.drawString(font,side+" x "+side+" блоков",16,193,0xff69b7e5);
   g.drawString(font,l==3?"Максимум":"Цена: "+Research.LAND_COST[l+1]+" / L"+(l+1),16,208,0xffe6be75);return;
  }
  if(tab==8){
   int tier=Math.max(1,Math.min(5,(int)menu.value(CompanyMenu.ORE)));
   g.drawString(font,"Генератор ресурсов • уровень "+tier+" / 5",12,29,0xffe6be75);
   String[] names={"Камень","Уголь","Медь","Железо","Редстоун","Золото","Лазурит","Кварц","Алмаз","Изумруд"};
   for(int n=0;n<10;n++){int y=48+n*13;int weight=OreProgression.WEIGHTS[tier-1][n];g.drawString(font,names[n],12,y,0xffe6edf3);g.fill(96,y+1,222,y+8,0xff26323d);if(weight>0)g.fill(96,y+1,96+Math.max(1,weight*126/1000),y+8,0xff69b7e5);g.drawString(font,(weight/10.0)+"%",232,y,0xffa6b8c5);}
   g.drawString(font,tier==5?"Максимальный уровень":"Следующий: "+OreProgression.COST[tier]+" мон. / L"+OreProgression.LICENSE[tier],12,190,0xffe6be75);
   return;
  }
  if(tab==7){
   long limit=menu.value(CompanyMenu.BANK);
   g.drawString(font,"Банк предприятия",12,31,0xffe6be75);
   g.drawString(font,"Баланс: "+menu.value(0),12,53,0xffffff);
   g.drawString(font,"Долг: "+menu.value(1),12,70,0xffffff);
   g.drawString(font,"Лимит кредита: "+limit,12,87,0xffe6be75);
   g.drawString(font,"Ставка: 10% за кредит",12,104,0xffaaaaaa);
   g.drawString(font,"Частичное погашение доступно",12,121,0xffaaaaaa);
   return;
  }
  if(tab==6){
   g.drawString(font,"Партнёры и альянсы",12,31,0xffe6be75);
   if(peerCount()==0){g.drawString(font,"Нет доступных партнёров",12,90,0xffaaaaaa);return;}
   long flags=menu.peerFlags(peerIndex);
   g.drawString(font,font.plainSubstrByWidth(menu.peerName(peerIndex),190),52,61,0xffffff);
   g.drawString(font,"Игрок "+(peerIndex+1)+" / "+peerCount(),12,82,0xffaaaaaa);
   g.drawString(font,(flags&1)==0?"Не в сети":(flags&2)!=0?"Союзник":(flags&4)!=0?"Входящее приглашение":(flags&8)!=0?"Приглашение отправлено":"Независимая компания",12,99,0xffe6be75);
   return;
  }
  if(tab==5){
   g.drawString(font,exchangeImport?"Биржа — закупка сырья":"Биржа — продажа продукции",12,30,0xffe6be75);
   g.drawString(font,"Товар",12,52,0xffaaaaaa);
   g.drawString(font,"Цена",170,52,0xffaaaaaa);
   g.drawString(font,exchangeImport?"Лиц.":"Объём",230,52,0xffaaaaaa);
   var list=exchangeImport?TradeRules.IMPORTS:TradeRules.EXPORTS;
   for(int i=0;i<6;i++){
    int n=exchangePage*6+i;if(n>=list.size())break;
    var m=list.get(n);
    var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(m.id()));
    boolean available=item!=net.minecraft.world.item.Items.AIR&&menu.value(3)>=m.license();
    int y=70+i*20;
    g.fill(12,y-3,288,y+13,i%2==0?0xff29343e:0xff20252b);
    g.drawString(font,font.plainSubstrByWidth(item==net.minecraft.world.item.Items.AIR?m.id():item.getDescription().getString(),150),12,y,available?0xffffff:0xffc97e78);
    long price=exchangeImport?m.price():menu.value(43+n*2);
    g.drawString(font,Long.toString(price),170,y,0xffe6be75);
    g.drawString(font,Long.toString(exchangeImport?m.license()+1:menu.value(44+n*2)),230,y,0xffaaaaaa);
   }
   g.drawString(font,"Страница "+(exchangePage+1)+" / "+exchangePages(),12,192,0xffaaaaaa);
   return;
  }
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
