package org.healthyforjerkoff;

import android.app.*;
import android.os.Bundle;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.animation.ObjectAnimator;
import android.text.InputType;
import android.view.*;
import android.view.animation.OvershootInterpolator;
import android.widget.*;
import java.io.*;
import java.time.LocalDate;
import java.util.*;

public final class MainActivity extends Activity {
    private Engine state;
    private Store store;
    private LinearLayout content;
    private String page="今日";
    private final int paper=Color.rgb(245,246,239), white=Color.WHITE, ink=Color.rgb(32,42,36),
            muted=Color.rgb(88,102,92), green=Color.rgb(35,62,50), lime=Color.rgb(218,243,141),
            sage=Color.rgb(231,239,223), lineC=Color.rgb(227,231,219), rust=Color.rgb(154,57,47),
            spine=Color.rgb(44,70,57);
    private static final String[] TABS={"今日","钱包","我的"};

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);store=new Store(getFilesDir());
        try { state=store.read();state.advance(LocalDate.now());store.write(state);show(); }
        catch(Exception e) { new AlertDialog.Builder(this).setTitle("账户暂时无法打开").setMessage(e.getMessage()).setPositiveButton("关闭",(d,w)->finish()).setCancelable(false).show(); }
    }
    @Override protected void onResume() { super.onResume();if(state!=null) { try {state.advance(LocalDate.now());store.write(state);show();}catch(Exception e){toast(e.getMessage());} } }
    @Override public void onBackPressed() {
        String parent=tabOf(page);
        if(!page.equals(parent)) { navigate(parent);return; }
        super.onBackPressed();
    }

    private int dp(int n) { return (int)(n*getResources().getDisplayMetrics().density); }
    private GradientDrawable shape(int fill,int radius) {
        GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(dp(radius));return d;
    }
    private GradientDrawable shape(int fill,int radius,int stroke) {
        GradientDrawable d=shape(fill,radius);d.setStroke(dp(1),stroke);return d;
    }
    private GradientDrawable hero() {
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{green,spine});
        d.setCornerRadius(dp(22));return d;
    }
    private TextView label(String value,int size,int color) {
        TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);
        t.setPadding(0,dp(4),0,dp(4));t.setIncludeFontPadding(false);return t;
    }
    private TextView text(LinearLayout parent,String value,int size,int color) {
        TextView t=label(value,size,color);parent.addView(t);return t;
    }
    private TextView strong(LinearLayout parent,String value,int size,int color) {
        TextView t=text(parent,value,size,color);t.setTypeface(null,Typeface.BOLD);return t;
    }
    private TextView stat(LinearLayout parent,String value,int size,int color) {
        TextView t=text(parent,value,size,color);t.setTypeface(Typeface.create(Typeface.MONOSPACE,Typeface.BOLD));return t;
    }
    private TextView hint(LinearLayout parent,String value) { return text(parent,value,12,muted); }
    private void divider(LinearLayout parent) {
        View v=new View(this);v.setBackgroundColor(lineC);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(1));lp.topMargin=dp(10);lp.bottomMargin=dp(10);
        parent.addView(v,lp);
    }
    private void vDivider(LinearLayout parent) {
        View v=new View(this);v.setBackgroundColor(lineC);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(1),dp(52));lp.setMargins(dp(10),0,dp(10),0);
        parent.addView(v,lp);
    }
    private LinearLayout row() {
        LinearLayout r=new LinearLayout(this);r.setOrientation(LinearLayout.HORIZONTAL);r.setGravity(Gravity.CENTER_VERTICAL);return r;
    }
    private LinearLayout card() {
        LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(18),dp(16),dp(18),dp(16));c.setBackground(shape(white,20));c.setElevation(dp(2));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(12);content.addView(c,p);return c;
    }
    private TextView chip(int fill,int fg,String value) {
        TextView t=new TextView(this);t.setText(value);t.setTextSize(11);t.setTypeface(null,Typeface.BOLD);t.setTextColor(fg);
        t.setPadding(dp(9),dp(4),dp(9),dp(4));t.setBackground(shape(fill,10));t.setIncludeFontPadding(false);return t;
    }
    private void section(String title) {
        TextView t=text(content,title,18,ink);t.setTypeface(null,Typeface.BOLD);
        t.setPadding(0,dp(14),0,dp(8));
    }
    private TextView action(LinearLayout p,String title,Runnable r) {
        TextView t=new TextView(this);t.setText(title);t.setTextSize(15);t.setTypeface(null,Typeface.BOLD);t.setTextColor(ink);
        t.setGravity(Gravity.CENTER);t.setPadding(dp(16),dp(14),dp(16),dp(14));t.setMinHeight(dp(48));t.setBackground(shape(lime,16));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(12);p.addView(t,lp);
        t.setOnClickListener(v->r.run());return t;
    }
    private TextView outlineAction(LinearLayout p,String title,Runnable r) {
        TextView t=new TextView(this);t.setText(title);t.setTextSize(14);t.setTypeface(null,Typeface.BOLD);t.setTextColor(green);
        t.setGravity(Gravity.CENTER);t.setPadding(dp(16),dp(12),dp(16),dp(12));t.setMinHeight(dp(48));t.setBackground(shape(white,14,lineC));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(10);p.addView(t,lp);
        t.setOnClickListener(v->r.run());return t;
    }
    private TextView smallAction(String title,Runnable r) {
        TextView t=new TextView(this);t.setText(title);t.setTextSize(13);t.setTypeface(null,Typeface.BOLD);t.setTextColor(ink);
        t.setGravity(Gravity.CENTER);t.setPadding(dp(14),dp(9),dp(14),dp(9));t.setMinHeight(dp(48));t.setBackground(shape(lime,12));
        t.setOnClickListener(v->r.run());return t;
    }
    private void toast(String s) { Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }
    private void navigate(String p) { page=p;show(); }
    private String tabOf(String p) {
        if(p.equals("钱包") || p.equals("账单") || p.equals("银行贷款") || p.equals("高利贷")) return "钱包";
        if(p.equals("今日")) return "今日";
        return "我的";
    }
    private void show() {
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(paper);
        root.setPadding(0,dp(22),0,0);setContentView(root);
        ScrollView scroll=new ScrollView(this);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(20),0,dp(20),dp(26));scroll.addView(content);
        text(content,"stay healthy for 🦌",12,green);
        String parent=tabOf(page);
        if(!page.equals(parent)) {
            TextView back=label("‹ 返回"+parent,13,green);back.setTypeface(null,Typeface.BOLD);back.setPadding(dp(2),dp(12),dp(2),dp(12));
            back.setMinHeight(dp(48));
            back.setOnClickListener(v->navigate(parent));content.addView(back);
        }
        TextView title=text(content,page,30,ink);title.setTypeface(null,Typeface.BOLD);title.setPadding(0,0,0,dp(4));
        switch(page) {
            case "今日": today();break; case "钱包":wallet();break;case "设置":settings();break;
            case "银行贷款":case "高利贷":loans();break;case "账单":ledger();break;
            case "玩法说明":guide();break;default:profile();
        }
        View topLine=new View(this);topLine.setBackgroundColor(lineC);root.addView(topLine,new LinearLayout.LayoutParams(-1,dp(1)));
        LinearLayout nav=new LinearLayout(this);nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(white);nav.setPadding(dp(14),dp(10),dp(14),dp(12));root.addView(nav);
        for(String tab:TABS) {
            boolean on=tab.equals(parent);
            TextView t=new TextView(this);t.setText(tab);t.setTextSize(14);t.setGravity(Gravity.CENTER);
            t.setTextColor(on?ink:muted);t.setTypeface(null,on?Typeface.BOLD:Typeface.NORMAL);
            if(on)t.setBackground(shape(lime,14));
            t.setPadding(dp(10),dp(10),dp(10),dp(10));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(48),1);lp.setMargins(dp(4),0,dp(4),0);
            nav.addView(t,lp);t.setOnClickListener(v->navigate(tab));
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
    private void confirm(String title,String details,Operation op) { confirm(title,details,op,null); }
    private void confirm(String title,String details,Operation op,Runnable after) {
        new AlertDialog.Builder(this).setTitle(title).setMessage(details).setNegativeButton("取消",null)
            .setPositiveButton("确认",(d,w)->{ if(transact(op) && after!=null) after.run(); }).show();
    }
    private Bitmap randomMeme() {
        try {
            String[] files=getAssets().list("memes");
            if(files==null || files.length==0) return null;
            String pick=files[new Random().nextInt(files.length)];
            BitmapFactory.Options probe=new BitmapFactory.Options();probe.inJustDecodeBounds=true;
            InputStream bounds=getAssets().open("memes/"+pick);
            BitmapFactory.decodeStream(bounds,null,probe);bounds.close();
            int sample=1;
            while(Math.max(probe.outWidth,probe.outHeight)/sample>1200) sample*=2;
            BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=sample;
            InputStream in=getAssets().open("memes/"+pick);
            Bitmap bitmap=BitmapFactory.decodeStream(in,null,opts);in.close();
            return bitmap;
        } catch(Exception e) { return null; }
    }
    private void celebrate() {
        Dialog dialog=new Dialog(this,android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        FrameLayout stage=new FrameLayout(this);
        stage.setBackgroundColor(Color.argb(244,12,20,15));
        View burst=new View(this);
        GradientDrawable ring=new GradientDrawable();ring.setShape(GradientDrawable.OVAL);ring.setColor(Color.argb(55,218,243,141));
        burst.setBackground(ring);
        FrameLayout.LayoutParams burstLp=new FrameLayout.LayoutParams(dp(340),dp(340));burstLp.gravity=Gravity.CENTER;
        stage.addView(burst,burstLp);
        ImageView meme=new ImageView(this);
        meme.setScaleType(ImageView.ScaleType.FIT_CENTER);
        Bitmap bitmap=randomMeme();
        if(bitmap!=null) { meme.setImageBitmap(bitmap);meme.setContentDescription("随机表情包"); }
        FrameLayout.LayoutParams memeLp=new FrameLayout.LayoutParams(-1,-1);
        memeLp.setMargins(dp(20),dp(140),dp(20),dp(170));
        stage.addView(meme,memeLp);
        TextView banner=new TextView(this);
        banner.setText("🦌 次数已到账");banner.setTextSize(26);banner.setTypeface(null,Typeface.BOLD);
        banner.setTextColor(lime);banner.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams bannerLp=new FrameLayout.LayoutParams(-1,-2);bannerLp.gravity=Gravity.TOP;bannerLp.topMargin=dp(56);
        stage.addView(banner,bannerLp);
        TextView hint=new TextView(this);
        hint.setText("点击任意处继续");hint.setTextSize(13);hint.setTextColor(Color.rgb(159,179,166));hint.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams hintLp=new FrameLayout.LayoutParams(-1,-2);hintLp.gravity=Gravity.BOTTOM;hintLp.bottomMargin=dp(42);
        stage.addView(hint,hintLp);
        View flash=new View(this);
        flash.setBackgroundColor(Color.WHITE);flash.setAlpha(0f);flash.setClickable(false);
        stage.addView(flash,new FrameLayout.LayoutParams(-1,-1));
        dialog.setContentView(stage);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCanceledOnTouchOutside(true);
        stage.setOnClickListener(v->dialog.dismiss());
        dialog.show();
        meme.setScaleX(0.15f);meme.setScaleY(0.15f);meme.setRotation(-16f);meme.setAlpha(0f);
        meme.animate().alpha(1f).scaleX(1.08f).scaleY(1.08f).rotation(3f)
            .setDuration(320).setInterpolator(new OvershootInterpolator(2.4f))
            .withEndAction(()->{
                meme.animate().scaleX(1f).scaleY(1f).rotation(0f).setDuration(170).start();
                ObjectAnimator shake=ObjectAnimator.ofFloat(meme,View.TRANSLATION_X,0f,-22f,22f,-16f,16f,-8f,8f,0f);
                shake.setDuration(520);shake.setStartDelay(40);shake.start();
            }).start();
        burst.setScaleX(0.2f);burst.setScaleY(0.2f);burst.setAlpha(0f);
        burst.animate().scaleX(1.5f).scaleY(1.5f).alpha(1f).setDuration(520).start();
        flash.animate().alpha(0.9f).setDuration(80)
            .withEndAction(()->flash.animate().alpha(0f).setDuration(300).start()).start();
    }
    private long debt() { return state.loans.stream().mapToLong(Engine.Loan::remaining).sum(); }
    private void today() {
        LinearLayout hero=card();hero.setBackground(hero());hero.setElevation(dp(3));
        text(hero,"可用余额",12,lime);
        TextView balance=text(hero,state.cash+" 🦌币",38,white);balance.setTypeface(null,Typeface.BOLD);balance.setPadding(0,0,0,dp(2));
        text(hero,"一次 🦌 今日价 · "+state.config.price+" 🦌币",12,lime);
        action(hero,"购买一次 🦌 · "+state.config.price,()->{
            if(state.cash<state.config.price){toast("金额不足");return;}
            confirm("购买一次 🦌","支付 "+state.config.price+" 🦌币",s->s.buy(LocalDate.now()),this::celebrate);
        });
        LocalDate now=LocalDate.now();
        int total=state.config.habits.size(),done=0;
        for(String habit:state.config.habits.keySet()) if(state.checked(habit,now)) done++;
        LinearLayout progress=card();
        LinearLayout head=row();
        TextView headTitle=label("今日打卡",17,ink);headTitle.setTypeface(null,Typeface.BOLD);
        head.addView(headTitle,new LinearLayout.LayoutParams(0,-2,1));
        TextView count=label(done+"/"+total,15,green);count.setTypeface(Typeface.create(Typeface.MONOSPACE,Typeface.BOLD));
        head.addView(count);
        progress.addView(head);
        LinearLayout track=new LinearLayout(this);track.setOrientation(LinearLayout.HORIZONTAL);track.setBackground(shape(sage,5));
        View fill=new View(this);fill.setBackground(shape(lime,5));
        track.addView(fill,new LinearLayout.LayoutParams(0,dp(9),done));
        if(done<total)track.addView(new View(this),new LinearLayout.LayoutParams(0,dp(9),total-done));
        LinearLayout.LayoutParams trackLp=new LinearLayout.LayoutParams(-1,dp(9));trackLp.topMargin=dp(10);progress.addView(track,trackLp);
        hint(progress,done==total?"今日健康，全勤":"完成 "+done+" 项 · 还差 "+(total-done)+" 项");
        for(Map.Entry<String,Integer> habit:state.config.habits.entrySet()) {
            String name=habit.getKey();
            LinearLayout event=card();
            LinearLayout line=row();
            LinearLayout left=new LinearLayout(this);left.setOrientation(LinearLayout.VERTICAL);
            TextView nameView=text(left,name,16,ink);nameView.setTypeface(null,Typeface.BOLD);
            left.addView(chip(sage,green,"+"+habit.getValue()+" 🦌币"),new LinearLayout.LayoutParams(-2,-2));
            line.addView(left,new LinearLayout.LayoutParams(0,-2,1));
            if(state.checked(name,now)) {
                TextView doneChip=chip(sage,green,"✓ 已完成");
                line.addView(doneChip);
            } else {
                line.addView(smallAction("打卡",()->transact(s->s.check(name,LocalDate.now()))));
            }
            event.addView(line);
        }
    }
    private void menuRow(LinearLayout parent,String title,String subtitle,Runnable r) {
        LinearLayout line=row();
        LinearLayout col=new LinearLayout(this);col.setOrientation(LinearLayout.VERTICAL);
        TextView t=text(col,title,16,ink);t.setTypeface(null,Typeface.BOLD);
        hint(col,subtitle);
        line.addView(col,new LinearLayout.LayoutParams(0,-2,1));
        TextView arrow=text(line,"›",20,muted);
        line.setPadding(0,dp(10),0,dp(10));
        parent.addView(line);
        line.setOnClickListener(v->r.run());
    }
    private void wallet() {
        LinearLayout balance=card();
        text(balance,"可用余额",12,muted);
        TextView amount=text(balance,state.cash+" 🦌币",32,green);amount.setTypeface(null,Typeface.BOLD);amount.setPadding(0,0,0,dp(2));
        long owed=debt();
        text(balance,owed>0?"当前负债 "+owed+" 🦌币":"当前无负债",12,owed>0?rust:muted);
        LinearLayout menu=card();
        menuRow(menu,"账单","收入与支出明细",()->navigate("账单"));
        divider(menu);
        menuRow(menu,"银行贷款","额度 "+state.availableCredit()+" · 利率 "+state.config.bankRate+"%",()->navigate("银行贷款"));
        divider(menu);
        menuRow(menu,"高利贷","利率 100% · 7 天",()->navigate("高利贷"));
        LinearLayout deposits=card();
        TextView depTitle=text(deposits,"定期存款",17,ink);depTitle.setTypeface(null,Typeface.BOLD);
        hint(deposits,"14 天 · 到期 5%");
        if(state.deposits.isEmpty()) hint(deposits,"暂无定期");
        for(Engine.Deposit d:state.deposits) {
            LinearLayout line=row();
            TextView v=label(d.principal+" 🦌币",15,ink);v.setTypeface(Typeface.create(Typeface.MONOSPACE,Typeface.BOLD));
            line.addView(v,new LinearLayout.LayoutParams(0,-2,1));
            line.addView(chip(sage,d.paid?green:muted,d.paid?"已到期":"锁定中 · "+d.due));
            deposits.addView(line);
        }
        outlineAction(deposits,"办理定期",()->amount("存入金额",value->confirm("办理定期","锁定 14 天，到期本息 "+(value+value/20),s->s.deposit(value,LocalDate.now()))));
    }
    private interface AmountAction { void accept(long amount); }
    private void amount(String title,AmountAction action) {
        EditText input=new EditText(this);input.setInputType(InputType.TYPE_CLASS_NUMBER);input.setHint("输入整枚🦌币");
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(title).setView(input).setNegativeButton("取消",null).setPositiveButton("下一步",null).create();
        dialog.setOnShowListener(d->dialog.getButton(-1).setOnClickListener(v->{try{long n=Long.parseLong(input.getText().toString());if(n<=0)throw new NumberFormatException();action.accept(n);dialog.dismiss();}catch(Exception e){input.setError("请输入有效正整数");}}));dialog.show();
    }
    private void loans() {
        boolean shark=page.equals("高利贷");
        LinearLayout info=card();
        TextView head=text(info,shark?"高利贷":"银行贷款",18,ink);head.setTypeface(null,Typeface.BOLD);
        hint(info,shark?"单笔利率 100% · 7 天":"可用额度 "+state.availableCredit()+" · 单笔利率 "+state.config.bankRate+"% · "+state.config.bankDays+" 天");
        if(!shark && state.bankBlocked(LocalDate.now())) text(info,"老赖 · 银行贷款暂停",13,rust);
        action(info,"申请"+page,()->amount("借款金额",n->{
            if(n>Long.MAX_VALUE/1001){toast("金额超出范围");return;}
            long interest=(n*(shark?100:state.config.bankRate)+99)/100;
            confirm("确认借款","本金 "+n+"\n利息 "+interest+"\n应还 "+(n+interest)+"\n到期 "+LocalDate.now().plusDays(shark?7:state.config.bankDays),s->s.borrow(shark,n,LocalDate.now()));
        }));
        for(Engine.Loan l:state.loans) if(l.shark==shark && l.remaining()>0) {
            LinearLayout c=card();
            text(c,"剩余应还",12,muted);
            TextView remain=text(c,l.remaining()+" 🦌币",26,ink);remain.setTypeface(Typeface.create(Typeface.MONOSPACE,Typeface.BOLD));
            text(c,"到期 "+l.due+(state.overdue(l,LocalDate.now())?" · 已逾期":""),12,state.overdue(l,LocalDate.now())?rust:muted);
            outlineAction(c,"手动还款",()->amount("还款金额",n->confirm("确认还款","利息 "+Math.min(n,l.interest)+"\n本金 "+Math.max(0,n-l.interest)+"\n还后余额 "+(state.cash-n),s->s.repay(l.id,n,LocalDate.now()))));
            outlineAction(c,"一次结清",()->confirm("一次结清","支付 "+l.remaining()+" 🦌币",s->s.repay(l.id,l.remaining(),LocalDate.now())));
        }
    }
    private void ledger() {
        if(state.ledger.isEmpty()){ LinearLayout empty=card();hint(empty,"暂无交易");return; }
        LinearLayout c=card();
        for(int i=state.ledger.size()-1;i>=0;i--) {
            String entry=state.ledger.get(i);
            int sep=entry.indexOf("  ");
            String date=sep>0?entry.substring(0,sep):"", what=sep>0?entry.substring(sep+2):entry;
            LinearLayout line=row();
            TextView d=label(date,11,muted);d.setTypeface(Typeface.MONOSPACE);d.setWidth(dp(82));
            line.addView(d);
            TextView t=label(what,14,ink);line.addView(t,new LinearLayout.LayoutParams(0,-2,1));
            c.addView(line);
            if(i>0)divider(c);
        }
    }
    private void settings() {
        section("健康事件");
        LinearLayout add=card();
        hint(add,"保存后立即出现在今日打卡");
        action(add,"＋ 添加事件",()->editHabit(null));
        for(Map.Entry<String,Integer> habit:state.config.habits.entrySet()) {
            String name=habit.getKey();
            LinearLayout event=card();
            LinearLayout line=row();
            LinearLayout left=new LinearLayout(this);left.setOrientation(LinearLayout.VERTICAL);
            TextView nameView=text(left,name,16,ink);nameView.setTypeface(null,Typeface.BOLD);
            left.addView(chip(sage,green,"+"+habit.getValue()+" 🦌币"),new LinearLayout.LayoutParams(-2,-2));
            line.addView(left,new LinearLayout.LayoutParams(0,-2,1));
            TextView edit=label("编辑",13,green);edit.setTypeface(null,Typeface.BOLD);edit.setPadding(dp(8),dp(14),dp(8),dp(14));edit.setMinHeight(dp(48));
            edit.setOnClickListener(v->editHabit(name));line.addView(edit);
            TextView del=label("删除",13,rust);del.setTypeface(null,Typeface.BOLD);del.setPadding(dp(8),dp(14),dp(8),dp(14));del.setMinHeight(dp(48));
            del.setOnClickListener(v->confirm("删除健康事件","删除“"+name+"”？已经获得的🦌币不会追回。",s->s.removeHabit(name)));line.addView(del);
            event.addView(line);
        }
        section("消费与借贷");
        LinearLayout general=card();
        LinearLayout priceRow=row();
        TextView priceLabel=label("一次 🦌 价格",15,ink);priceRow.addView(priceLabel,new LinearLayout.LayoutParams(0,-2,1));
        TextView price=label(state.config.price+" 🦌币",15,green);price.setTypeface(Typeface.create(Typeface.MONOSPACE,Typeface.BOLD));priceRow.addView(price);
        general.addView(priceRow);
        divider(general);
        LinearLayout bankRow=row();
        TextView bankLabel=label("银行贷款",15,ink);bankRow.addView(bankLabel,new LinearLayout.LayoutParams(0,-2,1));
        bankRow.addView(chip(sage,state.config.bank?green:muted,state.config.bank?"已开启":"已关闭"));
        general.addView(bankRow);
        hint(general,"利率 "+state.config.bankRate+"% · 期限 "+state.config.bankDays+" 天");
        outlineAction(general,"修改设置",this::editGeneralSettings);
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
    private void statCell(LinearLayout parent,String name,long value,String unit) {
        LinearLayout cell=new LinearLayout(this);cell.setOrientation(LinearLayout.VERTICAL);
        text(cell,name,11,muted);
        TextView v=text(cell,String.valueOf(value),22,ink);v.setTypeface(Typeface.create(Typeface.MONOSPACE,Typeface.BOLD));v.setPadding(0,dp(2),0,dp(2));
        text(cell,unit,11,muted);
        parent.addView(cell,new LinearLayout.LayoutParams(0,-2,1));
    }
    private void profile() {
        LinearLayout hero=card();hero.setBackground(hero());hero.setElevation(dp(3));
        text(hero,"累计记录",12,lime);
        TextView big=text(hero,state.purchases+" 次 🦌",34,white);big.setTypeface(null,Typeface.BOLD);big.setPadding(0,dp(2),0,dp(2));
        text(hero,state.bankBlocked(LocalDate.now())?"老赖 · 银行贷款暂停":"银行信用正常",12,lime);
        if(!state.sharkTitle().isEmpty()) text(hero,state.sharkTitle(),12,white);
        section("统计");
        LinearLayout grid=card();
        LinearLayout r1=row();statCell(r1,"累计赚取",state.earned,"🦌币");vDivider(r1);statCell(r1,"累计消费",state.spent,"🦌币");grid.addView(r1);
        divider(grid);
        LinearLayout r2=row();statCell(r2,"累计借贷",state.borrowed,"🦌币");vDivider(r2);statCell(r2,"累计利息",state.interestPaid,"🦌币");grid.addView(r2);
        divider(grid);
        LinearLayout r3=row();statCell(r3,"打卡次数",state.checks.size(),"次");vDivider(r3);statCell(r3,"当前负债",debt(),"🦌币");grid.addView(r3);
        if(!state.titles.isEmpty()) {
            section("称号记录");
            LinearLayout titles=card();
            for(String t:state.titles) {
                LinearLayout line=row();
                line.addView(chip(sage,green,"称号"),new LinearLayout.LayoutParams(-2,-2));
                TextView name=label(t,14,ink);name.setPadding(dp(10),0,0,0);line.addView(name);
                titles.addView(line);
            }
        }
        section("设置");
        LinearLayout settings=card();
        menuRow(settings,"健康事件","已启用 "+state.config.habits.size()+" 项",()->navigate("设置"));
        divider(settings);
        menuRow(settings,"消费与借贷","一次 🦌 "+state.config.price+" 🦌币 · 银行贷款"+(state.config.bank?"开启":"关闭"),()->navigate("设置"));
        section("更多");
        LinearLayout more=card();
        menuRow(more,"玩法说明","打卡、赚币、借贷与定期",()->navigate("玩法说明"));
    }
    private void guide() {
        LinearLayout c=card();
        TextView title=text(c,"健康打卡赚🦌币，攒够了就买一次 🦌。",19,green);title.setTypeface(null,Typeface.BOLD);title.setPadding(0,dp(4),0,dp(10));
        TextView body=text(c,"打卡赚🦌币\n运动、饮食、睡眠达标后打卡。\n\n攒币买一次 🦌\n用可用余额支付，价格可在「设置」中修改。\n\n自定义健康事件\n在「我的 → 设置」点“＋ 添加事件”，分别填写名称和奖励币数，保存后立即生效。\n\n借款与还款\n在「钱包」主动申请和还款。到期未还进入逾期，银行逾期期间暂停银行贷款。\n\n存定期赚利息\n封存期间无法动用，到期本息进入余额。",15,ink);
        body.setLineSpacing(dp(3),1f);
        action(c,"去打卡",()->navigate("今日"));
    }
}
