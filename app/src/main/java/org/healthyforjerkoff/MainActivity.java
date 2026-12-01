package org.healthyforjerkoff;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.time.LocalDate;
import java.util.*;

public final class MainActivity extends Activity {
    private Engine state;
    private Store store;
    private LinearLayout content;
    private String page="今日";
    private final int green=Color.rgb(35,62,50), ink=Color.rgb(32,42,36), lime=Color.rgb(218,243,141);
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);store=new Store(getFilesDir());
        try { state=store.read();state.advance(LocalDate.now());store.write(state);show(); }
        catch(Exception e) { new AlertDialog.Builder(this).setTitle("账户暂时无法打开").setMessage(e.getMessage()).setPositiveButton("关闭",(d,w)->finish()).setCancelable(false).show(); }
    }
    @Override protected void onResume() { super.onResume();if(state!=null) { try {state.advance(LocalDate.now());store.write(state);show();}catch(Exception e){toast(e.getMessage());} } }
    private int dp(int n) { return (int)(n*getResources().getDisplayMetrics().density); }
    private GradientDrawable bg(int color) { GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(18));return d; }
    private TextView text(LinearLayout parent,String value,int size,int color) {
        TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,dp(5),0,dp(5));parent.addView(t);return t;
    }
    private LinearLayout card() {
        LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setPadding(dp(18),dp(12),dp(18),dp(12));c.setBackground(bg(Color.WHITE));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(14);content.addView(c,p);return c;
    }
    private void button(LinearLayout p,String title,Runnable action) {
        Button b=new Button(this);b.setText(title);b.setAllCaps(false);b.setTextColor(ink);b.setBackground(bg(lime));b.setMinHeight(dp(48));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(8);lp.bottomMargin=dp(8);p.addView(b,lp);b.setOnClickListener(v->action.run());
    }
    private void toast(String s) { Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }
    private void navigate(String p) { page=p;show(); }
    private void show() {
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(Color.rgb(245,246,239));
        root.setPadding(0,dp(28),0,dp(20));setContentView(root);
        ScrollView scroll=new ScrollView(this);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(22),0,dp(22),dp(18));scroll.addView(content);
        text(content,"stay healthy for 🦌",13,green);TextView title=text(content,page,30,ink);title.setTypeface(null,Typeface.BOLD);
        switch(page) {
            case "今日": today();break; case "钱包":wallet();break;case "设置":settings();break;
            case "银行贷款":case "高利贷":loans();break;case "账单":ledger();break;
            case "玩法说明":guide();break;default:profile();
        }
        LinearLayout nav=new LinearLayout(this);root.addView(nav);
        for(String tab:new String[]{"今日","钱包","设置","我的"}) {
            Button b=new Button(this);b.setText(tab);b.setAllCaps(false);b.setTextColor(green);nav.addView(b,new LinearLayout.LayoutParams(0,dp(52),1));b.setOnClickListener(v->navigate(tab));
        }
    }
    private interface Operation { void run(Engine next) throws Exception; }
    private boolean transact(Operation op) {
        try {
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();
            new ObjectOutputStream(bytes).writeObject(state);
            Engine next=(Engine)new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray())).readObject();
            op.run(next);store.write(next);state=next;show();return true;
        }catch(Exception e){toast(e.getMessage());return false;}
    }
    private void confirm(String title,String details,Operation op) {
        new AlertDialog.Builder(this).setTitle(title).setMessage(details).setNegativeButton("取消",null).setPositiveButton("确认",(d,w)->transact(op)).show();
    }
    private void today() {
        LinearLayout hero=card();hero.setBackground(bg(green));text(hero,"可用余额",14,lime);text(hero,state.cash+" 🦌币",40,Color.WHITE);
        button(hero,"购买一次 🦌 · "+state.config.price,()->{
            if(state.cash<state.config.price){toast("金额不足");return;}
            confirm("购买一次 🦌","支付 "+state.config.price+" 🦌币",s->s.buy(LocalDate.now()));
        });
        text(content,"健康打卡",20,ink);
        for(Map.Entry<String,Integer> h:state.config.habits.entrySet()) {
            LinearLayout c=card();text(c,h.getKey(),17,ink);
            if(state.checked(h.getKey(),LocalDate.now())) text(c,"✓ 已完成",14,green);
            else button(c,"打卡 +"+h.getValue()+" 🦌币",()->transact(s->s.check(h.getKey(),LocalDate.now())));
        }
    }
    private void wallet() {
        LinearLayout c=card();text(c,"可用余额  "+state.cash+" 🦌币",26,green);
        for(String p:new String[]{"账单","银行贷款","高利贷"}) button(c,p,()->navigate(p));
        LinearLayout deposits=card();text(deposits,"定期存款 · 14 天 / 5%",18,ink);
        for(Engine.Deposit d:state.deposits) text(deposits,d.principal+" 🦌币 · "+d.due+(d.paid?" 已到期":" 锁定中"),14,green);
        button(deposits,"办理定期",()->amount("存入金额",value->confirm("办理定期","锁定 14 天，到期本息 "+(value+value/20),s->s.deposit(value,LocalDate.now()))));
    }
    private interface AmountAction { void accept(long amount); }
    private void amount(String title,AmountAction action) {
        EditText input=new EditText(this);input.setInputType(InputType.TYPE_CLASS_NUMBER);input.setHint("输入整枚🦌币");
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(title).setView(input).setNegativeButton("取消",null).setPositiveButton("下一步",null).create();
        dialog.setOnShowListener(d->dialog.getButton(-1).setOnClickListener(v->{try{long n=Long.parseLong(input.getText().toString());if(n<=0)throw new NumberFormatException();action.accept(n);dialog.dismiss();}catch(Exception e){input.setError("请输入有效正整数");}}));dialog.show();
    }
    private void loans() {
        boolean shark=page.equals("高利贷");
        LinearLayout info=card();text(info,shark?"单笔利率 100% · 7 天":"可用额度 "+state.availableCredit()+" · 单笔利率 "+state.config.bankRate+"%",20,green);
        if(!shark && state.bankBlocked(LocalDate.now())) text(info,"老赖 · 银行贷款暂停",16,Color.RED);
        button(info,"申请"+page,()->amount("借款金额",n->{
            if(n>Long.MAX_VALUE/1001){toast("金额超出范围");return;}
            long interest=(n*(shark?100:state.config.bankRate)+99)/100;
            confirm("确认借款","本金 "+n+"\n利息 "+interest+"\n应还 "+(n+interest)+"\n到期 "+LocalDate.now().plusDays(shark?7:state.config.bankDays),s->s.borrow(shark,n,LocalDate.now()));
        }));
        for(Engine.Loan l:state.loans) if(l.shark==shark && l.remaining()>0) {
            LinearLayout c=card();text(c,"剩余应还 "+l.remaining(),23,ink);text(c,"到期 "+l.due+(state.overdue(l,LocalDate.now())?" · 已逾期":""),14,green);
            button(c,"手动还款",()->amount("还款金额",n->confirm("确认还款","利息 "+Math.min(n,l.interest)+"\n本金 "+Math.max(0,n-l.interest)+"\n还后余额 "+(state.cash-n),s->s.repay(l.id,n,LocalDate.now()))));
            button(c,"一次结清",()->confirm("一次结清","支付 "+l.remaining()+" 🦌币",s->s.repay(l.id,l.remaining(),LocalDate.now())));
        }
    }
    private void ledger() { for(int i=state.ledger.size()-1;i>=0;i--) text(content,state.ledger.get(i),15,ink);if(state.ledger.isEmpty())text(content,"暂无交易",16,green); }
    private void settings() {
        text(content,"健康事件",20,ink);
        LinearLayout add=card();
        text(add,"添加后立即出现在今日打卡",14,green);
        button(add,"＋ 添加事件",()->editHabit(null));
        for(Map.Entry<String,Integer> habit:state.config.habits.entrySet()) {
            String name=habit.getKey();
            LinearLayout event=card();
            text(event,name,18,ink);
            text(event,"完成一次奖励 "+habit.getValue()+" 🦌币",14,green);
            button(event,"编辑",()->editHabit(name));
            button(event,"删除",()->confirm("删除健康事件","删除“"+name+"”？已经获得的🦌币不会追回。",s->s.removeHabit(name)));
        }
        text(content,"消费与借贷",20,ink);
        LinearLayout general=card();
        text(general,"一次 🦌 价格  "+state.config.price+" 🦌币",17,ink);
        text(general,"银行贷款  "+(state.config.bank?"已开启":"已关闭")+" · 利率 "+state.config.bankRate+"% · "+state.config.bankDays+" 天",14,green);
        button(general,"修改设置",this::editGeneralSettings);
    }
    private void editHabit(String oldName) {
        LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(24),0,dp(24),0);
        EditText name=field(form,"事件名称",oldName==null?"":oldName,false);
        EditText reward=field(form,"奖励币数",oldName==null?"":String.valueOf(state.config.habits.get(oldName)),true);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(oldName==null?"添加健康事件":"编辑健康事件").setView(form).setNegativeButton("取消",null).setPositiveButton("保存",null).create();
        dialog.setOnShowListener(d->dialog.getButton(-1).setOnClickListener(v->{
            try{
                String clean=name.getText().toString().trim();
                if(clean.isEmpty()){name.setError("请输入事件名称");return;}
                int coins=Integer.parseInt(reward.getText().toString());
                if(coins<=0){reward.setError("请输入正整数");return;}
                boolean saved=transact(s->{if(oldName==null)s.addHabit(clean,coins);else s.updateHabit(oldName,clean,coins,LocalDate.now());});
                if(saved)dialog.dismiss();
            }catch(NumberFormatException e){reward.setError("请输入有效正整数");}
        }));dialog.show();
    }
    private void editGeneralSettings() {
        LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(24),0,dp(24),0);
        EditText price=field(form,"一次 🦌 价格",String.valueOf(state.config.price),true);
        CheckBox bank=new CheckBox(this);bank.setText("开启银行贷款");bank.setChecked(state.config.bank);form.addView(bank);
        EditText rate=field(form,"银行单笔利率 %",String.valueOf(state.config.bankRate),true);
        EditText term=field(form,"银行期限（天）",String.valueOf(state.config.bankDays),true);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("修改消费与借贷设置").setView(form).setNegativeButton("取消",null).setPositiveButton("保存",null).create();
        dialog.setOnShowListener(d->dialog.getButton(-1).setOnClickListener(v->{
            try{
                int nextPrice=Integer.parseInt(price.getText().toString());
                int nextRate=Integer.parseInt(rate.getText().toString());
                int nextTerm=Integer.parseInt(term.getText().toString());
                if(transact(s->s.updateConfig(nextPrice,bank.isChecked(),nextRate,nextTerm)))dialog.dismiss();
            }catch(NumberFormatException e){toast("请输入有效整数");}
        }));dialog.show();
    }
    private EditText field(LinearLayout form,String label,String value,boolean numeric) {text(form,label,14,ink);EditText e=new EditText(this);e.setText(value);e.setInputType(numeric?InputType.TYPE_CLASS_NUMBER:InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE);form.addView(e);return e;}
    private void profile() {
        LinearLayout c=card();button(c,"玩法说明",()->navigate("玩法说明"));text(c,"当前状态",20,ink);
        text(c,state.bankBlocked(LocalDate.now())?"老赖":"银行信用正常",16,green);
        if(!state.sharkTitle().isEmpty())text(c,state.sharkTitle(),18,green);
        text(c,"称号获得记录",20,ink);for(String t:state.titles)text(c,t,15,green);
        text(c,"永久成就 · 暂无已解锁成就",16,ink);
    }
    private void guide() {
        LinearLayout c=card();text(c,"健康打卡赚🦌币，攒够了就买一次 🦌。",21,green);
        text(c,"打卡赚🦌币\n运动、饮食、睡眠达标后打卡。\n\n攒币买一次 🦌\n用可用余额支付，价格可在「设置」中修改。\n\n自定义健康事件\n在「设置」点“＋ 添加事件”，分别填写名称和奖励币数，保存后立即生效。\n\n借款与还款\n在「钱包」主动申请和还款。到期未还进入逾期，银行逾期期间暂停银行贷款。\n\n存定期赚利息\n封存期间无法动用，到期本息进入余额。",16,ink);
        button(c,"去打卡",()->navigate("今日"));
    }
}
