package org.healthyforjerkoff;

import java.time.LocalDate;
import java.io.*;
import java.util.ArrayList;

public final class EngineTest {
    static int passed;
    static void check(boolean b) { if(!b)throw new AssertionError("Test "+(passed+1));passed++; }
    static void reject(Runnable r) { try{r.run();throw new AssertionError("Expected rejection");}catch(IllegalArgumentException e){passed++;} }
    public static void main(String[] args) throws Exception {
        LocalDate day=LocalDate.of(2026,11,21);
        Engine e=new Engine(day);
        e.check("运动 30 分钟",day);check(e.cash==10);
        reject(()->e.check("运动 30 分钟",day));check(e.cash==10);
        reject(()->e.buy(day));check(e.cash==10);
        e.borrow(false,50,day);check(e.cash==60 && e.loans.get(0).remaining()==60);
        e.buy(day);check(e.cash==0);
        e.borrow(true,100,day);check(e.cash==100);
        e.repay(e.loans.get(0).id,20,day);check(e.cash==80 && e.loans.get(0).interest==0 && e.loans.get(0).principal==40);
        e.advance(day.plusDays(7));check(e.cash==80 && e.bankBlocked(day.plusDays(7)));
        check(e.round==200 && e.historical==200 && e.sharkTitle().equals("戒哥对你很失望"));
        e.advance(day.plusDays(7));check(e.historical==200);
        reject(()->e.borrow(false,1,day.plusDays(7)));
        e.repay(e.loans.get(0).id,40,day.plusDays(7));check(!e.bankBlocked(day.plusDays(7)));
        e.borrow(true,200,day.plusDays(7));check(e.cash==240);
        e.repay(e.loans.get(1).id,200,day.plusDays(7));check(e.round==0 && e.historical==200);
        e.advance(day.plusDays(14));check(e.round==400 && e.historical==600);
        Engine d=new Engine(day);d.cash=101;d.deposit(101,day);check(d.cash==0);
        d.advance(day.plusDays(14));check(d.cash==106 && d.deposits.get(0).paid);
        d.advance(day.plusDays(14));check(d.cash==106);
        d.updateConfig(150,false,15,10);
        check(d.config.price==150 && !d.config.bank && d.config.bankRate==15 && d.config.bankDays==10);
        d.advance(day.plusDays(56));check(d.config.price==150 && d.cash==106);
        reject(()->d.advance(day));
        Engine locked=new Engine(day);locked.borrow(false,20,day);reject(()->locked.deposit(10,day));
        locked.config.bank=false;reject(()->locked.borrow(false,1,day));locked.borrow(true,1,day);check(locked.cash==21);

        Engine custom=new Engine(day);
        custom.addEvent("冥想 10 分钟",5);
        check(custom.config.habits.get("冥想 10 分钟")==5);
        reject(()->custom.addEvent("冥想 10 分钟",6));
        reject(()->custom.addEvent("   ",6));
        custom.check("冥想 10 分钟",day);
        custom.updateEvent("冥想 10 分钟","冥想 15 分钟",8,day);
        check(!custom.config.habits.containsKey("冥想 10 分钟") && custom.config.habits.get("冥想 15 分钟")==8);
        check(custom.checked("冥想 15 分钟",day));
        reject(()->custom.check("冥想 15 分钟",day));
        custom.removeEvent("冥想 15 分钟");
        check(!custom.config.habits.containsKey("冥想 15 分钟"));

        Engine last=new Engine(day);
        last.removeEvent("运动 30 分钟");last.removeEvent("完成饮食目标");
        reject(()->last.removeEvent("睡够 7 小时"));

        Engine legacy=new Engine(day);
        legacy.checks.add("7|"+day+"|运动 30 分钟");
        check(legacy.checked("运动 30 分钟",day));
        reject(()->legacy.check("运动 30 分钟",day));

        Engine performance=new Engine(day);
        performance.check("运动 30 分钟",day);
        performance.check("完成饮食目标",day);
        performance.check("睡够 7 小时",day);
        performance.advance(day.plusDays(1));
        check(performance.dailyCompletion.size()==1 && performance.dailyCompletion.get(0)==1.0);
        performance.advance(day.plusDays(1));
        check(performance.dailyCompletion.size()==1 && performance.limit()==240);

        Engine stats=new Engine(day);
        stats.check("运动 30 分钟",day);
        stats.cash=100;
        stats.buy(day);
        stats.borrow(false,20,day);
        stats.repay(stats.loans.get(0).id,10,day);
        check(stats.earned==10 && stats.purchases==1 && stats.spent==60 && stats.borrowed==20 && stats.interestPaid==4);

        Engine legacyStats=new Engine(day);
        legacyStats.ledger.add(day+"  运动 30 分钟 +10");
        legacyStats.ledger.add(day+"  购买一次 🦌 −60");
        legacyStats.ledger.add(day+"  银行贷款放款 +50");
        legacyStats.ledger.add(day+"  定期到期 +105");
        legacyStats.ledger.add(day+"  主动还款 −20（利息 5）");
        ByteArrayOutputStream oldBytes=new ByteArrayOutputStream();new ObjectOutputStream(oldBytes).writeObject(legacyStats);
        Engine migrated=(Engine)new ObjectInputStream(new ByteArrayInputStream(oldBytes.toByteArray())).readObject();
        check(migrated.earned==10 && migrated.purchases==1 && migrated.spent==60 && migrated.borrowed==50 && migrated.interestPaid==5 && migrated.statsVersion==1);
        migrated.earned=999;
        ByteArrayOutputStream againBytes=new ByteArrayOutputStream();new ObjectOutputStream(againBytes).writeObject(migrated);
        Engine migratedAgain=(Engine)new ObjectInputStream(new ByteArrayInputStream(againBytes.toByteArray())).readObject();
        check(migratedAgain.earned==999 && migratedAgain.borrowed==50 && migratedAgain.statsVersion==1);

        Engine weirdLedger=new Engine(day);
        weirdLedger.ledger.add(day+"  周期结算 +500");
        weirdLedger.ledger.add(day+"  第 1 期结算，结转余额 500");
        weirdLedger.ledger.add(day+"  喝水（利息 abc） +10");
        weirdLedger.ledger.add(day+"  主动还款 −20（利息 5）");
        ByteArrayOutputStream weirdBytes=new ByteArrayOutputStream();new ObjectOutputStream(weirdBytes).writeObject(weirdLedger);
        Engine weirdMigrated=(Engine)new ObjectInputStream(new ByteArrayInputStream(weirdBytes.toByteArray())).readObject();
        check(weirdMigrated.earned==10 && weirdMigrated.interestPaid==5 && weirdMigrated.purchases==0);

        Engine multi=new Engine(day);multi.cash=1000;
        multi.borrow(false,100,day);
        multi.repay(multi.loans.get(0).id,30,day);
        multi.repay(multi.loans.get(0).id,10,day);
        multi.borrow(true,10,day);
        multi.repay(multi.loans.get(1).id,5,day);
        multi.repay(multi.loans.get(1).id,15,day);
        check(multi.interestPaid==30 && multi.borrowed==110 && multi.purchases==0);

        Engine saved=(Engine)new ObjectInputStream(new FileInputStream("tests/fixtures/account-0.2.0.bin")).readObject();
        check(saved.config.habits.get("冥想 10 分钟")==5 && saved.config.price==45 && saved.config.bankRate==15);
        check(saved.cash==123 && saved.checked("冥想 10 分钟",LocalDate.of(2026,11,25)));
        check(saved.checked("运动 30 分钟",LocalDate.of(2026,11,24)));
        check(saved.loans.size()==1 && saved.deposits.size()==1);
        check(saved.earned==15 && saved.purchases==1 && saved.spent==60 && saved.borrowed==50 && saved.interestPaid==5 && saved.statsVersion==1);

        Engine oldSave=(Engine)new ObjectInputStream(new FileInputStream("tests/fixtures/account-0.1.0.bin")).readObject();
        check(oldSave.config.habits.get("晨跑 20 分钟")==12 && oldSave.config.price==80 && oldSave.cash==321);
        check(oldSave.checked("晨跑 20 分钟",LocalDate.of(2026,11,10)));
        check(oldSave.loans.size()==1 && oldSave.deposits.size()==1);
        check(oldSave.earned==12 && oldSave.purchases==1 && oldSave.spent==80 && oldSave.borrowed==100 && oldSave.interestPaid==50 && oldSave.statsVersion==1);
        check(saved.habitPool.containsKey("冥想 10 分钟") && saved.modes.size()==4);
        check(saved.modes.stream().anyMatch(m->m.name.equals("原设置")&&m.price==45&&m.bankRate==15&&!m.builtin));
        check(oldSave.habitPool.containsKey("晨跑 20 分钟") && oldSave.modes.size()==4);
        check(oldSave.modes.stream().anyMatch(m->m.name.equals("原设置")&&m.price==80&&!m.builtin));
        check(saved.created.equals(LocalDate.of(2026,11,24)) && saved.purchaseDays.contains(LocalDate.of(2026,11,24)));
        check(saved.daysSinceLastPurchase(LocalDate.of(2026,11,25))==1);
        check(oldSave.created.equals(LocalDate.of(2026,11,10)) && oldSave.purchaseDays.contains(LocalDate.of(2026,11,10)));

        Engine pool=new Engine(day);
        pool.addEvent("喝水 8 杯",5);
        check(pool.habitPool.get("喝水 8 杯")==5 && pool.config.habits.containsKey("喝水 8 杯"));
        pool.setEventActive("喝水 8 杯",false);
        check(pool.habitPool.containsKey("喝水 8 杯") && !pool.config.habits.containsKey("喝水 8 杯"));
        pool.setEventActive("喝水 8 杯",true);
        check(pool.config.habits.containsKey("喝水 8 杯"));
        pool.updateEvent("喝水 8 杯","喝水 10 杯",6,day);
        check(pool.habitPool.get("喝水 10 杯")==6 && pool.config.habits.get("喝水 10 杯")==6);
        pool.check("喝水 10 杯",day);
        pool.updateEvent("喝水 10 杯","喝水 12 杯",7,day);
        check(pool.checked("喝水 12 杯",day) && !pool.checked("喝水 10 杯",day));
        pool.removeEvent("喝水 12 杯");
        check(!pool.habitPool.containsKey("喝水 12 杯") && !pool.config.habits.containsKey("喝水 12 杯"));
        reject(()->pool.addEvent("运动 30 分钟",1));
        Engine inactive=new Engine(day);
        inactive.addEvent("拉伸",3);
        inactive.setEventActive("拉伸",false);
        reject(()->inactive.updateEvent("拉伸","拉伸",0,day));
        reject(()->inactive.updateEvent("拉伸","拉伸",100001,day));
        reject(()->inactive.updateEvent("拉伸","坏|名字",3,day));
        inactive.updateEvent("拉伸","拉伸 5 分钟",4,day);
        check(inactive.habitPool.get("拉伸 5 分钟")==4 && !inactive.config.habits.containsKey("拉伸 5 分钟"));
        inactive.setEventActive("拉伸 5 分钟",true);
        check(inactive.config.habits.containsKey("拉伸 5 分钟"));
        Engine lastEvent=new Engine(day);
        lastEvent.removeEvent("运动 30 分钟");lastEvent.removeEvent("完成饮食目标");
        reject(()->lastEvent.removeEvent("睡够 7 小时"));
        Engine oneActive=new Engine(day);
        oneActive.setEventActive("运动 30 分钟",false);oneActive.setEventActive("完成饮食目标",false);
        reject(()->oneActive.setEventActive("睡够 7 小时",false));

        Engine modes=new Engine(day);
        check(modes.modes.size()==3 && modes.modes.get(0).name.equals("贤者模式"));
        modes.applyMode("贤者模式");check(modes.config.price==150);
        modes.applyMode("强🦌灰飞烟灭模式");check(modes.config.price==30);
        modes.updateConfig(88,false,12,5);
        modes.saveMode("我的模式");
        check(modes.modes.stream().anyMatch(m->m.name.equals("我的模式")&&!m.builtin));
        reject(()->modes.saveMode("贤者模式"));
        reject(()->modes.removeMode("正常模式"));
        modes.applyMode("我的模式");
        check(modes.config.price==88 && !modes.config.bank && modes.config.bankRate==12 && modes.config.bankDays==5);
        check(modes.currentModeName().equals("我的模式"));
        modes.removeMode("我的模式");
        check(modes.modes.stream().noneMatch(m->m.name.equals("我的模式")));
        Engine modeEvents=new Engine(day);
        modeEvents.addEvent("泡脚",4);
        int activeBefore=modeEvents.config.habits.size(), poolBefore=modeEvents.habitPool.size();
        modeEvents.applyMode("贤者模式");
        check(modeEvents.config.habits.size()==activeBefore && modeEvents.habitPool.size()==poolBefore && modeEvents.config.habits.containsKey("泡脚"));

        Engine never=new Engine(day);
        check(never.daysSinceLastPurchase(day)==-1 && never.daysSinceCreated(day)==0);
        check(never.currentAchievements(day).isEmpty());
        Engine abstain7=new Engine(day.minusDays(7));
        check(abstain7.daysSinceCreated(day)==7 && abstain7.currentAchievements(day).contains("xianzhe"));
        Engine abstain30=new Engine(day.minusDays(30));
        check(abstain30.currentAchievements(day).contains("daxianzhe") && !abstain30.currentAchievements(day).contains("xianzhe"));
        Engine abstain90=new Engine(day.minusDays(90));
        check(abstain90.currentAchievements(day).contains("shengxian") && !abstain90.currentAchievements(day).contains("daxianzhe"));
        Engine reset=new Engine(day.minusDays(10));reset.cash=100;reset.buy(day);
        check(reset.daysSinceLastPurchase(day)==0 && !reset.currentAchievements(day).contains("xianzhe"));

        Engine kidney=new Engine(day.minusDays(10));kidney.cash=10000;
        for(int i=0;i<3;i++)kidney.buy(day.minusDays(2).plusDays(i));
        check(kidney.purchaseDayStreak(day)==3 && kidney.currentAchievements(day).contains("tongshen") && !kidney.currentAchievements(day).contains("tieshen"));
        for(int i=3;i<7;i++)kidney.buy(day.minusDays(2).plusDays(i));
        check(kidney.purchaseDayStreak(day.plusDays(4))==7 && kidney.currentAchievements(day.plusDays(4)).contains("tieshen") && !kidney.currentAchievements(day.plusDays(4)).contains("tongshen"));
        check(kidney.purchaseDayStreak(day.plusDays(6))==0);
        for(int i=7;i<30;i++)kidney.buy(day.minusDays(2).plusDays(i));
        check(kidney.purchaseDayStreak(day.plusDays(27))==30 && kidney.currentAchievements(day.plusDays(27)).contains("zuanshishen") && !kidney.currentAchievements(day.plusDays(27)).contains("tieshen"));

        Engine diligent=new Engine(day);
        for(int i=0;i<7;i++) {
            LocalDate checkDay=day.plusDays(i);
            for(String h:new ArrayList<>(diligent.config.habits.keySet()))diligent.check(h,checkDay);
            diligent.advance(checkDay.plusDays(1));
        }
        check(diligent.allCompleteStreak(day.plusDays(7))==7);
        check(diligent.currentAchievements(day.plusDays(7)).contains("zilv") && !diligent.currentAchievements(day.plusDays(7)).contains("jiankang"));
        for(int i=7;i<30;i++) {
            LocalDate checkDay=day.plusDays(i);
            for(String h:new ArrayList<>(diligent.config.habits.keySet()))diligent.check(h,checkDay);
            diligent.advance(checkDay.plusDays(1));
        }
        check(diligent.currentAchievements(day.plusDays(30)).contains("jiankang") && !diligent.currentAchievements(day.plusDays(30)).contains("zilv"));

        Engine legacyFull=new Engine(day);
        legacyFull.removeEvent("睡够 7 小时");
        legacyFull.check("运动 30 分钟",day);
        legacyFull.check("完成饮食目标",day);
        legacyFull.fullDays=null;
        ByteArrayOutputStream fbBytes=new ByteArrayOutputStream();new ObjectOutputStream(fbBytes).writeObject(legacyFull);
        Engine restoredFull=(Engine)new ObjectInputStream(new ByteArrayInputStream(fbBytes.toByteArray())).readObject();
        check(restoredFull.fullDays.contains(day) && restoredFull.allCompleteStreak(day.plusDays(1))==1);

        Engine dao=new Engine(day);dao.cash=100000;
        for(int i=0;i<78;i++)dao.buy(day);
        check(dao.purchases==78 && dao.currentAchievements(day).contains("daoge") && dao.titles.contains("导哥"));

        Engine heat=new Engine(day);
        check(heat.healthIndex(day)==0);
        heat.check("运动 30 分钟",day);check(heat.healthIndex(day)==27);
        heat.check("完成饮食目标",day);check(heat.healthIndex(day)==53);
        heat.check("睡够 7 小时",day);check(heat.healthIndex(day)==100);
        heat.cash=300;
        heat.buy(day);check(heat.healthIndex(day)==80 && heat.purchasesOn(day)==1);
        heat.buy(day);check(heat.healthIndex(day)==60 && heat.purchasesOn(day)==2);
        heat.buy(day);check(heat.healthIndex(day)==60);
        check(heat.eventsOn(day).size()==6 && heat.eventsOn(day).contains("购买一次 🦌 −60"));

        ByteArrayOutputStream bytes=new ByteArrayOutputStream();new ObjectOutputStream(bytes).writeObject(e);
        Engine restored=(Engine)new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray())).readObject();
        check(restored.cash==e.cash && restored.historical==e.historical && restored.loans.size()==e.loans.size() && restored.dailyCompletion!=null);
        System.out.println("PASS "+passed+" core checks");
    }
}
