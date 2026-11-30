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
public final class MerchantScreen extends AbstractContainerScreen<MerchantMenu>{
 private final java.util.List<Button> buys=new java.util.ArrayList<>();
 public MerchantScreen(MerchantMenu m,Inventory i,Component t){super(m,i,t);imageWidth=300;imageHeight=200;}
 @Override protected void init(){super.init();buys.clear();for(int i=0;i<MerchantCatalog.SLOTS;i++){final int slot=i;buys.add(addRenderableWidget(Button.builder(Component.literal("Купить"),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,slot);}).bounds(leftPos+228,topPos+44+i*34,60,22).build()));}}
 @Override public void render(GuiGraphics g,int x,int y,float t){
  for(int i=0;i<buys.size();i++){var o=MerchantCatalog.offer(menu.type(),i,menu.cycle());buys.get(i).active=menu.current()&&menu.stock(i)>0&&menu.license()>=o.license()&&BuiltInRegistries.ITEM.get(ResourceLocation.parse(o.id()))!=Items.AIR;}
  super.render(g,x,y,t);
 }
 @Override protected void renderBg(GuiGraphics g,float t,int x,int y){g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff25292d);}
 @Override protected void renderLabels(GuiGraphics g,int x,int y){
  g.drawString(font,MerchantCatalog.TYPES.get(menu.type()).name(),12,10,0xffe6be75);
  g.drawString(font,menu.current()?"Обновление через "+menu.days()+" игровых суток":"Ассортимент обновлён — откройте снова",12,26,0xffaaaaaa);
  for(int i=0;i<MerchantCatalog.SLOTS;i++){var o=MerchantCatalog.offer(menu.type(),i,menu.cycle());var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse(o.id()));int yy=44+i*34;
   g.fill(12,yy-2,288,yy+29,0xff343b43);g.renderItem(new ItemStack(item),15,yy+4);
   g.drawString(font,font.plainSubstrByWidth(item.getDescription().getString(),185),38,yy,0xffffff);
   g.drawString(font,o.price()+" мон. | Остаток: "+menu.stock(i)+" | Лиц. "+(o.license()+1),38,yy+13,0xffe6be75);
  }
  g.drawString(font,"Запас общий для счёта компании",12,184,0xffaaaaaa);
 }
}
