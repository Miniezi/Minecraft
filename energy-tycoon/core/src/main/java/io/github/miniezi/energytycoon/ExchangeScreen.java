package io.github.miniezi.energytycoon;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class ExchangeScreen extends AbstractContainerScreen<ExchangeMenu>{
 private int page,priceIndex,quantity;private final java.util.List<Button> rows=new java.util.ArrayList<>();private Button price,amount;
 public ExchangeScreen(ExchangeMenu m,Inventory i,Component t){super(m,i,t);imageWidth=316;imageHeight=244;}
 private void send(int n){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,n);}
 @Override protected void init(){
  super.init();rows.clear();
  for(int n=0;n<5;n++){final int r=n;rows.add(addRenderableWidget(Button.builder(Component.literal("Купить"),b->send(page*5+r)).bounds(leftPos+228,topPos+35+n*25,76,20).build()));}
  addRenderableWidget(Button.builder(Component.literal("<"),b->page=Math.floorMod(page-1,13)).bounds(leftPos+12,topPos+162,35,18).build());
  addRenderableWidget(Button.builder(Component.literal(">"),b->page=(page+1)%13).bounds(leftPos+269,topPos+162,35,18).build());
  price=addRenderableWidget(Button.builder(Component.empty(),b->priceIndex=(priceIndex+1)%ExchangeMenu.PRICES.length).bounds(leftPos+12,topPos+203,110,22).build());
  amount=addRenderableWidget(Button.builder(Component.empty(),b->quantity=(quantity+1)%3).bounds(leftPos+126,topPos+203,68,22).build());
  addRenderableWidget(Button.builder(Component.literal("Выставить"),b->send(100+priceIndex*3+quantity)).bounds(leftPos+198,topPos+203,106,22).build());
 }
 @Override public void render(GuiGraphics g,int x,int y,float t){
  for(int n=0;n<5;n++){int i=page*5+n;var b=rows.get(n);b.visible=i<64&&menu.present(i);b.setMessage(Component.literal(b.visible&&menu.own(i)?"Забрать":"Купить"));}
  price.setMessage(Component.literal(ExchangeMenu.PRICES[priceIndex]+" мон."));amount.setMessage(Component.literal("x"+new int[]{1,16,64}[quantity]));
  super.render(g,x,y,t);
 }
 @Override protected void renderBg(GuiGraphics g,float t,int x,int y){
  g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff161d24);g.fill(leftPos,topPos,leftPos+imageWidth,topPos+3,0xff69b7e5);
 }
 @Override protected void renderLabels(GuiGraphics g,int x,int y){
  g.drawString(font,"Биржа предприятий",12,11,0xffe6edf3);
  for(int n=0;n<5;n++){int i=page*5+n;if(i>=64||!menu.present(i))continue;int yy=35+n*25;
   g.fill(8,yy-2,308,yy+22,0xff26323d);
   var stack=menu.item(i);g.renderItem(stack,12,yy);
   g.drawString(font,font.plainSubstrByWidth(stack.getHoverName().getString(),185),34,yy,0xffe6edf3);
   g.drawString(font,menu.count(i)+" шт. | "+menu.price(i)+" мон.",34,yy+11,0xffe6be75);
  }
  g.drawString(font,"Страница "+(page+1)+"/13",120,166,0xffa6b8c5);
  g.drawString(font,"Продажа предмета из основной руки",12,188,0xff69b7e5);
  g.drawString(font,"Для обновления лотов откройте биржу снова",12,232,0xffa6b8c5);
 }
}
