package com.sushicashier.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    static final double PRICE=12.50; static final int TARGET=200;
    LinearLayout root, invoicesBox; TextView summary, status;
    ArrayList<Invoice> invoices=new ArrayList<>();
    android.content.SharedPreferences prefs;

    static class Invoice {
        int pieces; double paid; long time;
        Invoice(int p,double a,long t){pieces=p;paid=a;time=t;}
        double total(){return pieces*PRICE;}
        double change(){return paid-total();}
    }

    int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    TextView tv(String s,int sp){ TextView t=new TextView(this); t.setText(s); t.setTextSize(sp); t.setTextColor(Color.rgb(35,35,35)); t.setPadding(dp(12),dp(8),dp(12),dp(8)); return t; }
    Button btn(String s){Button b=new Button(this); b.setText(s); return b;}

    @Override public void onCreate(Bundle b){super.onCreate(b); prefs=getSharedPreferences("day",0); load(); build();}
    void build(){
        ScrollView sv=new ScrollView(this); root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(10),dp(10),dp(10),dp(10)); sv.addView(root); setContentView(sv);
        TextView title=tv("🍣 كاشير السوشي",24); title.setGravity(Gravity.CENTER); root.addView(title);
        TextView price=tv("سعر القطعة: 12.50 ج    |    هدف اليوم: 200 قطعة = 2,500 ج",16); price.setGravity(Gravity.CENTER); root.addView(price);
        summary=tv("",17); summary.setBackgroundColor(Color.rgb(245,245,245)); root.addView(summary);
        Button add=btn("➕ فاتورة جديدة"); add.setOnClickListener(v->newInvoice()); root.addView(add);
        Button newDay=btn("🔄 بدء يوم جديد"); newDay.setOnClickListener(v->resetDay()); root.addView(newDay);
        status=tv("",15); root.addView(status);
        invoicesBox=new LinearLayout(this); invoicesBox.setOrientation(LinearLayout.VERTICAL); root.addView(invoicesBox);
        refresh();
    }
    void newInvoice(){
        LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        EditText pieces=new EditText(this); pieces.setHint("عدد القطع"); pieces.setInputType(2); box.addView(pieces);
        EditText paid=new EditText(this); paid.setHint("الفلوس المدفوعة"); paid.setInputType(2|8192); box.addView(paid);
        TextView calc=tv("",16); box.addView(calc);
        pieces.setOnKeyListener((v,k,e)->{calc.setText(calcText(pieces,paid));return false;});
        paid.setOnKeyListener((v,k,e)->{calc.setText(calcText(pieces,paid));return false;});
        new AlertDialog.Builder(this).setTitle("فاتورة جديدة").setView(box)
        .setPositiveButton("حفظ الفاتورة",(d,w)->{
            try{int p=Integer.parseInt(pieces.getText().toString()); double a=Double.parseDouble(paid.getText().toString()); if(p<=0)throw new Exception(); invoices.add(new Invoice(p,a,System.currentTimeMillis())); save(); refresh();}
            catch(Exception ex){Toast.makeText(this,"دخل عدد القطع والمبلغ بشكل صحيح",Toast.LENGTH_SHORT).show();}
        }).setNegativeButton("إلغاء",null).show();
    }
    String calcText(EditText p,EditText a){try{int n=Integer.parseInt(p.getText().toString());double x=Double.parseDouble(a.getText().toString());return String.format(Locale.US,"الإجمالي: %.2f ج | الباقي: %.2f ج",n*PRICE,x-n*PRICE);}catch(Exception e){return "الإجمالي والباقي يظهران هنا";}}
    void refresh(){
        int pieces=0;double collected=0,total=0;
        for(Invoice i:invoices){pieces+=i.pieces;collected+=i.paid;total+=i.total();}
        summary.setText(String.format(Locale.US,"اليوم: %d فاتورة\n🍣 المباع: %d / %d قطعة\n💰 قيمة الفواتير: %.2f ج\n💵 المدفوع: %.2f ج\n📦 المتبقي: %d قطعة",invoices.size(),pieces,TARGET,total,collected,Math.max(0,TARGET-pieces)));
        invoicesBox.removeAllViews();
        int no=1; SimpleDateFormat f=new SimpleDateFormat("HH:mm",Locale.getDefault());
        for(Invoice i:invoices){TextView x=tv(String.format(Locale.US,"فاتورة #%03d  •  %s\n%d قطعة × 12.50 = %.2f ج\nدفع: %.2f ج   |   الباقي: %.2f ج",no++,f.format(new Date(i.time)),i.pieces,i.total(),i.paid,i.change()),16); x.setBackgroundColor(Color.rgb(250,250,250)); invoicesBox.addView(x);}
        status.setText(pieces>=TARGET?"⚠️ وصلت لهدف 200 قطعة اليوم":"");
    }
    void save(){
        StringBuilder s=new StringBuilder(); for(Invoice i:invoices)s.append(i.pieces).append("|").append(i.paid).append("|").append(i.time).append("\n");
        prefs.edit().putString("invoices",s.toString()).apply();
    }
    void load(){String s=prefs.getString("invoices",""); for(String l:s.split("\n"))try{if(!l.isEmpty()){String[] a=l.split("\\|");invoices.add(new Invoice(Integer.parseInt(a[0]),Double.parseDouble(a[1]),Long.parseLong(a[2])));}}catch(Exception ignored){}}
    void resetDay(){new AlertDialog.Builder(this).setTitle("بدء يوم جديد؟").setMessage("سيتم تصفير فواتير اليوم الحالية.").setNegativeButton("إلغاء",null).setPositiveButton("تأكيد",(d,w)->{invoices.clear();save();refresh();}).show();}
}