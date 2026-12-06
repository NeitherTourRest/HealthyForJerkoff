package org.healthyforjerkoff;

import android.app.*;
import android.os.Bundle;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.content.res.ColorStateList;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.animation.ObjectAnimator;
import android.text.InputType;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.*;
import java.io.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

public final class MainActivity extends Activity {
    private Engine state;
    private Store store;
    private LinearLayout content;
    private String page="今日";
    private int calYear,calMonth;
    private LocalDate calSelected;
    private ScrollView mainScroll;
    private int savedScrollY;
    private boolean scrollToCalendarDetail;
    private View calendarDetailView;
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
    private Drawable ripple(int fill,int radius,int rippleColor) {
        GradientDrawable content=shape(fill,radius);
        GradientDrawable mask=shape(Color.WHITE,radius);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor),content,mask);
    }
    private Drawable rippleOutlined(int fill,int radius,int stroke,int rippleColor) {
        GradientDrawable content=shape(fill,radius,stroke);
        GradientDrawable mask=shape(Color.WHITE,radius);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor),content,mask);
    }
    private Drawable rippleOnly(int radius) {
        return new RippleDrawable(ColorStateList.valueOf(Color.argb(38,35,62,50)),null,radius>0?shape(Color.WHITE,radius):null);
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
        LinearLayout head=row();head.setPadding(0,dp(16),0,dp(8));
        View bar=new View(this);bar.setBackground(shape(lime,2));
        head.addView(bar,new LinearLayout.LayoutParams(dp(4),dp(16)));
        TextView t=label(title,18,ink);t.setTypeface(null,Typeface.BOLD);t.setPadding(dp(9),0,0,0);
        head.addView(t);
        content.addView(head);
    }
    private TextView action(LinearLayout p,String title,Runnable r) {
        TextView t=new TextView(this);t.setText(title);t.setTextSize(15);t.setTypeface(null,Typeface.BOLD);t.setTextColor(ink);
        t.setGravity(Gravity.CENTER);t.setPadding(dp(16),dp(14),dp(16),dp(14));t.setMinHeight(dp(48));t.setBackground(ripple(lime,16,Color.argb(55,32,42,36)));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(12);p.addView(t,lp);
        t.setOnClickListener(v->r.run());return t;
    }
    private TextView outlineAction(LinearLayout p,String title,Runnable r) {
        TextView t=new TextView(this);t.setText(title);t.setTextSize(14);t.setTypeface(null,Typeface.BOLD);t.setTextColor(green);
        t.setGravity(Gravity.CENTER);t.setPadding(dp(16),dp(12),dp(16),dp(12));t.setMinHeight(dp(48));t.setBackground(rippleOutlined(white,14,lineC,Color.argb(40,35,62,50)));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(10);p.addView(t,lp);
        t.setOnClickListener(v->r.run());return t;
    }
    private TextView smallAction(String title,Runnable r) {
        TextView t=new TextView(this);t.setText(title);t.setTextSize(13);t.setTypeface(null,Typeface.BOLD);t.setTextColor(ink);
        t.setGravity(Gravity.CENTER);t.setPadding(dp(14),dp(9),dp(14),dp(9));t.setMinHeight(dp(48));t.setBackground(ripple(lime,12,Color.argb(55,32,42,36)));
        t.setOnClickListener(v->r.run());return t;
    }
    private void toast(String s) { Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }
    private void navigate(String p) {
        if(!p.equals(page)){mainScroll=null;savedScrollY=0;}
        scrollToCalendarDetail=false;
        page=p;show();
    }
    private String tabOf(String p) {
        if(p.equals("钱包") || p.equals("账单") || p.equals("银行贷款") || p.equals("高利贷")) return "钱包";
        if(p.equals("今日")) return "今日";
        return "我的";
    }
    private void show() {
        if(mainScroll!=null)savedScrollY=mainScroll.getScrollY();
        calendarDetailView=null;
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(paper);
        root.setPadding(0,dp(22),0,0);setContentView(root);
        ScrollView scroll=new ScrollView(this);mainScroll=scroll;root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(20),0,dp(20),dp(26));scroll.addView(content);
        TextView brand=text(content,"stay healthy for 🦌",17,green);
        brand.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        brand.setLetterSpacing(0.01f);
        brand.setPadding(0,0,0,dp(6));
        String parent=tabOf(page);
        if(!page.equals(parent)) {
            TextView back=label("‹ 返回"+parent,13,green);back.setTypeface(null,Typeface.BOLD);back.setPadding(dp(6),dp(12),dp(6),dp(12));
            back.setMinHeight(dp(48));
            back.setBackground(rippleOnly(12));
            back.setOnClickListener(v->navigate(parent));content.addView(back);
        }
        TextView title=text(content,page,30,ink);title.setTypeface(null,Typeface.BOLD);title.setPadding(0,0,0,dp(4));
        switch(page) {
            case "今日": today();break; case "钱包":wallet();break;case "设置":settings();break;
            case "银行贷款":case "高利贷":loans();break;case "账单":ledger();break;
            case "健康日历":calendar();break;case "成就":achievements();break;
            case "玩法说明":guide();break;default:profile();
        }
        View topLine=new View(this);topLine.setBackgroundColor(lineC);root.addView(topLine,new LinearLayout.LayoutParams(-1,dp(1)));
        LinearLayout nav=new LinearLayout(this);nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(white);nav.setPadding(dp(14),dp(10),dp(14),dp(12));root.addView(nav);
        for(String tab:TABS) {
            boolean on=tab.equals(parent);
            TextView t=new TextView(this);t.setText(tab);t.setTextSize(14);t.setGravity(Gravity.CENTER);
            t.setTextColor(on?ink:muted);t.setTypeface(null,on?Typeface.BOLD:Typeface.NORMAL);
            t.setBackground(on?ripple(lime,14,Color.argb(55,35,62,50)):rippleOnly(14));
            t.setPadding(dp(10),dp(10),dp(10),dp(10));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(48),1);lp.setMargins(dp(4),0,dp(4),0);
            nav.addView(t,lp);t.setOnClickListener(v->navigate(tab));
        }
        content.setAlpha(0f);content.setTranslationY(dp(10));
        content.animate().alpha(1f).translationY(0f).setDuration(240).setInterpolator(new DecelerateInterpolator()).start();
        scroll.post(()->{
            if(scrollToCalendarDetail && calendarDetailView!=null) {
                scrollToCalendarDetail=false;
                scroll.smoothScrollTo(0,Math.max(0,calendarDetailView.getTop()-dp(10)));
            } else { scrollToCalendarDetail=false; scroll.scrollTo(0,savedScrollY); }
        });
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
        line.setBackground(rippleOnly(12));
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
        section("模式");
        LinearLayout modes=card();
        hint(modes,"切换模式只改变价格与银行设置，不影响事件");
        for(Engine.Mode mode:state.modes) {
            String name=mode.name;
            LinearLayout line=row();line.setPadding(0,dp(10),0,dp(10));
            line.setBackground(rippleOnly(12));
            LinearLayout col=new LinearLayout(this);col.setOrientation(LinearLayout.VERTICAL);
            TextView nameView=label(name,16,ink);nameView.setTypeface(null,Typeface.BOLD);col.addView(nameView);
            hint(col,mode.price+" 🦌币 / 次 · "+(mode.bank?"银行 "+mode.bankRate+"% · "+mode.bankDays+" 天":"贷款关闭")+(mode.builtin?" · 内置":""));
            line.addView(col,new LinearLayout.LayoutParams(0,-2,1));
            if(name.equals(state.currentModeName())) line.addView(chip(sage,green,"当前"));
            if(!mode.builtin) {
                TextView del=label("删除",13,rust);del.setTypeface(null,Typeface.BOLD);del.setPadding(dp(8),dp(14),dp(8),dp(14));del.setMinHeight(dp(48));
                del.setOnClickListener(v->confirm("删除模式","删除自定义模式“"+name+"”？",s->s.removeMode(name)));
                line.addView(del);
            }
            line.setOnClickListener(v->confirm("切换到"+name,"一次 🦌 "+mode.price+" 🦌币\n银行贷款 "+(mode.bank?"开启":"关闭")+" · "+mode.bankRate+"% · "+mode.bankDays+" 天",s->s.applyMode(name)));
            modes.addView(line);
            divider(modes);
        }
        outlineAction(modes,"保存当前设置为模式",this::saveModeDialog);
        section("事件池");
        LinearLayout pool=card();
        hint(pool,"启用的事件会出现在今日打卡，停用不会删除");
        for(Map.Entry<String,Integer> entry:state.habitPool.entrySet()) {
            String name=entry.getKey();
            boolean active=state.config.habits.containsKey(name);
            LinearLayout line=row();line.setPadding(0,dp(8),0,dp(8));
            LinearLayout col=new LinearLayout(this);col.setOrientation(LinearLayout.VERTICAL);
            TextView nameView=label(name,15,active?ink:muted);nameView.setTypeface(null,Typeface.BOLD);col.addView(nameView);
            LinearLayout links=row();
            links.addView(chip(sage,green,"+"+entry.getValue()+" 🦌币"),new LinearLayout.LayoutParams(-2,-2));
            TextView edit=label("编辑",12,green);edit.setTypeface(null,Typeface.BOLD);edit.setPadding(dp(10),dp(6),dp(10),dp(6));edit.setMinHeight(dp(48));
            edit.setOnClickListener(v->editPoolEvent(name));links.addView(edit);
            TextView del=label("删除",12,rust);del.setTypeface(null,Typeface.BOLD);del.setPadding(dp(10),dp(6),dp(10),dp(6));del.setMinHeight(dp(48));
            del.setOnClickListener(v->confirm("从事件池删除","删除“"+name+"”？若已启用，会同时从今日打卡移除。",s->s.removeEvent(name)));links.addView(del);
            col.addView(links);
            line.addView(col,new LinearLayout.LayoutParams(0,-2,1));
            Switch sw=new Switch(this);sw.setChecked(active);sw.setMinHeight(dp(48));
            sw.setThumbTintList(ColorStateList.valueOf(active?green:Color.rgb(154,166,148)));
            sw.setTrackTintList(ColorStateList.valueOf(active?sage:lineC));
            sw.setOnCheckedChangeListener((b,checked)->{ if(!transact(s->s.setEventActive(name,checked)))show(); });
            line.addView(sw);
            pool.addView(line);
            divider(pool);
        }
        action(pool,"＋ 添加事件",()->editPoolEvent(null));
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
    private void saveModeDialog() {
        LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(24),0,dp(24),0);
        EditText name=field(form,"模式名称","",false);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("保存当前设置为模式").setView(form).setNegativeButton("取消",null).setPositiveButton("保存",null).create();
        dialog.setOnShowListener(d->dialog.getButton(-1).setOnClickListener(v->{
            String clean=name.getText().toString().trim();
            if(clean.isEmpty()){name.setError("请输入模式名称");return;}
            if(transact(s->s.saveMode(clean)))dialog.dismiss();
        }));dialog.show();
    }
    private void editPoolEvent(String oldName) {
        LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(24),0,dp(24),0);
        EditText name=field(form,"事件名称",oldName==null?"":oldName,false);
        EditText reward=field(form,"奖励币数",oldName==null?"":String.valueOf(state.habitPool.get(oldName)),true);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(oldName==null?"添加到事件池":"编辑事件").setView(form).setNegativeButton("取消",null).setPositiveButton("保存",null).create();
        dialog.setOnShowListener(d->dialog.getButton(-1).setOnClickListener(v->{
            try{
                String clean=name.getText().toString().trim();
                if(clean.isEmpty()){name.setError("请输入事件名称");return;}
                int coins=Integer.parseInt(reward.getText().toString());
                if(coins<=0){reward.setError("请输入正整数");return;}
                boolean saved=transact(s->{if(oldName==null)s.addEvent(clean,coins);else s.updateEvent(oldName,clean,coins,LocalDate.now());});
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
    private void statCell(LinearLayout parent,String name,String value,String unit) {
        LinearLayout cell=new LinearLayout(this);cell.setOrientation(LinearLayout.VERTICAL);
        text(cell,name,11,muted);
        TextView v=text(cell,value,22,ink);v.setTypeface(Typeface.create(Typeface.MONOSPACE,Typeface.BOLD));v.setPadding(0,dp(2),0,dp(2));
        text(cell,unit,11,muted);
        parent.addView(cell,new LinearLayout.LayoutParams(0,-2,1));
    }
    private void profile() {
        LocalDate now=LocalDate.now();
        LinearLayout hero=card();hero.setBackground(hero());hero.setElevation(dp(3));
        text(hero,"累计 🦌 次数",12,lime);
        TextView big=text(hero,state.purchases+" 次 🦌",34,white);big.setTypeface(null,Typeface.BOLD);big.setPadding(0,dp(2),0,dp(2));
        text(hero,state.bankBlocked(now)?"老赖 · 银行贷款暂停":"银行信用正常",12,lime);
        if(!state.sharkTitle().isEmpty()) text(hero,state.sharkTitle(),12,white);
        section("统计");
        LinearLayout grid=card();
        LinearLayout r1=row();statCell(r1,"累计赚取",String.valueOf(state.earned),"🦌币");vDivider(r1);statCell(r1,"累计消费",String.valueOf(state.spent),"🦌币");grid.addView(r1);
        divider(grid);
        LinearLayout r2=row();statCell(r2,"累计借贷",String.valueOf(state.borrowed),"🦌币");vDivider(r2);statCell(r2,"累计利息",String.valueOf(state.interestPaid),"🦌币");grid.addView(r2);
        divider(grid);
        LinearLayout r3=row();statCell(r3,"打卡次数",String.valueOf(state.checks.size()),"次");vDivider(r3);statCell(r3,"当前负债",String.valueOf(debt()),"🦌币");grid.addView(r3);
        divider(grid);
        long since=state.daysSinceLastPurchase(now);
        LinearLayout r4=row();
        statCell(r4,"距上次 🦌",since<0?"从未":String.valueOf(since),since<0?"距安装 "+state.daysSinceCreated(now)+" 天":"天");
        vDivider(r4);
        statCell(r4,"已坚持",String.valueOf(state.daysSinceCreated(now)),"天");
        grid.addView(r4);
        section("成就");
        LinearLayout achCard=card();
        List<String> active=state.currentAchievements(now);
        if(active.isEmpty()) hint(achCard,"继续打卡或戒🦌，解锁第一个称号");
        else for(String id:active) {
            Ach def=achById(id);
            if(def==null)continue;
            LinearLayout line=row();line.setPadding(0,dp(6),0,dp(6));
            line.addView(achBadge(def));
            TextView tag=label(def.permanent?"永久":"暂时",11,def.permanent?green:muted);tag.setPadding(dp(8),0,0,0);line.addView(tag);
            achCard.addView(line);
        }
        section("功能");
        LinearLayout row1=row();
        row1.addView(featureTile("📅","健康日历","健康指数与每日事件",()->navigate("健康日历")),tileParams(true));
        row1.addView(featureTile("🏆","成就","9 个称号与进度",()->navigate("成就")),tileParams(false));
        content.addView(row1,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout row2=row();
        row2.addView(featureTile("⚙️","设置","模式、事件池与价格",()->navigate("设置")),tileParams(true));
        row2.addView(featureTile("📖","玩法说明","核心玩法一览",()->navigate("玩法说明")),tileParams(false));
        content.addView(row2,new LinearLayout.LayoutParams(-1,-2));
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
    }
    private LinearLayout.LayoutParams tileParams(boolean left) {
        float scale=Math.min(1.5f,Math.max(1f,getResources().getConfiguration().fontScale));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(Math.round(132*scale)),1);
        lp.setMargins(left?0:dp(6),0,left?dp(6):0,dp(12));
        return lp;
    }
    private LinearLayout featureTile(String emoji,String title,String subtitle,Runnable action) {
        LinearLayout tile=new LinearLayout(this);tile.setOrientation(LinearLayout.VERTICAL);
        tile.setPadding(dp(14),dp(12),dp(14),dp(12));tile.setBackground(rippleOutlined(white,18,lineC,Color.argb(30,35,62,50)));
        TextView icon=new TextView(this);icon.setText(emoji);icon.setTextSize(18);icon.setGravity(Gravity.CENTER);
        icon.setBackground(shape(sage,12));
        tile.addView(icon,new LinearLayout.LayoutParams(dp(38),dp(38)));
        TextView t=label(title,15,ink);t.setTypeface(null,Typeface.BOLD);t.setPadding(0,dp(10),0,0);
        t.setMaxLines(1);t.setEllipsize(android.text.TextUtils.TruncateAt.END);tile.addView(t);
        TextView s=label(subtitle,11,muted);s.setMaxLines(2);s.setEllipsize(android.text.TextUtils.TruncateAt.END);tile.addView(s);
        tile.setOnClickListener(v->action.run());
        return tile;
    }
    private static final class Ach {
        final String id,name,condition,emoji,chain,unit;
        final boolean permanent;
        final int threshold,bg,fg;
        Ach(String id,String name,String condition,String emoji,String chain,String unit,boolean permanent,int threshold,int bg,int fg) {
            this.id=id;this.name=name;this.condition=condition;this.emoji=emoji;this.chain=chain;this.unit=unit;
            this.permanent=permanent;this.threshold=threshold;this.bg=bg;this.fg=fg;
        }
    }
    private List<Ach> achDefs() {
        List<Ach> defs=new ArrayList<>();
        defs.add(new Ach("daoge","导哥","累计 🦌 78 次","🦌","dao","次",true,78,Color.rgb(247,235,200),Color.rgb(138,106,31)));
        defs.add(new Ach("zilv","自律哥","连续 7 天完成全部打卡","✅","full","天",false,7,sage,green));
        defs.add(new Ach("jiankang","健康哥哥","连续 30 天完成全部打卡","💪","full","天",false,30,green,lime));
        defs.add(new Ach("xianzhe","贤者","距上次 🦌 满 7 天","🧘","abstain","天",false,7,Color.rgb(240,234,251),Color.rgb(89,58,119)));
        defs.add(new Ach("daxianzhe","大贤者","距上次 🦌 满 30 天","✨","abstain","天",false,30,Color.rgb(227,214,247),Color.rgb(74,46,99)));
        defs.add(new Ach("shengxian","圣贤","距上次 🦌 满 90 天","🌟","abstain","天",false,90,Color.rgb(247,235,200),Color.rgb(138,106,31)));
        defs.add(new Ach("tongshen","铜肾","连续 3 天每天 🦌","🥉","kidney","天",false,3,Color.rgb(243,226,211),Color.rgb(138,75,42)));
        defs.add(new Ach("tieshen","铁肾","连续 7 天每天 🦌","🥈","kidney","天",false,7,Color.rgb(236,239,240),Color.rgb(74,90,96)));
        defs.add(new Ach("zuanshishen","钻石肾","连续 30 天每天 🦌","💎","kidney","天",false,30,Color.rgb(227,243,248),Color.rgb(46,107,133)));
        return defs;
    }
    private Ach achById(String id) {
        for(Ach def:achDefs()) if(def.id.equals(id))return def;
        return null;
    }
    private long achProgress(String id) {
        LocalDate now=LocalDate.now();
        switch(id) {
            case "daoge": return state.purchases;
            case "zilv": case "jiankang": return state.allCompleteStreak(now);
            case "xianzhe": case "daxianzhe": case "shengxian": {
                long days=state.daysSinceLastPurchase(now);
                return days<0?state.daysSinceCreated(now):days;
            }
            case "tongshen": case "tieshen": case "zuanshishen": return state.purchaseDayStreak(now);
        }
        return 0;
    }
    private TextView achBadge(Ach def) {
        TextView badge=new TextView(this);badge.setText(def.emoji+" "+def.name);badge.setTextSize(14);badge.setTypeface(null,Typeface.BOLD);
        badge.setTextColor(def.fg);
        GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{def.bg,shade(def.bg,0.9f)});
        bg.setCornerRadius(dp(14));
        if(def.permanent)bg.setStroke(dp(1),Color.argb(120,138,106,31));
        badge.setBackground(bg);
        badge.setPadding(dp(14),dp(8),dp(14),dp(8));
        return badge;
    }
    private int shade(int color,float factor) {
        int r=Math.min(255,Math.round(Color.red(color)*factor));
        int g=Math.min(255,Math.round(Color.green(color)*factor));
        int b=Math.min(255,Math.round(Color.blue(color)*factor));
        return Color.rgb(r,g,b);
    }
    private void achievements() {
        LocalDate now=LocalDate.now();
        List<String> active=state.currentAchievements(now);
        List<Ach> defs=achDefs();
        LinearLayout summary=card();
        TextView head=text(summary,"当前生效称号 "+active.size()+" 个",18,ink);head.setTypeface(null,Typeface.BOLD);
        hint(summary,active.isEmpty()?"继续打卡或保持自律，解锁第一个称号":"暂时成就需要持续满足条件，条件失效会消失");
        LinearLayout list=card();
        for(int i=0;i<defs.size();i++) {
            Ach def=defs.get(i);
            boolean on=active.contains(def.id);
            boolean surpassed=false;
            if(!on)for(Ach other:defs) if(other.chain.equals(def.chain)&&other.threshold>def.threshold&&active.contains(other.id)){surpassed=true;break;}
            LinearLayout entry=new LinearLayout(this);entry.setOrientation(LinearLayout.VERTICAL);entry.setPadding(0,dp(8),0,dp(8));
            LinearLayout top=row();
            TextView badge=achBadge(def);
            if(!on)badge.getBackground().setAlpha(surpassed?190:140);
            top.addView(badge);
            View spacer=new View(this);top.addView(spacer,new LinearLayout.LayoutParams(0,-2,1));
            String status=on?"已解锁":surpassed?"已进阶":"未解锁";
            top.addView(chip(on?lime:surpassed?Color.rgb(240,234,251):sage,on?ink:surpassed?Color.rgb(89,58,119):muted,status));
            entry.addView(top);
            text(entry,def.condition+" · "+(def.permanent?"永久":"暂时"),13,muted);
            long progress=achProgress(def.id);
            long capped=Math.min(progress,def.threshold);
            LinearLayout track=new LinearLayout(this);track.setOrientation(LinearLayout.HORIZONTAL);track.setBackground(shape(sage,3));
            View fill=new View(this);fill.setBackground(shape(on?green:Color.rgb(154,166,148),3));
            track.addView(fill,new LinearLayout.LayoutParams(0,dp(6),Math.max(0,capped)));
            if(capped<def.threshold)track.addView(new View(this),new LinearLayout.LayoutParams(0,dp(6),def.threshold-capped));
            LinearLayout.LayoutParams trackLp=new LinearLayout.LayoutParams(-1,dp(6));trackLp.topMargin=dp(8);entry.addView(track,trackLp);
            String progressText=on?"已达成 · "+progress+" "+def.unit:"进度 "+capped+"/"+def.threshold+" "+def.unit;
            TextView p=label(progressText,12,on?green:muted);p.setPadding(0,dp(4),0,0);entry.addView(p);
            list.addView(entry);
            if(i<defs.size()-1)divider(list);
        }
    }
    private void calendar() {
        LocalDate today=LocalDate.now();
        if(calYear==0){calYear=today.getYear();calMonth=today.getMonthValue();}
        LinearLayout nav=row();
        TextView prev=label("‹",20,green);prev.setGravity(Gravity.CENTER);prev.setMinWidth(dp(48));prev.setMinHeight(dp(48));
        prev.setBackground(rippleOnly(12));
        prev.setOnClickListener(v->shiftMonth(-1));nav.addView(prev);
        TextView month=label(calYear+"年"+calMonth+"月",17,ink);month.setTypeface(null,Typeface.BOLD);month.setGravity(Gravity.CENTER);
        nav.addView(month,new LinearLayout.LayoutParams(0,-2,1));
        TextView next=label("›",20,green);next.setGravity(Gravity.CENTER);next.setMinWidth(dp(48));next.setMinHeight(dp(48));
        next.setBackground(rippleOnly(12));
        next.setOnClickListener(v->shiftMonth(1));nav.addView(next);
        content.addView(nav);
        LinearLayout weekdays=row();
        for(String w:new String[]{"一","二","三","四","五","六","日"}) {
            TextView t=label(w,11,muted);t.setGravity(Gravity.CENTER);weekdays.addView(t,new LinearLayout.LayoutParams(0,-2,1));
        }
        YearMonth ym=YearMonth.of(calYear,calMonth);
        int offset=ym.atDay(1).getDayOfWeek().getValue()-1;
        int days=ym.lengthOfMonth();
        int cells=((offset+days+6)/7)*7;
        LinearLayout grid=card();
        grid.addView(weekdays);
        for(int start=0;start<cells;start+=7) {
            LinearLayout week=row();
            for(int i=0;i<7;i++) {
                int dayNum=start+i-offset+1;
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(46),1);lp.setMargins(dp(2),dp(2),dp(2),dp(2));
                if(dayNum<1 || dayNum>days) { week.addView(new View(this),lp);continue; }
                LocalDate date=ym.atDay(dayNum);
                int health=state.healthIndex(date);
                TextView cell=new TextView(this);cell.setText(String.valueOf(dayNum));cell.setGravity(Gravity.CENTER);cell.setTextSize(12);
                GradientDrawable cellBg=shape(healthColor(health),10);
                if(date.equals(today))cellBg.setStroke(dp(2),health>=75?lime:green);
                else if(date.equals(calSelected))cellBg.setStroke(dp(2),ink);
                cell.setBackground(new RippleDrawable(ColorStateList.valueOf(health>=75?Color.argb(90,255,255,255):Color.argb(45,35,62,50)),cellBg,shape(Color.WHITE,10)));
                cell.setTextColor(health>=75?white:ink);
                if(date.isAfter(today))cell.setAlpha(0.35f);
                cell.setOnClickListener(v->{calSelected=date;scrollToCalendarDetail=true;show();});
                week.addView(cell,lp);
            }
            grid.addView(week);
        }
        LinearLayout legend=row();
        for(int level:new int[]{0,25,50,75,100}) {
            View swatch=new View(this);swatch.setBackground(shape(healthColor(level),4));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(14),dp(14));lp.rightMargin=dp(4);legend.addView(swatch,lp);
        }
        legend.addView(label("少 → 多",11,muted));
        content.addView(legend);
        hint(content,"健康指数 = 完成度 × 80 + 全勤 20 − 每次🦌 20（扣分上限 40）");
        if(calSelected!=null) {
            LinearLayout detail=card();
            TextView title=label(calSelected+" · 健康指数 "+state.healthIndex(calSelected),16,ink);title.setTypeface(null,Typeface.BOLD);detail.addView(title);
            List<String> events=state.eventsOn(calSelected);
            if(events.isEmpty())hint(detail,"当天没有记录");
            for(String event:events) {
                LinearLayout line=row();line.setPadding(0,dp(4),0,dp(4));
                View dot=new View(this);dot.setBackground(shape(eventColor(eventKind(event)),4));
                LinearLayout.LayoutParams dotLp=new LinearLayout.LayoutParams(dp(8),dp(8));dotLp.rightMargin=dp(8);
                line.addView(dot,dotLp);
                TextView t=label(event,13,ink);line.addView(t,new LinearLayout.LayoutParams(0,-2,1));
                detail.addView(line);
            }
            calendarDetailView=detail;
        }
    }
    private void shiftMonth(int delta) {
        YearMonth ym=YearMonth.of(calYear,calMonth).plusMonths(delta);
        calYear=ym.getYear();calMonth=ym.getMonthValue();calSelected=null;
        mainScroll=null;savedScrollY=0;scrollToCalendarDetail=false;show();
    }
    private int healthColor(int health) {
        if(health>=100)return green;
        if(health>=75)return Color.rgb(103,163,78);
        if(health>=50)return Color.rgb(156,203,120);
        if(health>=25)return Color.rgb(195,223,164);
        if(health>0)return Color.rgb(220,234,200);
        return Color.rgb(239,242,234);
    }
    private String eventKind(String text) {
        if(text.startsWith("购买一次"))return "购买";
        if(text.contains("放款"))return "借款";
        if(text.startsWith("主动还款"))return "还款";
        if(text.startsWith("存入定期"))return "定期";
        if(text.startsWith("定期到期"))return "到期";
        if(text.contains("逾期"))return "逾期";
        if(text.contains("结算")||text.contains("结转"))return "换期";
        return "打卡";
    }
    private int eventColor(String kind) {
        switch(kind) {
            case "购买":return Color.rgb(138,106,31);
            case "借款":return Color.rgb(89,58,119);
            case "还款":return green;
            case "定期":return muted;
            case "到期":return Color.rgb(46,107,133);
            case "逾期":return rust;
            case "换期":return Color.rgb(160,170,158);
            default:return Color.rgb(103,163,78);
        }
    }
    private void guide() {
        LinearLayout c=card();
        TextView title=text(c,"健康打卡赚🦌币，攒够了就买一次 🦌。",19,green);title.setTypeface(null,Typeface.BOLD);title.setPadding(0,dp(4),0,dp(10));
        TextView body=text(c,"打卡赚🦌币\n完成今日启用的事件后打卡，奖励进入余额。\n\n攒币买一次 🦌\n用可用余额支付，价格可在「设置」中修改。\n\n模式与事件池\n「我的 → 设置」可切换贤者、正常、强🦌灰飞烟灭模式，也能保存自己的模式。事件池里可以增删事件，再用开关选择哪些出现在今日。\n\n成就与健康日历\n「我的」查看称号进度；「健康日历」按天回看健康指数与事件。\n\n借款与还款\n在「钱包」主动申请和还款。到期未还进入逾期，银行逾期期间暂停银行贷款。\n\n存定期赚利息\n封存期间无法动用，到期本息进入余额。",15,ink);
        body.setLineSpacing(dp(3),1f);
        action(c,"去打卡",()->navigate("今日"));
    }
}
