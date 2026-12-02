package org.healthyforjerkoff;

import java.time.LocalDate;
import java.io.*;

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
        custom.addHabit("冥想 10 分钟",5);
        check(custom.config.habits.get("冥想 10 分钟")==5);
        reject(()->custom.addHabit("冥想 10 分钟",6));
        reject(()->custom.addHabit("   ",6));
        custom.check("冥想 10 分钟",day);
        custom.updateHabit("冥想 10 分钟","冥想 15 分钟",8,day);
        check(!custom.config.habits.containsKey("冥想 10 分钟") && custom.config.habits.get("冥想 15 分钟")==8);
        check(custom.checked("冥想 15 分钟",day));
        reject(()->custom.check("冥想 15 分钟",day));
        custom.removeHabit("冥想 15 分钟");
        check(!custom.config.habits.containsKey("冥想 15 分钟"));

        Engine last=new Engine(day);
        last.removeHabit("运动 30 分钟");last.removeHabit("完成饮食目标");
        reject(()->last.removeHabit("睡够 7 小时"));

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

        ByteArrayOutputStream bytes=new ByteArrayOutputStream();new ObjectOutputStream(bytes).writeObject(e);
        Engine restored=(Engine)new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray())).readObject();
        check(restored.cash==e.cash && restored.historical==e.historical && restored.loans.size()==e.loans.size() && restored.dailyCompletion!=null);
        System.out.println("PASS "+passed+" core checks");
    }
}
