package org.healthyforjerkoff;

import java.io.*;
import java.time.LocalDate;
import java.util.*;

/** All amounts are integer coins. Operations validate before mutating state. */
public final class Engine implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final class Config implements Serializable {
        private static final long serialVersionUID = 1L;
        public int price = 60, bankRate = 20, bankDays = 7;
        public boolean bank = true;
        public LinkedHashMap<String,Integer> habits = new LinkedHashMap<>();
        public Config() { habits.put("运动 30 分钟",10); habits.put("完成饮食目标",10); habits.put("睡够 7 小时",10); }
        public Config copy() {
            Config c = new Config(); c.price=price;
            c.bankRate=bankRate; c.bankDays=bankDays; c.bank=bank;
            c.habits=new LinkedHashMap<>(habits); return c;
        }
        public void validate() {
            require(price>0 && price<=100000, "价格超出范围");
            require(bankRate>=0 && bankRate<=1000 && bankDays>0 && bankDays<=365,"银行参数超出范围");
            require(!habits.isEmpty() && habits.size()<=30,"请设置 1–30 个健康事件");
            for (Map.Entry<String,Integer> h:habits.entrySet())
                require(!h.getKey().trim().isEmpty() && h.getKey().length()<=80 && !h.getKey().contains("|") && h.getValue()>0 && h.getValue()<=100000,"健康事件或奖励无效");
        }
    }
    public static final class Loan implements Serializable {
        private static final long serialVersionUID = 1L;
        public String id=UUID.randomUUID().toString();
        public boolean shark, counted;
        public long principal, interest;
        public LocalDate due;
        public long remaining() { return principal+interest; }
    }
    public static final class Deposit implements Serializable {
        private static final long serialVersionUID = 1L;
        public long principal;
        public LocalDate due;
        public boolean paid;
    }
    public Config config=new Config();
    public LocalDate lastSeen;
    public long cash=0, round=0, historical=0, threshold=60;
    public long purchases=0, earned=0, spent=0, borrowed=0, interestPaid=0;
    public int bankLate=0, statsVersion=0;
    public List<Loan> loans=new ArrayList<>();
    public List<Deposit> deposits=new ArrayList<>();
    public Set<String> checks=new HashSet<>(), titles=new LinkedHashSet<>();
    public List<String> ledger=new ArrayList<>();
    public List<Double> dailyCompletion=new ArrayList<>();
    public Engine(LocalDate today) { lastSeen=today; }
    private void readObject(ObjectInputStream in) throws IOException,ClassNotFoundException {
        in.defaultReadObject();
        if(config==null)config=new Config();
        if(loans==null)loans=new ArrayList<>();
        if(deposits==null)deposits=new ArrayList<>();
        if(checks==null)checks=new HashSet<>();
        if(titles==null)titles=new LinkedHashSet<>();
        if(ledger==null)ledger=new ArrayList<>();
        if(dailyCompletion==null)dailyCompletion=new ArrayList<>();
        if(statsVersion==0) { recomputeStats(); statsVersion=1; }
    }
    static void require(boolean valid,String message) { if(!valid) throw new IllegalArgumentException(message); }
    void log(LocalDate day,String text) { ledger.add(day+"  "+text); }
    public boolean overdue(Loan l,LocalDate day) { return l.remaining()>0 && !day.isBefore(l.due); }
    public boolean bankBlocked(LocalDate day) { return loans.stream().anyMatch(l->!l.shark && overdue(l,day)); }
    public long limit() {
        double average=dailyCompletion.stream().skip(Math.max(0,dailyCompletion.size()-28)).mapToDouble(x->x).average().orElse(0);
        return (long)config.price*(bankLate>0?1:average>=0.8?4:2);
    }
    public long availableCredit() { return Math.max(0,limit()-loans.stream().filter(l->!l.shark).mapToLong(Loan::remaining).sum()); }
    public void advance(LocalDate day) {
        require(!day.isBefore(lastSeen),"设备日期早于上次记录，请校准日期");
        for(LocalDate completed=lastSeen;completed.isBefore(day);completed=completed.plusDays(1)) {
            LocalDate completedDay=completed;
            long count=checks.stream().filter(k->checkOnDay(k,completedDay)).count();
            dailyCompletion.add(Math.min(1.0,(double)count/config.habits.size()));
            if(dailyCompletion.size()>28)dailyCompletion.remove(0);
        }
        LocalDate cursor=lastSeen;
        while(!cursor.isAfter(day)) {
            for(Deposit d:deposits) if(!d.paid && !cursor.isBefore(d.due)) {
                cash=Math.addExact(cash,d.principal+d.principal/20); d.paid=true; log(cursor,"定期到期 +"+(d.principal+d.principal/20));
            }
            for(Loan l:loans) if(!l.counted && overdue(l,cursor)) {
                l.counted=true;
                if(l.shark) { if(round==0) threshold=config.price; round=Math.addExact(round,l.remaining()); historical=Math.addExact(historical,l.remaining()); }
                else { bankLate++; titles.add("老赖"); }
                log(cursor,(l.shark?"高利贷":"银行贷款")+"逾期 "+l.remaining());
            }
            String title=sharkTitle(); if(!title.isEmpty()) titles.add(title);
            cursor=cursor.plusDays(1);
        }
        lastSeen=day;
    }
    public String sharkTitle() {
        String[] names={"导哥对你很欣慰","戒哥对你很失望","不🦌会死吗","死了也要🦌"};
        String result=""; for(int i=0;i<4;i++) if(round>=threshold*(1L<<i)) result=names[i]; return result;
    }
    public void check(String habit,LocalDate day) {
        advance(day); require(config.habits.containsKey(habit),"健康事件不存在");
        String key=day+"|"+habit; require(!checked(habit,day),"今天已经打卡");
        long reward=config.habits.get(habit); long next=Math.addExact(cash,reward); checks.add(key); cash=next; earned=Math.addExact(earned,reward); log(day,habit+" +"+reward);
    }
    private boolean checkMatches(String key,String habit,LocalDate day) {
        return key.equals(day+"|"+habit) || key.endsWith("|"+day+"|"+habit);
    }
    private boolean checkOnDay(String key,LocalDate day) {
        return key.startsWith(day+"|") || key.contains("|"+day+"|");
    }
    public boolean checked(String habit,LocalDate day) { return checks.stream().anyMatch(k->checkMatches(k,habit,day)); }
    private static long amountAfter(String text,char sign) {
        int at=text.lastIndexOf(sign);
        if(at<0 || at+1>=text.length())return 0;
        long value=0;
        for(int i=at+1;i<text.length();i++) {
            char c=text.charAt(i);
            if(c<'0' || c>'9')break;
            value=value*10+(c-'0');
        }
        return value;
    }
    private void recomputeStats() {
        purchases=0;earned=0;spent=0;borrowed=0;interestPaid=0;
        if(ledger==null)return;
        for(String entry:ledger) {
            try {
                int sep=entry.indexOf("  ");
                if(sep<0)continue;
                String text=entry.substring(sep+2);
                if(text.startsWith("购买一次")) { purchases++;spent=Math.addExact(spent,amountAfter(text,'−')); }
                else if(text.contains("放款")) borrowed=Math.addExact(borrowed,amountAfter(text,'+'));
                else if(text.startsWith("主动还款")) {
                    int at=text.indexOf("（利息 ");
                    if(at>=0) {
                        int end=text.indexOf('）',at);
                        if(end>at) interestPaid=Math.addExact(interestPaid,Long.parseLong(text.substring(at+4,end).trim()));
                    }
                }
                else if(text.startsWith("定期到期") || text.startsWith("存入定期") || text.contains("结算")
                        || text.contains("结转") || text.contains("逾期")) { /* non-earning events */ }
                else earned=Math.addExact(earned,amountAfter(text,'+'));
            } catch(RuntimeException ignored) { /* skip malformed legacy lines */ }
        }
    }
    public void buy(LocalDate day) { advance(day); require(cash>=config.price,"金额不足"); cash-=config.price; purchases++; spent=Math.addExact(spent,config.price); log(day,"购买一次 🦌 −"+config.price); }
    public void borrow(boolean shark,long amount,LocalDate day) {
        advance(day); require(amount>0 && amount<=Long.MAX_VALUE/1001,"借款金额无效");
        long interest=(amount*(shark?100:config.bankRate)+99)/100;
        long next=Math.addExact(cash,amount);
        require(shark || (config.bank && !bankBlocked(day)),"银行贷款暂停");
        require(shark || amount+interest<=availableCredit(),"超出银行可用额度");
        Loan l=new Loan(); l.shark=shark;l.principal=amount;l.interest=interest;l.due=day.plusDays(shark?7:config.bankDays);
        loans.add(l);cash=next;borrowed=Math.addExact(borrowed,amount);log(day,(shark?"高利贷":"银行放款")+" +"+amount);
    }
    public void repay(String id,long amount,LocalDate day) {
        advance(day); Loan l=loans.stream().filter(x->x.id.equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("贷款不存在"));
        require(amount>0 && amount<=cash && amount<=l.remaining(),"还款金额超过余额或欠款");
        long interest=Math.min(amount,l.interest);l.interest-=interest;l.principal-=amount-interest;cash-=amount;interestPaid=Math.addExact(interestPaid,interest);
        log(day,"主动还款 −"+amount+"（利息 "+interest+"）");
        if(loans.stream().noneMatch(x->x.shark && overdue(x,day))) round=0;
    }
    public void deposit(long amount,LocalDate day) {
        advance(day);require(amount>0 && amount<=cash,"存款金额无效");
        require(loans.stream().noneMatch(l->l.remaining()>0),"请先结清贷款");
        Deposit d=new Deposit();d.principal=amount;d.due=day.plusDays(14);deposits.add(d);cash-=amount;log(day,"存入定期 −"+amount);
    }
    public void updateConfig(int price,boolean bank,int bankRate,int bankDays) {
        Config next=config.copy();next.price=price;next.bank=bank;next.bankRate=bankRate;next.bankDays=bankDays;
        next.validate();config=next;
    }
    public void addHabit(String name,int reward) {
        String clean=name.trim();Config next=config.copy();
        require(!next.habits.containsKey(clean),"健康事件名称重复");
        next.habits.put(clean,reward);next.validate();config=next;
    }
    public void updateHabit(String oldName,String newName,int reward,LocalDate day) {
        advance(day);String clean=newName.trim();
        require(config.habits.containsKey(oldName),"健康事件不存在");
        require(oldName.equals(clean) || !config.habits.containsKey(clean),"健康事件名称重复");
        Config next=config.copy();LinkedHashMap<String,Integer> replaced=new LinkedHashMap<>();
        next.habits.forEach((name,value)->replaced.put(name.equals(oldName)?clean:name,name.equals(oldName)?reward:value));
        next.habits=replaced;next.validate();
        boolean done=checked(oldName,day);
        if(done) {
            checks.removeIf(k->checkMatches(k,oldName,day));
            checks.add(day+"|"+clean);
        }
        config=next;
    }
    public void removeHabit(String name) {
        require(config.habits.containsKey(name),"健康事件不存在");
        require(config.habits.size()>1,"至少保留一个健康事件");
        Config next=config.copy();next.habits.remove(name);next.validate();config=next;
    }
}
