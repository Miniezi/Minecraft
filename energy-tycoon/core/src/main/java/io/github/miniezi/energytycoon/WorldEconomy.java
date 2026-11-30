package io.github.miniezi.energytycoon;

import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

public final class WorldEconomy extends SavedData {
    public enum Mode { UNSET, COOPERATIVE, COMPETITIVE, FREE_MARKET }
    private Mode mode = Mode.UNSET;
    private CompoundTag balances = new CompoundTag();
    private CompoundTag energy = new CompoundTag();
    private CompoundTag tiers = new CompoundTag();
    private CompoundTag statistics = new CompoundTag();
    private CompoundTag licenses=new CompoundTag(), debts=new CompoundTag(), contracts=new CompoundTag(), starts=new CompoundTag();
    private CompoundTag volume=new CompoundTag();
    private long marketDay=-1;
    private CompoundTag history=new CompoundTag(), access=new CompoundTag(), orders=new CompoundTag();
    private long currentDay=0;
    private CompoundTag merchantPurchases=new CompoundTag(), reputation=new CompoundTag();
    public int merchantReputation(UUID id,int type){return Math.max(0,Math.min(25,reputation.getInt(key(id)+":"+type)));}
    public long merchantPrice(UUID id,int type,int slot,long cycle){return MerchantReputation.price(MerchantCatalog.offer(type,slot,cycle).price(),merchantReputation(id,type));}
    private void gainReputation(UUID id,int type){reputation.putInt(key(id)+":"+type,Math.min(25,merchantReputation(id,type)+1));setDirty();}
    public boolean merchantOrderDone(UUID id,int type,long cycle){
        var account=merchantPurchases.getCompound(key(id));
        return account.contains("cycle")&&account.getLong("cycle")==cycle&&account.getBoolean("order:"+type);
    }
    public boolean merchantOrderReward(UUID id,int type,long cycle){
        if(cycle!=MerchantCatalog.cycle(currentDay)||type<0||type>=MerchantCatalog.TYPES.size()||merchantOrderDone(id,type,cycle))return false;
        var request=MerchantCatalog.request(type,cycle);
        if(license(id)<request.license()||balance(id)>Long.MAX_VALUE-request.reward())return false;
        String k=key(id);var account=merchantPurchases.getCompound(k);
        if(!account.contains("cycle")||account.getLong("cycle")!=cycle){account=new CompoundTag();account.putLong("cycle",cycle);}
        account.putBoolean("order:"+type,true);merchantPurchases.put(k,account);credit(id,request.reward());gainReputation(id,type);setDirty();return true;
    }
    public int merchantRemaining(UUID id,int type,int slot,long cycle){
        var offer=MerchantCatalog.offer(type,slot,cycle);
        var account=merchantPurchases.getCompound(key(id));
        if(!account.contains("cycle")||account.getLong("cycle")!=cycle)return offer.stock()+MerchantReputation.bonusStock(merchantReputation(id,type));
        return Math.max(0,offer.stock()+MerchantReputation.bonusStock(merchantReputation(id,type))-account.getInt(type+":"+slot));
    }
    public boolean merchantPay(UUID id,int type,int slot,long cycle){
        if(cycle!=MerchantCatalog.cycle(currentDay))return false;
        var offer=MerchantCatalog.offer(type,slot,cycle);
        if(license(id)<offer.license()||merchantRemaining(id,type,slot,cycle)<=0||!debit(id,merchantPrice(id,type,slot,cycle)))return false;
        String k=key(id);var account=merchantPurchases.getCompound(k);
        if(!account.contains("cycle")||account.getLong("cycle")!=cycle){account=new CompoundTag();account.putLong("cycle",cycle);}
        String line=type+":"+slot;account.putInt(line,account.getInt(line)+1);merchantPurchases.put(k,account);setDirty();return true;
    }
    public void merchantRefund(UUID id,int type,int slot,long cycle){
        var account=merchantPurchases.getCompound(key(id));String line=type+":"+slot;
        if(account.getLong("cycle")==cycle&&account.getInt(line)>0){account.putInt(line,account.getInt(line)-1);credit(id,merchantPrice(id,type,slot,cycle));setDirty();}
    }
    private CompoundTag importReserve=new CompoundTag(), importBudget=new CompoundTag(), importLedger=new CompoundTag();
    public int reserveIndex(UUID id){return Math.max(0,Math.min(ImportPolicy.RESERVES.length-1,importReserve.getInt(key(id))));}
    public int budgetIndex(UUID id){return Math.max(0,Math.min(ImportPolicy.BUDGETS.length-1,importBudget.getInt(key(id))));}
    public void cycleReserve(UUID id){importReserve.putInt(key(id),ImportPolicy.cycle(reserveIndex(id),ImportPolicy.RESERVES.length));setDirty();}
    public void cycleBudget(UUID id){importBudget.putInt(key(id),ImportPolicy.cycle(budgetIndex(id),ImportPolicy.BUDGETS.length));setDirty();}
    public long importSpent(UUID id){var row=importLedger.getCompound(key(id));return row.getLong("day")==currentDay?row.getLong("spent"):0;}
    private CompoundTag insurance=new CompoundTag();
    private CompoundTag policy(UUID id){return insurance.getCompound(key(id));}
    public int insurancePlan(UUID id){var r=policy(id);return r.contains("plan")&&currentDay<r.getLong("end")?r.getInt("plan"):-1;}
    public long insuranceEnd(UUID id){return policy(id).getLong("end");}
    public long insurancePaid(UUID id){return policy(id).getLong("paid");}
    public boolean insure(UUID id,int n){
        if(!skyblockEnabled||mode==Mode.UNSET||n<0||n>=MarketInsurance.PLANS.size()||insurancePlan(id)>=0)return false;
        if(MarketEvents.EVENTS.get(MarketEvents.index(currentDay)).percent()<100)return false;
        var p=MarketInsurance.PLANS.get(n);if(license(id)<p.license()||!debit(id,p.premium()))return false;
        var r=new CompoundTag();r.putInt("plan",n);r.putLong("end",currentDay+MarketInsurance.DAYS);insurance.put(key(id),r);setDirty();return true;
    }
    public void insureExport(UUID id,String item,int count,long nominal){
        int n=insurancePlan(id);if(n<0||n>=MarketInsurance.PLANS.size())return;
        var p=MarketInsurance.PLANS.get(n);var r=policy(id);
        long amount=MarketInsurance.compensation(nominal,MarketEvents.quote(item,nominal,currentDay),count,Math.max(0,p.cap()-r.getLong("paid")));
        if(amount<=0||balance(id)>Long.MAX_VALUE-amount)return;
        credit(id,amount);r.putLong("paid",r.getLong("paid")+amount);insurance.put(key(id),r);setDirty();
    }
    private CompoundTag mega=new CompoundTag();
    private CompoundTag megaRow(UUID id){return mega.getCompound(key(id));}
    public int megaIndex(UUID id){return Math.max(0,Math.min(MegaProjects.ALL.size(),megaRow(id).getInt("index")));}
    public boolean megaActive(UUID id){return megaRow(id).getBoolean("active")&&megaIndex(id)<MegaProjects.ALL.size();}
    public long megaEnergy(UUID id){return megaActive(id)?Math.max(0,totalEnergy(id)-megaRow(id).getLong("start")):0;}
    public long megaItems(UUID id){return megaRow(id).getLong("items");}
    public long megaChemical(UUID id){return megaRow(id).getLong("chemical");}
    public boolean megaStart(UUID id){
        int n=megaIndex(id);if(!skyblockEnabled||mode==Mode.UNSET||megaActive(id)||n>=MegaProjects.ALL.size())return false;
        var p=MegaProjects.ALL.get(n);if(license(id)<p.license()||!Technology.unlocked(technologyMask(id),p.tech()))return false;
        var r=megaRow(id);r.putBoolean("active",true);r.putLong("start",totalEnergy(id));r.putLong("items",0);r.putLong("chemical",0);mega.put(key(id),r);setDirty();return true;
    }
    private void megaSupply(UUID id,String item,int count,boolean chemical){
        if(!megaActive(id)||count<=0)return;var p=MegaProjects.ALL.get(megaIndex(id));
        if(!(chemical?p.chemical():p.item()).equals(item))return;
        var r=megaRow(id);String field=chemical?"chemical":"items";
        r.putLong(field,Math.min(chemical?p.mb():p.items(),FinanceMath.add(r.getLong(field),count)));mega.put(key(id),r);setDirty();
    }
    public boolean megaClaim(UUID id){
        if(!megaActive(id))return false;int n=megaIndex(id);var p=MegaProjects.ALL.get(n);
        if(megaEnergy(id)<p.energy()||megaItems(id)<p.items()||megaChemical(id)<p.mb()||balance(id)>Long.MAX_VALUE-p.reward())return false;
        var r=new CompoundTag();r.putInt("index",n+1);mega.put(key(id),r);credit(id,p.reward());setDirty();return true;
    }
    private CompoundTag bulkTrade=new CompoundTag();
    public int importBulk(UUID id,String medium,String item,long price,int requested,boolean simulate){
        if(requested<=0||price<=0)return 0;
        String k=key(id)+":"+medium+":"+item;var r=bulkTrade.getCompound(k);
        int stock=Math.max(0,Math.min(999,r.getInt("prepaid")));
        int needed=(int)((Math.max(0L,(long)requested-stock)+999)/1000);
        int buy=affordableImport(id,price,needed);
        int delivered=(int)Math.min(requested,stock+1000L*buy);
        if(delivered<=0)return 0;
        if(!simulate){
            if(buy>0&&!payFluidImport(id,price,buy))return 0;
            r.putInt("prepaid",stock+1000*buy-delivered);bulkTrade.put(k,r);setDirty();
        }
        return delivered;
    }
    public int exportBulk(UUID id,String medium,String item,long price,int amount,boolean simulate){
        if(amount<=0||price<=0||price>1000000)return 0;
        String k=key(id)+":"+medium+":"+item;var r=bulkTrade.getCompound(k);
        long value=Math.max(0,Math.min(999,r.getLong("fraction")))+price*amount;
        long coins=value/1000;
        if(balance(id)>Long.MAX_VALUE-coins)return 0;
        if(!simulate){
            if(coins>0)credit(id,coins);
            int volume=Math.max(0,Math.min(999,r.getInt("volume")))+amount;
            int units=volume/1000;
            r.putLong("fraction",value%1000);r.putInt("volume",volume%1000);
            bulkTrade.put(k,r);
            if(units>0){recordExport(medium+":"+item,units,currentDay);}
            if(medium.equals("chemical"))megaSupply(id,item,amount,true);
            if(medium.equals("fluid")){
                int index=rushIndex(id);long accepted=rushDeadline(id);
                if(index>=0&&index<RushContracts.ORDERS.size()&&currentDay<accepted){
                    var order=RushContracts.ORDERS.get(index);
                    if(order.fluid()&&order.item().equals(item)){
                        var project=rushState(id);
                        int rest=project.getInt("fluidRemainder")+amount;
                        project.putInt("fluidRemainder",rest%1000);rush.put(key(id),project);
                        if(rest>=1000)recordRush(id,item,rest/1000,true);
                    }
                }
            }
            setDirty();
        }
        return amount;
    }
    public int affordableImport(UUID id,long price,int count){return ImportPolicy.affordable(balance(id),ImportPolicy.RESERVES[reserveIndex(id)],ImportPolicy.BUDGETS[budgetIndex(id)],importSpent(id),price,count);}
    public boolean payImport(UUID id,long price,int count){return payImportCost(id,price,count,true);}
    public boolean payFluidImport(UUID id,long price,int count){return payImportCost(id,price,count,false);}
    private boolean payImportCost(UUID id,long price,int count,boolean items){
        if(count<=0||affordableImport(id,price,count)!=count)return false;
        long cost=price*count;
        if(!debit(id,cost))return false;
        var row=new CompoundTag();row.putLong("day",currentDay);row.putLong("spent",FinanceMath.add(importSpent(id),cost));importLedger.put(key(id),row);
        if(items)recordImport(id,count);setDirty();return true;
    }
    private final java.util.Map<String,Long> previousPower=new java.util.HashMap<>();
    private long powerSampleTick=Long.MIN_VALUE;
    public long recentPower(UUID id,long now){
        rotatePower(now);return previousPower.getOrDefault(key(id),0L);
    }
    private void rotatePower(long now){
        if(powerSampleTick==now)return;
        previousPower.clear();
        if(powerSampleTick!=Long.MIN_VALUE&&now==powerSampleTick+1)previousPower.putAll(used);
        used.clear();powerSampleTick=now;tick=now;
    }
    private CompoundTag exchangeLots=new CompoundTag();
    public ExchangeLots exchange(){return new ExchangeLots(exchangeLots);}
    private CompoundTag resourceOffers=new CompoundTag();
    private CompoundTag supplyIndex=new CompoundTag(), supplyDelivered=new CompoundTag(), exportedItems=new CompoundTag(), importedItems=new CompoundTag();
    public int supplyIndex(UUID id){return Math.max(0,Math.min(SupplyContracts.ORDERS.size(),supplyIndex.getInt(key(id))));}
    public long supplyDelivered(UUID id){return supplyDelivered.getLong(key(id));}
    public long exportedItems(UUID id){return exportedItems.getLong(key(id));}
    public long importedItems(UUID id){return importedItems.getLong(key(id));}
    private CompoundTag technologies=new CompoundTag(), researchProjects=new CompoundTag();
    private long researchTick;
    public int technologyMask(UUID id){
        var r=researchProjects.getCompound(key(id));
        if(r.contains("node")&&researchTick>=r.getLong("finish")&&r.getLong("labEnergy")>=Technology.FE[r.getInt("node")]){
            int n=r.getInt("node");
            if(n>=0&&n<Technology.NODES.size())technologies.putInt(key(id),technologies.getInt(key(id))|Technology.bit(n));
            researchProjects.remove(key(id));setDirty();
        }
        return technologies.getInt(key(id))&((1<<Technology.NODES.size())-1);
    }
    public boolean technologyAllowed(UUID id,String item){return !skyblockEnabled||Technology.allowed(technologyMask(id),item);}
    public int researchNode(UUID id){technologyMask(id);var r=researchProjects.getCompound(key(id));return r.contains("node")?r.getInt("node"):-1;}
    public long researchSeconds(UUID id){return researchNode(id)<0?0:Math.max(0,(researchProjects.getCompound(key(id)).getLong("finish")-researchTick+19)/20);}
    public long researchEnergyLeft(UUID id){return researchNode(id)<0?0:Math.max(0,Technology.FE[researchNode(id)]-researchProjects.getCompound(key(id)).getLong("labEnergy"));}
    private final java.util.Map<String,Integer> labUsed=new java.util.HashMap<>();
    private long labTick=Long.MIN_VALUE;
    public int receiveResearch(UUID id,int requested,boolean simulate){
        int n=researchNode(id);if(n<0||requested<=0)return 0;
        if(labTick!=researchTick){labUsed.clear();labTick=researchTick;}
        String k=key(id);int limit=(int)Economy.gridLimit(tier(id));
        int accepted=(int)Math.min(researchEnergyLeft(id),Math.min(requested,Math.max(0,limit-labUsed.getOrDefault(k,0))));
        if(accepted>0&&!simulate){var r=researchProjects.getCompound(k);r.putLong("labEnergy",r.getLong("labEnergy")+accepted);researchProjects.put(k,r);labUsed.merge(k,accepted,Integer::sum);setDirty();}
        return accepted;
    }
    public boolean study(UUID id,int n){
        if(!skyblockEnabled||mode==Mode.UNSET||n<0||n>=Technology.NODES.size()||researchNode(id)>=0)return false;
        int mask=technologyMask(id);var t=Technology.NODES.get(n);
        if(Technology.unlocked(mask,n)||(mask&t.prerequisites())!=t.prerequisites()||license(id)<t.license()||!debit(id,t.price()))return false;
        var r=new CompoundTag();r.putInt("node",n);r.putLong("finish",researchTick+20L*Technology.SECONDS[n]);r.putLong("labEnergy",0);researchProjects.put(key(id),r);setDirty();return true;
    }
    public void testTechnology(UUID id,boolean all){researchProjects.remove(key(id));technologies.putInt(key(id),all?(1<<Technology.NODES.size())-1:0);setDirty();}
    private CompoundTag rush=new CompoundTag();
    private CompoundTag rushState(UUID id){return rush.getCompound(key(id));}
    public int rushIndex(UUID id){var r=rushState(id);return r.contains("index")?r.getInt("index"):-1;}
    public long rushDelivered(UUID id){return rushState(id).getLong("delivered");}
    public long rushDeadline(UUID id){return rushState(id).getLong("deadline");}
    public long rushCompleted(UUID id){return rushState(id).getLong("completed");}
    public int rushOffer(UUID id){return RushContracts.offer(currentDay,license(id));}
    public boolean rushAvailable(UUID id){var r=rushState(id);return rushIndex(id)<0&&rushOffer(id)>=0&&(!r.contains("accepted")||r.getLong("accepted")!=currentDay);}
    public boolean acceptRush(UUID id){
        if(!rushAvailable(id))return false;
        int n=rushOffer(id);var o=RushContracts.ORDERS.get(n);var r=rushState(id);
        var loc=net.minecraft.resources.ResourceLocation.parse(o.item());
        if(o.fluid()?net.minecraft.core.registries.BuiltInRegistries.FLUID.get(loc)==net.minecraft.world.level.material.Fluids.EMPTY:net.minecraft.core.registries.BuiltInRegistries.ITEM.get(loc)==net.minecraft.world.item.Items.AIR)return false;
        r.putInt("index",n);r.putLong("delivered",0);r.putInt("fluidRemainder",0);r.putLong("accepted",currentDay);r.putLong("deadline",currentDay+o.days());rush.put(key(id),r);setDirty();return true;
    }
    public void recordRush(UUID id,String item,int count,boolean fluid){
        int n=rushIndex(id);if(n<0||n>=RushContracts.ORDERS.size()||currentDay>=rushDeadline(id))return;
        var o=RushContracts.ORDERS.get(n);if(o.fluid()!=fluid||!o.item().equals(item)||license(id)<o.license())return;
        var r=rushState(id);r.putLong("delivered",RushContracts.advance(rushDelivered(id),count,o.amount()));rush.put(key(id),r);setDirty();
    }
    public boolean claimRush(UUID id){
        int n=rushIndex(id);if(n<0||n>=RushContracts.ORDERS.size()||currentDay>=rushDeadline(id))return false;
        var o=RushContracts.ORDERS.get(n);if(rushDelivered(id)<o.amount()||balance(id)>Long.MAX_VALUE-o.bonus())return false;
        var r=rushState(id);credit(id,o.bonus());r.remove("index");r.putLong("completed",FinanceMath.add(rushCompleted(id),1));rush.put(key(id),r);setDirty();return true;
    }
    public boolean clearRush(UUID id){if(rushIndex(id)<0)return false;var r=rushState(id);r.remove("index");rush.put(key(id),r);setDirty();return true;}
    public void recordSupply(UUID id,String item,int count){
        megaSupply(id,item,count,false);
        if(count<=0)return;
        recordRush(id,item,count,false);
        String k=key(id);exportedItems.putLong(k,FinanceMath.add(exportedItems(id),count));
        int i=supplyIndex(id);
        if(i<SupplyContracts.ORDERS.size()){
            var order=SupplyContracts.ORDERS.get(i);
            if(order.item().equals(item)&&license(id)>=order.license())
                supplyDelivered.putLong(k,SupplyContracts.advance(supplyDelivered(id),order.count(),count));
        }
        setDirty();
    }
    public void recordImport(UUID id,int count){
        if(count>0){importedItems.putLong(key(id),FinanceMath.add(importedItems(id),count));setDirty();}
    }
    public boolean claimSupply(UUID id){
        int i=supplyIndex(id);if(i>=SupplyContracts.ORDERS.size())return false;
        var order=SupplyContracts.ORDERS.get(i);
        if(license(id)<order.license()||supplyDelivered(id)<order.count()||balance(id)>Long.MAX_VALUE-order.bonus())return false;
        credit(id,order.bonus());supplyIndex.putInt(key(id),i+1);supplyDelivered.putLong(key(id),0);setDirty();return true;
    }
    public boolean listResource(UUID seller,UUID buyer,String item,int count,long price,long now){
        if(!allied(seller,buyer)||count<1||count>64||price<1||price>1000000000L||item.length()>256)return false;
        var offer=new CompoundTag();offer.putString("item",item);offer.putInt("count",count);offer.putLong("price",price);offer.putLong("expires",now+12000);
        resourceOffers.put(inviteKey(seller,buyer),offer);setDirty();return true;
    }
    public CompoundTag resourceOffer(UUID seller,UUID buyer,long now){
        var offer=resourceOffers.getCompound(inviteKey(seller,buyer));
        return allied(seller,buyer)&&offer.contains("expires")&&offer.getLong("expires")>=now?offer.copy():new CompoundTag();
    }
    public boolean removeResourceOffer(UUID seller,UUID buyer){
        String k=inviteKey(seller,buyer);if(!resourceOffers.contains(k))return false;
        resourceOffers.remove(k);setDirty();return true;
    }
    public long day(){return currentDay;}
    public long daily(UUID id,int ago,boolean incoming){return ago<0||ago>=DailyLedger.DAYS?0:DailyLedger.read(history,key(id),currentDay-ago,incoming);}
    public boolean grant(UUID owner,UUID guest,boolean allow){
        if(!allied(owner,guest)||island(owner)<0)return false;
        String k=inviteKey(owner,guest);if(allow)access.putBoolean(k,true);else access.remove(k);setDirty();return true;
    }
    public boolean mayVisit(UUID owner,UUID guest){return allied(owner,guest)&&access.getBoolean(inviteKey(owner,guest));}
    public boolean offerPayment(UUID payer,UUID recipient,long amount,long now){
        if(!allied(payer,recipient)||amount<=0||amount>1000000000L)return false;
        var order=new CompoundTag();order.putLong("amount",amount);order.putLong("expires",now+12000);
        orders.put(inviteKey(payer,recipient),order);setDirty();return true;
    }
    public boolean acceptPayment(UUID payer,UUID recipient,long now){
        String k=inviteKey(payer,recipient);var order=orders.getCompound(k);
        if(!allied(payer,recipient)||!orders.contains(k)||order.getLong("expires")<now)return false;
        if(!transfer(payer,recipient,order.getLong("amount")))return false;
        orders.remove(k);setDirty();return true;
    }
    public boolean cancelPayment(UUID payer,UUID recipient){
        String k=inviteKey(payer,recipient);if(!orders.contains(k))return false;
        orders.remove(k);setDirty();return true;
    }
    private CompoundTag income=new CompoundTag(), expenses=new CompoundTag(), names=new CompoundTag(), partners=new CompoundTag(), invitations=new CompoundTag();
    public long income(UUID id){return income.getLong(key(id));}
    public long expenses(UUID id){return expenses.getLong(key(id));}
    public long net(UUID id){return FinanceMath.net(income(id),expenses(id));}
    public String companyName(UUID id){
        String n=names.getString(key(id));return n.isBlank()?"Company "+key(id).substring(0,Math.min(8,key(id).length())):n;
    }
    public boolean rename(UUID id,String name){
        if(mode==Mode.UNSET||name==null||name.isBlank()||name.length()>32||name.codePoints().anyMatch(Character::isISOControl))return false;
        names.putString(key(id),name.strip());setDirty();return true;
    }
    private String pair(UUID a,UUID b){return a.compareTo(b)<0?a+":"+b:b+":"+a;}
    private String inviteKey(UUID a,UUID b){return a+":"+b;}
    public boolean allied(UUID a,UUID b){return mode==Mode.FREE_MARKET&&!a.equals(b)&&partners.getBoolean(pair(a,b));}
    public boolean invite(UUID from,UUID to,long now){
        if(mode!=Mode.FREE_MARKET||from.equals(to)||allied(from,to))return false;
        invitations.putLong(inviteKey(from,to),now+12000);setDirty();return true;
    }
    public boolean invited(UUID from,UUID to,long now){
        String k=inviteKey(from,to);return mode==Mode.FREE_MARKET&&invitations.contains(k)&&invitations.getLong(k)>=now;
    }
    public boolean accept(UUID from,UUID to,long now){
        if(mode!=Mode.FREE_MARKET||from.equals(to))return false;
        String k=inviteKey(from,to);
        if(!invitations.contains(k)||invitations.getLong(k)<now)return false;
        invitations.remove(k);invitations.remove(inviteKey(to,from));partners.putBoolean(pair(from,to),true);setDirty();return true;
    }
    public boolean revoke(UUID a,UUID b){
        if(!allied(a,b))return false;
        partners.remove(pair(a,b));resourceOffers.remove(inviteKey(a,b));resourceOffers.remove(inviteKey(b,a));access.remove(inviteKey(a,b));access.remove(inviteKey(b,a));orders.remove(inviteKey(a,b));orders.remove(inviteKey(b,a));invitations.remove(inviteKey(a,b));invitations.remove(inviteKey(b,a));setDirty();return true;
    }
    public record Ranking(String name,long balance,long energy){}
    public java.util.List<Ranking> ranking(){
        var rows=new java.util.ArrayList<Ranking>();
        for(String k:balances.getAllKeys()){
            String name=names.getString(k);if(name.isBlank())name="Company "+k.substring(0,Math.min(8,k.length()));
            rows.add(new Ranking(name,balances.getLong(k),statistics.getLong(k)));
        }
        rows.sort(java.util.Comparator.comparingLong(Ranking::balance).reversed().thenComparing(Ranking::name));
        return java.util.List.copyOf(rows);
    }
    private CompoundTag quests=new CompoundTag(), kits=new CompoundTag();
    public int questIndex(UUID id){return quests.getInt(key(id));}
    public boolean claimQuest(UUID id){
        int i=questIndex(id);if(i<0||i>=Milestones.QUESTS.size())return false;
        var q=Milestones.QUESTS.get(i);
        if(totalEnergy(id)<q.fe()||license(id)<q.license()||balance(id)>Long.MAX_VALUE-q.reward())return false;
        credit(id,q.reward());quests.putInt(key(id),i+1);setDirty();return true;
    }
    public boolean claimKit(UUID id){
        if(kits.getBoolean(key(id)))return false;
        kits.putBoolean(key(id),true);setDirty();return true;
    }
    private CompoundTag research=new CompoundTag(), land=new CompoundTag();
    public int researchLevel(UUID id,int track){return Math.max(0,Math.min(3,research.getInt(key(id)+":"+track)));}
    public int researchRate(UUID id,int track){return Research.TRACKS.get(track).rate(researchLevel(id,track));}
    public boolean researchUpgrade(UUID id,int track){
        if(track<0||track>=Research.TRACKS.size()||mode==Mode.UNSET)return false;
        int n=researchLevel(id,track);var t=Research.TRACKS.get(track);
        if(n>=3||license(id)<t.license()+n||!debit(id,t.cost(n)))return false;
        research.putInt(key(id)+":"+track,n+1);setDirty();return true;
    }
    public int landLevel(UUID id){return Math.max(0,Math.min(3,land.getInt(key(id))));}
    public int landRadius(UUID id){return Research.RADII[landLevel(id)];}
    public boolean expandLand(UUID id){
        int n=landLevel(id)+1;
        if(!skyblockEnabled||island(id)<0||n>=Research.RADII.length||license(id)<n||!debit(id,Research.LAND_COST[n]))return false;
        land.putInt(key(id),n);setDirty();return true;
    }
    private CompoundTag oreLevels=new CompoundTag();
    public int oreLevel(UUID id){return Math.max(1,Math.min(5,oreLevels.getInt(key(id))));}
    public boolean upgradeOre(UUID id){
        int next=oreLevel(id);
        if(!skyblockEnabled||island(id)<0||next>=5||license(id)<OreProgression.LICENSE[next]||!debit(id,OreProgression.COST[next]))return false;
        oreLevels.putInt(key(id),next+1);setDirty();return true;
    }
    private CompoundTag islands=new CompoundTag();
    private int nextIsland=0;
    private boolean skyblockEnabled=false;
    public boolean skyblockEnabled(){return skyblockEnabled;}
    public void enableSkyblock(){skyblockEnabled=true;setDirty();}
    public int island(UUID id){String k=key(id);return islands.contains(k)?islands.getInt(k):-1;}
    public int nextIslandIndex(){return nextIsland;}
    public boolean canInteract(UUID player,int x,int z){
        if(mode==Mode.UNSET)return true;
        int col=Math.floorDiv(x+IslandLayout.SPACING/2,IslandLayout.SPACING);
        int row=Math.floorDiv(z+IslandLayout.SPACING/2,IslandLayout.SPACING);
        if(col<0||col>=100||row<0||row>=100)return !skyblockEnabled;
        int index=row*100+col;
        if(!skyblockEnabled)return true;
        if(index>=nextIsland||island(player)!=index)return false;
        var center=IslandLayout.center(index);int radius=landRadius(player);
        return Math.abs((long)x-center.x())<=radius&&Math.abs((long)z-center.z())<=radius;
    }
    public int reserveIsland(UUID id){
        int old=island(id);if(old>=0)return old;
        if(nextIsland>=10000)throw new IllegalStateException("Island limit");
        int n=nextIsland++;islands.putInt(key(id),n);setDirty();return n;
    }
    public int license(UUID id){return Math.max(0,Math.min(Progression.count()-1,licenses.getInt(key(id))));}
    public boolean unlock(UUID id){
        int next=license(id)+1;
        if(next>=Progression.count())return false;
        var stage=Progression.stage(next);
        if(totalEnergy(id)<stage.requiredFE()||!debit(id,stage.price()))return false;
        licenses.putInt(key(id),next);setDirty();return true;
    }
    public long debt(UUID id){return debts.getLong(key(id));}
    public boolean borrow(UUID id,long amount){
        if(amount<=0||amount>Progression.loanLimit(license(id))||debt(id)!=0||balance(id)>Long.MAX_VALUE-amount)return false;
        debts.putLong(key(id),Progression.repayment(amount));credit(id,amount);setDirty();return true;
    }
    public boolean repay(UUID id,long amount){
        if(amount<=0||amount>debt(id)||!debit(id,amount))return false;
        debts.putLong(key(id),debt(id)-amount);setDirty();return true;
    }
    public int contractIndex(UUID id){return contracts.getInt(key(id));}
    public long contractProgress(UUID id){return Math.max(0,totalEnergy(id)-starts.getLong(key(id)));}
    public boolean claimContract(UUID id){
        int i=contractIndex(id);if(i>=5)return false;
        var c=Progression.contract(i);
        if(license(id)<c.requiredLevel()||contractProgress(id)<c.requiredFE()||balance(id)>Long.MAX_VALUE-c.bonus())return false;
        credit(id,c.bonus());contracts.putInt(key(id),i+1);starts.putLong(key(id),totalEnergy(id));setDirty();return true;
    }
    public long marketVolume(String item){return currentDay==marketDay?volume.getLong(item):0;}
    public long quoteExport(String item,long base,long day){
        return Progression.exportPrice(MarketEvents.quote(item,base,day),day==marketDay?volume.getLong(item):0);
    }
    public void recordExport(String item,int count,long day){
        if(day!=marketDay){marketDay=day;volume=new CompoundTag();}
        volume.putLong(item,Math.min(1000000,volume.getLong(item)+count));setDirty();
    }
    private final java.util.Map<String,Long> used = new java.util.HashMap<>();
    private long tick = Long.MIN_VALUE;
    private static final long[] UPGRADE = {5000,50000,500000,5000000};
    public int tier(UUID player) { return Math.max(1,Math.min(5,tiers.getInt(key(player)))); }
    public boolean upgrade(UUID player) {
        int tier=tier(player);
        if(tier>=5 || license(player)<tier || !debit(player,UPGRADE[tier-1])) return false;
        tiers.putInt(key(player),tier+1); setDirty(); return true;
    }
    public int receive(UUID owner,int request,long now,boolean simulate) {
        if(mode==Mode.UNSET || request<=0) return 0;
        String k=key(owner);
        rotatePower(now);
        long allowed=Math.max(0,Economy.gridLimit(tier(owner))-used.getOrDefault(k,0L));
        int accepted=(int)Math.min(request,allowed);
        if(accepted==0) return 0;
        var settlement=Economy.settle(accepted,energy.getLong(k));
        if(settlement.coins()>0 && balance(owner)>Long.MAX_VALUE-settlement.coins()) return 0;
        if(!simulate) {
            if(settlement.coins()>0) credit(owner,settlement.coins());
            energy.putLong(k,settlement.remainderFE());
            used.merge(k,(long)accepted,Long::sum);
            long previous=statistics.getLong(k);
            statistics.putLong(k,previous>Long.MAX_VALUE-accepted?Long.MAX_VALUE:previous+accepted);
            setDirty();
        }
        return accepted;
    }
    public long totalEnergy(UUID owner) { return statistics.getLong(key(owner)); }
    public boolean transfer(UUID from,UUID to,long amount) {
        if(mode!=Mode.FREE_MARKET || amount<=0 || from.equals(to)) return false;
        if(balance(to)>Long.MAX_VALUE-amount || !debit(from,amount)) return false;
        credit(to,amount); return true;
    }
    public static WorldEconomy get(MinecraftServer server) {
        var data=server.overworld().getDataStorage().computeIfAbsent(
            new SavedData.Factory<>(WorldEconomy::new, WorldEconomy::load), "energy_tycoon_economy");
        data.researchTick=server.overworld().getGameTime();data.currentDay=data.researchTick/24000;return data;
    }
    public static WorldEconomy load(CompoundTag tag, HolderLookup.Provider provider) {
        WorldEconomy data = new WorldEconomy();
        data.mode = Mode.valueOf(tag.getString("mode"));
        data.balances = tag.getCompound("balances").copy();
        data.energy=tag.getCompound("energy").copy(); data.tiers=tag.getCompound("tiers").copy(); data.statistics=tag.getCompound("statistics").copy();
        data.licenses=tag.getCompound("licenses").copy();data.debts=tag.getCompound("debts").copy();data.contracts=tag.getCompound("contracts").copy();data.starts=tag.getCompound("starts").copy();data.volume=tag.getCompound("volume").copy();data.marketDay=tag.getLong("marketDay");data.history=tag.getCompound("history").copy();data.resourceOffers=tag.getCompound("resourceOffers").copy();data.merchantPurchases=tag.getCompound("merchantPurchases").copy();data.supplyIndex=tag.getCompound("supplyIndex").copy();data.supplyDelivered=tag.getCompound("supplyDelivered").copy();data.exportedItems=tag.getCompound("exportedItems").copy();data.importedItems=tag.getCompound("importedItems").copy();data.importReserve=tag.getCompound("importReserve").copy();data.importBudget=tag.getCompound("importBudget").copy();data.importLedger=tag.getCompound("importLedger").copy();data.access=tag.getCompound("access").copy();data.orders=tag.getCompound("orders").copy();data.income=tag.getCompound("income").copy();data.expenses=tag.getCompound("expenses").copy();data.names=tag.getCompound("names").copy();data.partners=tag.getCompound("partners").copy();data.invitations=tag.getCompound("invitations").copy();data.quests=tag.getCompound("quests").copy();data.kits=tag.getCompound("kits").copy();data.islands=tag.getCompound("islands").copy();data.nextIsland=tag.getInt("nextIsland");data.skyblockEnabled=tag.getBoolean("skyblockEnabled");
        data.research=tag.getCompound("research").copy();data.land=tag.getCompound("land").copy();
        data.exchangeLots=tag.getCompound("exchangeLots").copy();
        data.insurance=tag.getCompound("insurance").copy();
        data.mega=tag.getCompound("mega").copy();
        data.bulkTrade=tag.getCompound("bulkTrade").copy();
        data.technologies=tag.getCompound("technologies").copy();data.researchProjects=tag.getCompound("researchProjects").copy();
        data.rush=tag.getCompound("rush").copy();
        data.reputation=tag.getCompound("reputation").copy();
        data.oreLevels=tag.getCompound("oreLevels").copy();
        return data;
    }
    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putString("mode", mode.name());
        tag.put("balances", balances.copy());
        tag.put("energy",energy.copy()); tag.put("tiers",tiers.copy()); tag.put("statistics",statistics.copy());
        tag.put("licenses",licenses.copy());tag.put("debts",debts.copy());tag.put("contracts",contracts.copy());tag.put("starts",starts.copy());tag.put("volume",volume.copy());tag.putLong("marketDay",marketDay);tag.put("history",history.copy());tag.put("resourceOffers",resourceOffers.copy());tag.put("merchantPurchases",merchantPurchases.copy());tag.put("supplyIndex",supplyIndex.copy());tag.put("supplyDelivered",supplyDelivered.copy());tag.put("exportedItems",exportedItems.copy());tag.put("importedItems",importedItems.copy());tag.put("importReserve",importReserve.copy());tag.put("importBudget",importBudget.copy());tag.put("importLedger",importLedger.copy());tag.put("access",access.copy());tag.put("orders",orders.copy());tag.put("income",income.copy());tag.put("expenses",expenses.copy());tag.put("names",names.copy());tag.put("partners",partners.copy());tag.put("invitations",invitations.copy());tag.put("quests",quests.copy());tag.put("kits",kits.copy());tag.put("islands",islands.copy());tag.putInt("nextIsland",nextIsland);tag.putBoolean("skyblockEnabled",skyblockEnabled);
        tag.put("research",research.copy());tag.put("land",land.copy());
        tag.put("exchangeLots",exchangeLots.copy());
        tag.put("insurance",insurance.copy());
        tag.put("mega",mega.copy());
        tag.put("bulkTrade",bulkTrade.copy());
        tag.put("technologies",technologies.copy());tag.put("researchProjects",researchProjects.copy());
        tag.put("rush",rush.copy());
        tag.put("reputation",reputation.copy());
        tag.put("oreLevels",oreLevels.copy());
        return tag;
    }
    // Administrative test helpers: only called from permission-gated commands.
    public void testBalance(UUID id,long amount){balances.putLong(key(id),Math.max(0,amount));setDirty();}
    public void testLicense(UUID id,int level){licenses.putInt(key(id),Math.max(0,Math.min(Progression.count()-1,level)));setDirty();}
    public void testTier(UUID id,int level){tiers.putInt(key(id),Math.max(1,Math.min(5,level)));setDirty();}
    public void testEnergy(UUID id,long amount){statistics.putLong(key(id),Math.max(0,amount));energy.remove(key(id));setDirty();}
    public void testMerchants(UUID id){merchantPurchases.remove(key(id));setDirty();}
    public void testDebt(UUID id){debts.remove(key(id));setDirty();}
    public void testContracts(UUID id){contracts.remove(key(id));starts.remove(key(id));supplyIndex.remove(key(id));supplyDelivered.remove(key(id));quests.remove(key(id));setDirty();}
    public Mode mode() { return mode; }
    public boolean choose(Mode requested) {
        if (mode != Mode.UNSET || requested == Mode.UNSET) return false;
        mode = requested; setDirty(); return true;
    }
    private String key(UUID player) {
        if (mode == Mode.UNSET) throw new IllegalStateException("Select world mode first");
        return mode == Mode.COOPERATIVE ? "shared" : player.toString();
    }
    public long balance(UUID player) {
        String key = key(player);
        if (!balances.contains(key)) { balances.putLong(key, Economy.STARTING_BALANCE); setDirty(); }
        return balances.getLong(key);
    }
    public boolean debit(UUID player, long amount) {
        if (amount <= 0) throw new IllegalArgumentException("amount");
        long balance = balance(player);
        if (balance < amount) return false;
        balances.putLong(key(player), balance - amount); expenses.putLong(key(player),FinanceMath.add(expenses(player),amount));DailyLedger.record(history,key(player),currentDay,amount,false); setDirty(); return true;
    }
    public void credit(UUID player, long amount) {
        if (amount <= 0) throw new IllegalArgumentException("amount");
        balances.putLong(key(player), Math.addExact(balance(player), amount)); income.putLong(key(player),FinanceMath.add(income(player),amount));DailyLedger.record(history,key(player),currentDay,amount,true); setDirty();
    }
}
