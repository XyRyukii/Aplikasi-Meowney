package id.zar.keuanganstruk;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.animation.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.text.*;
import android.view.*;
import android.view.animation.*;
import android.widget.*;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.*;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import org.json.*;
import java.io.*;
import java.text.*;
import java.util.*;
import java.util.regex.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    static final int NAVY=0xFF10312E, NAVY2=0xFF1D4A44, PEACH=0xFFFF7A59, PEACH2=0xFFFFE0D1, CREAM=0xFFFFF6EC, INK=0xFF17302C, MUTED=0xFF7D8A84, LINE=0xFFF0DFCE, GOLD_DARK=0xFFB44A2B, MINT=0xFF57C7A3, AMBER=0xFFFFB25E;
    Typeface font, fontBold;
    FrameLayout root; LinearLayout content, nav;
    int tab=0; String searchQ="";String histFilter="Semua";
    JSONArray txs=new JSONArray();
    SharedPreferences prefs;
    TextRecognizer recognizer;
    Uri pendingPhoto; String pendingPhotoPath="";
    static final int REQ_PICK=11, REQ_PROFILE=12, REQ_CAMERA=13;
    String[] tabNames={"Beranda","Riwayat","Tambah","Ringkasan","Profil"};
    String[] categories={"Belanja","Makanan","Transport","Tagihan","Kesehatan","Hiburan","Lainnya"};
    String[] methods={"Tunai","QRIS","E-wallet","Kartu","Transfer"};

    protected void onCreate(Bundle b){
        super.onCreate(b);
        prefs=getSharedPreferences("data",MODE_PRIVATE);
        try{ font=Typeface.createFromAsset(getAssets(),"font.ttf"); try{fontBold=Typeface.createFromAsset(getAssets(),"font-bold.ttf");}catch(Exception e2){fontBold=Typeface.create(font,Typeface.BOLD);}}catch(Exception e){font=Typeface.DEFAULT;fontBold=Typeface.DEFAULT_BOLD;}
        load();
        handleOAuth(getIntent());
        recognizer=TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        showSplash();
    }
    protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);handleOAuth(i);}
    void load(){ try{txs=new JSONArray(prefs.getString("txs","[]"));}catch(Exception e){txs=new JSONArray();} }
    void save(){ prefs.edit().putString("txs",txs.toString()).apply(); autoBackup(); }
    int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
    GradientDrawable bg(int color,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));return g;}
    GradientDrawable bgLine(int color,int radius,int line){GradientDrawable g=bg(color,radius);g.setStroke(dp(2),line);return g;}
    TextView tv(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setTypeface(bold?fontBold:font);t.setLineSpacing(dp(3),1.08f);t.setLetterSpacing(bold?-0.015f:-0.005f);t.setIncludeFontPadding(false);return t;}
    Button btn(String s,int color,int textColor){Button b=new Button(this);b.setText(s);b.setTextColor(textColor);b.setTypeface(fontBold);b.setTextSize(15);b.setBackground(bg(color,28));b.setAllCaps(false);b.setStateListAnimator(null);b.setPadding(dp(18),dp(10),dp(18),dp(10));pressAnim(b);return b;}
    void pressAnim(View v){v.setOnTouchListener((view,ev)->{
        if(ev.getAction()==MotionEvent.ACTION_DOWN){view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            view.animate().scaleX(.955f).scaleY(.955f).alpha(.9f).setDuration(90).setInterpolator(new DecelerateInterpolator()).start();}
        else if(ev.getAction()==MotionEvent.ACTION_UP||ev.getAction()==MotionEvent.ACTION_CANCEL){
            view.animate().scaleX(1).scaleY(1).alpha(1).setDuration(420).setInterpolator(new OvershootInterpolator(2.2f)).start();}
        return false;});}
    LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    void add(LinearLayout p,View v,int w,int h,int mt){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(w,h);lp.topMargin=dp(mt);p.addView(v,lp);}
    String rp(long v){return "Rp"+NumberFormat.getNumberInstance(new Locale("id","ID")).format(v);}

    void showSplash(){
        FrameLayout f=new FrameLayout(this);f.setBackgroundColor(NAVY);
        DripsView drips=new DripsView(this);f.addView(drips,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout c=col();c.setGravity(Gravity.CENTER);
        CatView cat=new CatView(this,0);add(c,cat,dp(210),dp(210),0);
        LinearLayout pals=row();pals.setGravity(Gravity.CENTER);
        for(int pose:new int[]{1,4,3,2}){CatView pc=new CatView(this,pose);LinearLayout.LayoutParams pl=new LinearLayout.LayoutParams(dp(74),dp(74));pl.leftMargin=dp(4);pl.rightMargin=dp(4);pals.addView(pc,pl);
            pc.setTranslationY(dp(16));pc.setAlpha(0);
            pc.animate().alpha(1).translationY(0).setStartDelay(250+pose*160).setDuration(650).setInterpolator(new OvershootInterpolator(2f)).start();}
        add(c,pals,-1,-2,2);
        TextView title=tv("Meowney",36,Color.WHITE,true);title.setGravity(Gravity.CENTER);add(c,title,-1,-2,10);
        TextView sub=tv("Sebentar ya…",15,PEACH2,false);sub.setGravity(Gravity.CENTER);add(c,sub,-1,-2,4);
        ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);pb.setMax(100);pb.setProgressTintList(android.content.res.ColorStateList.valueOf(PEACH));add(c,pb,dp(210),dp(8),28);
        f.addView(c,new FrameLayout.LayoutParams(-1,-1));
        setContentView(f);
        cat.setScaleX(.6f);cat.setScaleY(.6f);cat.setAlpha(0);
        cat.animate().alpha(1).scaleX(1).scaleY(1).translationY(-dp(14)).rotation(-4f).setDuration(700).setInterpolator(new OvershootInterpolator(1.8f))
          .withEndAction(()->cat.animate().translationY(0).rotation(4f).setDuration(650).setInterpolator(new AccelerateDecelerateInterpolator())
          .withEndAction(()->cat.animate().translationY(-dp(10)).rotation(-3f).setDuration(600).start()).start()).start();
        ValueAnimator va=ValueAnimator.ofInt(0,100);va.setDuration(1700);va.setInterpolator(new DecelerateInterpolator(1.4f));va.addUpdateListener(a->pb.setProgress((int)a.getAnimatedValue()));va.start();
        new Handler(Looper.getMainLooper()).postDelayed(this::showMain,1900);
    }

    void showMain(){
        root=new FrameLayout(this);root.setBackgroundColor(NAVY);
        ScrollView sv=new ScrollView(this);sv.setFillViewport(true);
        content=col();content.setPadding(dp(22),dp(28),dp(22),dp(130));content.setBackground(new PageBg());
        sv.addView(content);root.addView(sv,new FrameLayout.LayoutParams(-1,-1));
        nav=row();nav.setBackground(bg(NAVY,34));nav.setPadding(dp(8),dp(8),dp(8),dp(8));nav.setElevation(dp(10));
        FrameLayout.LayoutParams nlp=new FrameLayout.LayoutParams(-1,dp(86),Gravity.BOTTOM);nlp.setMargins(dp(16),0,dp(16),dp(16));root.addView(nav,nlp);
        root.setClipChildren(false);nav.setClipChildren(false);nav.setClipToPadding(false);
        setContentView(root);
        render();
    }
    void render(){
        content.removeAllViews();buildNav();lastShot=null;
        if(tab==0)pageHome();else if(tab==1)pageHistory();else if(tab==2)pageAdd();else if(tab==3)pageSummary();else pageProfile();
        for(int i=0;i<content.getChildCount();i++){View ch=content.getChildAt(i);ch.setAlpha(0);ch.setTranslationY(dp(42));ch.setScaleX(.94f);ch.setScaleY(.94f);ch.setRotationX(7f);ch.setCameraDistance(dp(1400));
            ch.animate().alpha(1).translationY(0).scaleX(1).scaleY(1).rotationX(0).setStartDelay(Math.min(i,12)*55).setDuration(620).setInterpolator(new OvershootInterpolator(1.15f)).start();}
    }
    void buildNav(){
        nav.removeAllViews();
        String[] icons={"⌂","☰","+","◔","○"};
        for(int i=0;i<5;i++){
            final int idx=i;LinearLayout item=col();item.setGravity(Gravity.CENTER);item.setClipChildren(false);item.setClipToPadding(false);
            TextView ic=tv(icons[i],idx==2?28:22,idx==tab?NAVY:Color.WHITE,true);ic.setGravity(Gravity.CENTER);
            if(idx==tab){ic.setBackground(bg(PEACH,999));ic.setLayoutParams(new LinearLayout.LayoutParams(dp(52),dp(52)));ic.setTranslationY(-dp(18));ic.setElevation(dp(6));
            ic.setScaleX(.6f);ic.setScaleY(.6f);ic.post(()->ic.animate().scaleX(1).scaleY(1).setDuration(320).setInterpolator(new OvershootInterpolator(2.6f)).start());}
            item.addView(ic);
            TextView lb=tv(tabNames[i],11,idx==tab?PEACH:0xFFA9C6BC,idx==tab);lb.setGravity(Gravity.CENTER);if(idx==tab)lb.setTranslationY(-dp(14));item.addView(lb);
            pressAnim(item);item.setOnClickListener(v->{tab=idx;render();});
            nav.addView(item,new LinearLayout.LayoutParams(0,-1,1));
        }
    }
    JSONObject txAt(int i){try{return txs.getJSONObject(i);}catch(Exception e){return new JSONObject();}}
    List<JSONObject> sorted(){List<JSONObject> l=new ArrayList<>();for(int i=0;i<txs.length();i++)l.add(txAt(i));Collections.sort(l,(a,b)->(b.optString("date")+b.optString("time")).compareTo(a.optString("date")+a.optString("time")));return l;}
    long monthTotal(int y,int m){return monthSum(y,m,"expense");}
    long monthSum(int y,int m,String type){long s=0;for(JSONObject t:sorted()){String d=t.optString("date");if(d.length()>=7&&Integer.parseInt(d.substring(0,4))==y&&Integer.parseInt(d.substring(5,7))==m&&t.optString("type","expense").equals(type))s+=t.optLong("total");}return s;}
    long balance(){long s=0;for(JSONObject t:sorted())s+=t.optString("type","expense").equals("income")?t.optLong("total"):-t.optLong("total");return s;}
    int streak(){java.util.Set<String> days=new java.util.HashSet<>();for(JSONObject t:sorted())days.add(t.optString("date"));Calendar c=Calendar.getInstance();SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd",Locale.US);if(!days.contains(f.format(c.getTime())))c.add(Calendar.DAY_OF_YEAR,-1);int n=0;while(days.contains(f.format(c.getTime()))){n++;c.add(Calendar.DAY_OF_YEAR,-1);}return n;}
    long monthlyMoney(int y,int m){return prefs.getLong("money_"+y+"_"+m,0);}
    String fmtDate(String d){try{String[] a=d.split("-");return Integer.parseInt(a[2])+" "+monthName(Integer.parseInt(a[1])).substring(0,3)+" "+a[0];}catch(Exception e){return d;}}
    String fmtDateShort(String d){try{String[] a=d.split("-");return Integer.parseInt(a[2])+" "+monthName(Integer.parseInt(a[1])).substring(0,3);}catch(Exception e){return d;}}
    LinearLayout kv(String label,String value){LinearLayout r=row();r.addView(tv(label,14,MUTED,false),new LinearLayout.LayoutParams(0,-2,1));TextView v=tv(value,15,INK,true);v.setGravity(Gravity.END);r.addView(v);return r;}
    void editMoney(int y,int m){
        EditText e=input("0");e.setInputType(InputType.TYPE_CLASS_NUMBER);
        long cur=monthlyMoney(y,m);if(cur>0)e.setText(cur+"");
        LinearLayout box=col();box.setPadding(dp(22),dp(10),dp(22),dp(4));
        
        add(box,e,-1,dp(56),14);
        new AlertDialog.Builder(this).setTitle("Uang bulanan").setView(box)
        .setPositiveButton("Simpan",(d,w)->{try{prefs.edit().putLong("money_"+y+"_"+m,Long.parseLong(e.getText().toString().replaceAll("[^0-9]",""))).apply();}catch(Exception ex){}render();})
        .setNegativeButton("Batal",null).show();
    }
    String monthName(int m){return new String[]{"","Januari","Februari","Maret","April","Mei","Juni","Juli","Agustus","September","Oktober","November","Desember"}[m];}

    LinearLayout card(){LinearLayout c=col();c.setBackground(bgLine(Color.WHITE,30,LINE));c.setPadding(dp(22),dp(20),dp(22),dp(20));c.setElevation(dp(3));pressAnim(c);return c;}
    LinearLayout peachCard(){LinearLayout c=col();GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{PEACH2,0xFFFFC9A8,PEACH2});g.setCornerRadius(dp(30));c.setBackground(g);c.setPadding(dp(22),dp(20),dp(22),dp(20));c.setElevation(dp(4));pressAnim(c);return c;}
    void header(String title,String sub){
        LinearLayout h=row();
        LinearLayout t=col();t.addView(tv(title,28,Color.WHITE,true));if(sub!=null)t.addView(tv(sub,14,PEACH2,false));
        h.addView(t,new LinearLayout.LayoutParams(0,-2,1));
        FrameLayout wrap=new FrameLayout(this);View circ=new View(this);circ.setBackground(bg(Color.WHITE,999));wrap.addView(circ,new FrameLayout.LayoutParams(dp(76),dp(76)));
        CatView cat=new CatView(this,tab==1?4:tab==2?1:tab==3?5:tab==4?2:0);wrap.addView(cat,new FrameLayout.LayoutParams(dp(76),dp(76),Gravity.CENTER));
        h.addView(wrap,new LinearLayout.LayoutParams(dp(76),dp(76)));
        wrap.animate().translationY(-dp(5)).rotation(-3f).setDuration(1100).setInterpolator(new AccelerateDecelerateInterpolator()).withEndAction(new Runnable(){public void run(){wrap.animate().translationY(0).rotation(3f).setDuration(1100).setInterpolator(new AccelerateDecelerateInterpolator()).withEndAction(this).start();}}).start();
        add(content,h,-1,-2,0);
        View spacer=new View(this);add(content,spacer,-1,dp(36),0);
    }
    void pageHome(){
        Calendar now=Calendar.getInstance();int y=now.get(Calendar.YEAR),m=now.get(Calendar.MONTH)+1;
        String name=prefs.getString("name","Zar");
        header("Halo, "+name+"!",monthName(m)+" "+y);
        long uang=monthlyMoney(y,m),keluar=monthTotal(y,m),masuk=monthSum(y,m,"income"),sisa=uang+masuk-keluar;
        LinearLayout c=peachCard();add(content,c,-1,-2,18);
        c.addView(tv("Sisa uang",14,GOLD_DARK,false));
        TextView big=tv(uang>0?rp(sisa):"Belum diisi",34,NAVY,true);add(c,big,-1,-2,6);if(uang>0)countUp(big,sisa);
        if(uang>0){
            add(c,kv("Sudah terpakai",rp(keluar)),-1,-2,14);
            if(masuk>0)add(c,kv("Pemasukan",rp(masuk)),-1,-2,8);
        }
        Button atur=btn(uang>0?"Ubah uang bulanan":"Isi uang bulanan",NAVY,Color.WHITE);
        atur.setOnClickListener(v->editMoney(y,m));add(c,atur,-1,-2,18);
        Button scan=btn("Foto struk",PEACH,NAVY);scan.setOnClickListener(v->openScanner());add(content,scan,-1,dp(58),16);
        Button manual=btn("Catat manual",Color.WHITE,NAVY);manual.setBackground(bgLine(Color.WHITE,28,LINE));
        manual.setOnClickListener(v->{tab=2;render();});add(content,manual,-1,dp(54),10);
        Button inc=btn("+ Catat pemasukan",Color.WHITE,0xFF1B7A43);inc.setBackground(bgLine(Color.WHITE,28,LINE));inc.setOnClickListener(v->addIncome());add(content,inc,-1,dp(54),10);
        LinearLayout st=card();add(content,st,-1,-2,16);
        LinearLayout sr=row();CatView sc=new CatView(this,3);sr.addView(sc,new LinearLayout.LayoutParams(dp(52),dp(52)));
        LinearLayout sm=col();sm.setPadding(dp(14),0,0,0);
        sm.addView(tv(streak()>0?streak()+" hari berturut-turut mencatat":"Belum ada catatan hari ini",16,NAVY,true));
        
        sr.addView(sm,new LinearLayout.LayoutParams(0,-2,1));st.addView(sr);
        add(content,tv("12 bulan terakhir",20,NAVY,true),-1,-2,28);
        LinearLayout chart=card();add(content,chart,-1,-2,12);chart.addView(new ChartView(this));
        add(content,tv("Transaksi terbaru",20,NAVY,true),-1,-2,28);
        List<JSONObject> l=sorted();
        if(l.isEmpty()){LinearLayout e=card();add(content,e,-1,-2,12);e.addView(tv("Belum ada catatan",15,INK,false));}
        for(int i=0;i<Math.min(5,l.size());i++)txRow(l.get(i));
    }
    String cleanStore(String st){String l=st.toLowerCase();if(st.isEmpty()||l.contains("transaksi ini")||l.contains("rincian")||l.contains("pembayaran"))return "Tanpa nama";return st;}
    String shortCat(String c){return c.toLowerCase().replace("makanan dan minuman","makanan").replace("belanja harian","belanja");}
    void txRow(JSONObject t){
        LinearLayout c=card();c.setPadding(dp(16),dp(14),dp(16),dp(14));add(content,c,-1,-2,10);
        LinearLayout r=row();
        String store=cleanStore(t.optString("store"));
        r.addView(brandBadge(store,t.optString("category"),46),new LinearLayout.LayoutParams(dp(46),dp(46)));
        LinearLayout mid=col();mid.setPadding(dp(12),0,0,0);mid.addView(tv(store,16,INK,true));mid.addView(tv(fmtDateShort(t.optString("date"))+(t.optString("time").isEmpty()?"" : " "+t.optString("time").replace(":","."))+" · "+shortCat(t.optString("category")),12,MUTED,false));
        r.addView(mid,new LinearLayout.LayoutParams(0,-2,1));r.addView(tv((t.optString("type","expense").equals("income")?"+":"-")+rp(t.optLong("total")),15,t.optString("type","expense").equals("income")?0xFF1B7A43:NAVY,true));c.addView(r);
        pressAnim(c);c.setOnClickListener(v->showDetail(t));
    }
    void pageHistory(){
        header("Riwayat",null);
        LinearLayout filters=row();for(String f:new String[]{"Semua","Pengeluaran","Pemasukan"}){Button fb=btn(f,histFilter.equals(f)?NAVY:Color.WHITE,histFilter.equals(f)?Color.WHITE:NAVY);if(!histFilter.equals(f))fb.setBackground(bgLine(Color.WHITE,28,LINE));fb.setTextSize(12);fb.setSingleLine(true);fb.setPadding(dp(4),dp(8),dp(4),dp(8));fb.setOnClickListener(v->{histFilter=f;render();});LinearLayout.LayoutParams flp=new LinearLayout.LayoutParams(0,-2,1);flp.rightMargin=dp(8);filters.addView(fb,flp);}add(content,filters,-1,-2,14);
        EditText search=input("Cari toko, barang, atau kategori");search.setText(searchQ);
        add(content,search,-1,dp(54),16);
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int b,int c){}public void onTextChanged(CharSequence s,int a,int b,int c){searchQ=s.toString();renderListOnly();}public void afterTextChanged(Editable s){}});
        renderListOnly();
    }
    void renderListOnly(){
        // hapus baris lama setelah search (header,spacer,filter,search = 0..3)
        while(content.getChildCount()>4)content.removeViewAt(4);
        String q=searchQ.toLowerCase();int shown=0;
        String lastDay="";for(JSONObject t:sorted()){String hay=(t.optString("store")+" "+t.optString("items")+" "+t.optString("category")).toLowerCase();boolean typeOk=histFilter.equals("Semua")||(histFilter.equals("Pemasukan")==t.optString("type","expense").equals("income"));if(typeOk&&(q.isEmpty()||hay.contains(q))){if(!t.optString("date").equals(lastDay)){lastDay=t.optString("date");add(content,tv(fmtDate(lastDay),14,NAVY,true),-1,-2,16);}txRow(t);shown++;}}
        if(shown==0){LinearLayout e=card();add(content,e,-1,-2,12);e.addView(tv(histFilter.equals("Pemasukan")&&q.isEmpty()?"Belum ada pemasukan":"Tidak ada yang cocok",15,INK,false));
            if(histFilter.equals("Pemasukan")){Button b=btn("+ Catat pemasukan",PEACH,NAVY);b.setOnClickListener(v->addIncome());add(e,b,-1,-2,14);}}
    }
    EditText input(String hint){EditText e=new EditText(this);e.setHint(hint);e.setTextColor(INK);e.setHintTextColor(MUTED);e.setTypeface(font);e.setTextSize(15);e.setBackground(bgLine(CREAM,999,LINE));e.setPadding(dp(20),dp(8),dp(20),dp(8));e.setSingleLine(true);pressAnim(e);
        e.setOnFocusChangeListener((v,has)->v.animate().scaleX(has?1.015f:1).scaleY(has?1.015f:1).setDuration(180).setInterpolator(new OvershootInterpolator(1.6f)).start());
        return e;}
    String newType="expense";
    void addIncome(){newType="income";tab=2;render();}
    void pageAdd(){
        header("Catat transaksi",null);
        LinearLayout c=card();add(content,c,-1,-2,18);
        Button scan=btn("Foto struk",PEACH,NAVY);scan.setOnClickListener(v->openScanner());add(c,scan,-1,-2,0);
        JSONObject init=new JSONObject();try{init.put("type",newType);if(newType.equals("income"))init.put("category","Lainnya");}catch(JSONException ignored){}
        newType="expense";showForm(init,false);
    }
    void pageCategory(){
        header("Kategori","pengeluaran bulan ini");
        Calendar now=Calendar.getInstance();int y=now.get(Calendar.YEAR),m=now.get(Calendar.MONTH)+1;
        Map<String,Long> map=new LinkedHashMap<>();for(String c:categories)map.put(c,0L);
        for(JSONObject t:sorted()){String d=t.optString("date");if(d.length()>=7&&Integer.parseInt(d.substring(0,4))==y&&Integer.parseInt(d.substring(5,7))==m)map.put(t.optString("category","Lainnya"),map.getOrDefault(t.optString("category","Lainnya"),0L)+t.optLong("total"));}
        long max=1;for(long v:map.values())max=Math.max(max,v);
        for(Map.Entry<String,Long> e:map.entrySet()){
            LinearLayout c=card();add(content,c,-1,-2,10);
            LinearLayout r=row();r.addView(tv(e.getKey(),15,INK,true),new LinearLayout.LayoutParams(0,-2,1));r.addView(tv(rp(e.getValue()),15,NAVY,true));c.addView(r);
            ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);pb.setMax(100);pb.setProgress((int)(e.getValue()*100/max));pb.setProgressTintList(android.content.res.ColorStateList.valueOf(PEACH));add(c,pb,-1,dp(8),10);
        }
    }

    void pageSummary(){
        Calendar now=Calendar.getInstance();int y=now.get(Calendar.YEAR),m=now.get(Calendar.MONTH)+1;
        header("Ringkasan",monthName(m)+" "+y);
        long total=monthTotal(y,m);int day=now.get(Calendar.DAY_OF_MONTH);
        int count=0;JSONObject biggest=null;Map<String,Long> catMap=new LinkedHashMap<>();Map<String,Long> methMap=new LinkedHashMap<>();
        for(JSONObject t:sorted()){String d=t.optString("date");if(d.length()>=7&&Integer.parseInt(d.substring(0,4))==y&&Integer.parseInt(d.substring(5,7))==m&&t.optString("type","expense").equals("expense")){count++;if(biggest==null||t.optLong("total")>biggest.optLong("total"))biggest=t;catMap.put(t.optString("category","Lainnya"),catMap.getOrDefault(t.optString("category","Lainnya"),0L)+t.optLong("total"));methMap.put(t.optString("method","Tunai"),methMap.getOrDefault(t.optString("method","Tunai"),0L)+t.optLong("total"));}}
        LinearLayout c=card();add(content,c,-1,-2,16);
        long income=monthSum(y,m,"income");long uang=monthlyMoney(y,m);
        c.addView(tv("Sisa uang",14,MUTED,false));
        add(c,tv(uang>0?rp(uang+income-total):"Belum diisi",uang>0?32:19,NAVY,true),-1,-2,6);
        add(c,kv("Sudah terpakai",rp(total)),-1,-2,14);
        if(income>0)add(c,kv("Pemasukan",rp(income)),-1,-2,8);
        add(c,kv("Jumlah catatan",count+" kali"),-1,-2,8);
        add(c,kv("Rata-rata per hari",rp(day>0?total/day:0)),-1,-2,8);
        Button aturUang=btn(uang>0?"Ubah uang bulanan":"Isi uang bulanan",PEACH,NAVY);
        aturUang.setOnClickListener(v->editMoney(y,m));add(c,aturUang,-1,-2,18);
        add(content,tv("Kategori",20,NAVY,true),-1,-2,22);
        if(catMap.isEmpty()){LinearLayout e=card();add(content,e,-1,-2,10);e.addView(tv("Belum ada catatan",15,INK,false));}
        long max=1;for(long v:catMap.values())max=Math.max(max,v);
        for(Map.Entry<String,Long> e:catMap.entrySet()){LinearLayout cc=card();add(content,cc,-1,-2,10);LinearLayout r=row();r.addView(tv(shortCat(e.getKey()),15,INK,true),new LinearLayout.LayoutParams(0,-2,1));r.addView(tv(rp(e.getValue()),15,NAVY,true));cc.addView(r);ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);pb.setMax(100);pb.setProgress((int)(e.getValue()*100/max));pb.setProgressTintList(android.content.res.ColorStateList.valueOf(PEACH));add(cc,pb,-1,dp(8),10);}
        add(content,tv("Bayar pakai",20,NAVY,true),-1,-2,22);
        for(Map.Entry<String,Long> e:methMap.entrySet()){LinearLayout cc=card();add(content,cc,-1,-2,10);LinearLayout r=row();r.addView(tv(e.getKey(),15,INK,true),new LinearLayout.LayoutParams(0,-2,1));r.addView(tv(rp(e.getValue()),15,NAVY,true));cc.addView(r);}
        add(content,tv("12 bulan terakhir",20,NAVY,true),-1,-2,22);
        LinearLayout chart=card();add(content,chart,-1,-2,10);chart.addView(new ChartView(this));
    }
    void pageProfile(){
        header("Profil",null);
        String nm=prefs.getString("name","Zar"),bi=prefs.getString("bio","");
        LinearLayout hero=peachCard();hero.setGravity(Gravity.CENTER_HORIZONTAL);add(content,hero,-1,-2,4);
        ImageView photo=new ImageView(this);photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        String pp=prefs.getString("photo","");
        if(!pp.isEmpty()){try{photo.setImageURI(Uri.parse(pp));}catch(Exception ignored){}}
        if(photo.getDrawable()==null)photo.setImageDrawable(new CatDrawable());
        photo.setBackground(bg(Color.WHITE,999));photo.setClipToOutline(true);
        FrameLayout ring=new FrameLayout(this);ring.setBackground(bg(Color.WHITE,999));ring.setPadding(dp(5),dp(5),dp(5),dp(5));ring.addView(photo,new FrameLayout.LayoutParams(-1,-1));
        hero.addView(ring,new LinearLayout.LayoutParams(dp(128),dp(128)));
        View.OnClickListener pick=v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,REQ_PROFILE);};
        photo.setOnClickListener(pick);
        TextView n=tv(nm.isEmpty()?"Tanpa nama":nm,26,NAVY,true);n.setGravity(Gravity.CENTER);add(hero,n,-1,-2,14);
        TextView q=tv(bi.isEmpty()?"Belum ada bio":bi,14,GOLD_DARK,false);q.setGravity(Gravity.CENTER);add(hero,q,-1,-2,4);
        Button change=btn("Ganti foto",NAVY,Color.WHITE);change.setTextSize(13);change.setOnClickListener(pick);add(hero,change,-2,dp(44),14);
        Calendar now=Calendar.getInstance();int y=now.get(Calendar.YEAR),m=now.get(Calendar.MONTH)+1;
        long year=0;for(int i=0;i<12;i++){Calendar cc=(Calendar)now.clone();cc.add(Calendar.MONTH,-i);year+=monthTotal(cc.get(Calendar.YEAR),cc.get(Calendar.MONTH)+1);}
        LinearLayout stats=row();add(content,stats,-1,-2,12);
        String[][] box={{"Bulan ini",rp(monthTotal(y,m))},{"Setahun",rp(year)},{"Catatan",txs.length()+""}};
        for(int i=0;i<3;i++){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(84),1);if(i>0)lp.leftMargin=dp(8);stats.addView(statBox(box[i][0],box[i][1]),lp);}
        add(content,tv("Data kamu",18,NAVY,true),-1,-2,24);
        LinearLayout c=card();c.setOnTouchListener(null);add(content,c,-1,-2,10);
        EditText name=input("Nama panggilan");name.setText(nm);add(c,label("Nama"),-1,-2,0);add(c,name,-1,dp(54),6);
        EditText bio=input("Contoh: lagi nabung buat laptop");bio.setText(bi);add(c,label("Bio"),-1,-2,18);add(c,bio,-1,dp(54),6);
        Button saveB=btn("Simpan perubahan",PEACH,NAVY);saveB.setOnClickListener(v->{prefs.edit().putString("name",name.getText().toString().trim()).putString("bio",bio.getText().toString().trim()).apply();toast("Tersimpan");render();});add(c,saveB,-1,-2,18);
        sheetsCard();
        LinearLayout money=card();add(content,money,-1,-2,12);long uang=monthlyMoney(y,m);
        money.addView(kv("Uang bulanan",uang>0?rp(uang):"Atur sekarang"));money.setOnClickListener(v->editMoney(y,m));
    }
    LinearLayout statBox(String label,String value){LinearLayout c=card();c.setGravity(Gravity.CENTER);c.setPadding(dp(6),dp(10),dp(6),dp(10));TextView a=tv(label,12,MUTED,false),b=tv(value,15,NAVY,true);a.setGravity(Gravity.CENTER);b.setGravity(Gravity.CENTER);b.setSingleLine(true);add(c,a,-1,-2,0);add(c,b,-1,-2,4);return c;}

    FrameLayout overlay; android.hardware.Camera cam; int camRot=90; boolean torch,busy; Bitmap lastShot;
    void openScanner(){
        if(checkSelfPermission(android.Manifest.permission.CAMERA)!=android.content.pm.PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{android.Manifest.permission.CAMERA},21);return;}
        closeOverlay();overlay=newOverlay(Color.BLACK);
        TextureView tex=new TextureView(this);overlay.addView(tex,new FrameLayout.LayoutParams(-1,-1));
        tex.setSurfaceTextureListener(new TextureView.SurfaceTextureListener(){
            public void onSurfaceTextureAvailable(SurfaceTexture st,int w,int h){startCam(tex,st,w,h);}
            public void onSurfaceTextureSizeChanged(SurfaceTexture st,int w,int h){}
            public boolean onSurfaceTextureDestroyed(SurfaceTexture st){return true;}
            public void onSurfaceTextureUpdated(SurfaceTexture st){}});
        overlay.addView(new ScanFrame(this,false),new FrameLayout.LayoutParams(-1,-1));
        place(round("←",Color.WHITE,NAVY2,v->closeOverlay()),48,48,Gravity.TOP|Gravity.LEFT,20,36);
        TextView title=tv("Scan struk",18,Color.WHITE,true);title.setGravity(Gravity.CENTER);place(title,160,48,Gravity.TOP|Gravity.CENTER_HORIZONTAL,0,36);
        Button flash=round("⚡",Color.WHITE,NAVY2,null);flash.setOnClickListener(v->toggleTorch((Button)v));place(flash,48,48,Gravity.TOP|Gravity.RIGHT,20,36);
        TextView tip=tv("Pastikan seluruh struk masuk bingkai",14,Color.WHITE,false);tip.setGravity(Gravity.CENTER);place(tip,300,24,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL,0,140);
        Button shutter=round("",NAVY,PEACH,v->takeShot());shutter.setBackground(bgLine(PEACH,999,Color.WHITE));place(shutter,76,76,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL,0,40);
        Button gal=round("Galeri",Color.WHITE,NAVY2,v->{closeOverlay();pickImage();});gal.setTextSize(12);place(gal,64,56,Gravity.BOTTOM|Gravity.RIGHT,28,50);
    }
    FrameLayout newOverlay(int color){FrameLayout f=new FrameLayout(this);f.setBackgroundColor(color);f.setClickable(true);f.setElevation(dp(30));root.addView(f,new FrameLayout.LayoutParams(-1,-1));f.setAlpha(0);f.animate().alpha(1).setDuration(220).start();return f;}
    void place(View v,int w,int h,int g,int mx,int my){FrameLayout.LayoutParams l=new FrameLayout.LayoutParams(dp(w),dp(h),g);l.setMargins(dp(mx),dp(my),dp(mx),dp(my));overlay.addView(v,l);}
    Button round(String t,int fg,int color,View.OnClickListener c){Button b=btn(t,color,fg);b.setPadding(0,0,0,0);b.setMinWidth(0);b.setMinimumWidth(0);b.setOnClickListener(c);return b;}
    void closeOverlay(){stopCam();busy=false;if(overlay!=null){root.removeView(overlay);overlay=null;}}
    void stopCam(){if(cam!=null){try{cam.stopPreview();cam.release();}catch(Exception ignored){}cam=null;}torch=false;}
    void startCam(TextureView tex,SurfaceTexture st,int w,int h){
        try{
            stopCam();cam=android.hardware.Camera.open();if(cam==null)throw new IOException();
            android.hardware.Camera.CameraInfo info=new android.hardware.Camera.CameraInfo();android.hardware.Camera.getCameraInfo(0,info);camRot=info.orientation;
            android.hardware.Camera.Parameters p=cam.getParameters();
            android.hardware.Camera.Size pic=best(p.getSupportedPictureSizes(),2600,0),pre=best(p.getSupportedPreviewSizes(),1920,(float)pic.width/pic.height);
            p.setPictureSize(pic.width,pic.height);p.setPreviewSize(pre.width,pre.height);p.setRotation(camRot);
            if(p.getSupportedFocusModes().contains("continuous-picture"))p.setFocusMode("continuous-picture");
            cam.setParameters(p);cam.setDisplayOrientation(camRot);cam.setPreviewTexture(st);
            float view=(float)w/h,src=(float)pre.height/pre.width;Matrix m=new Matrix();m.setScale(Math.max(1,src/view),Math.max(1,view/src),w/2f,h/2f);tex.setTransform(m);
            cam.startPreview();
        }catch(Exception e){closeOverlay();toast("Kameranya belum bisa dibuka. Coba tutup aplikasi kamera lain dulu.");}
    }
    android.hardware.Camera.Size best(List<android.hardware.Camera.Size> l,int max,float ratio){
        android.hardware.Camera.Size b=null;for(android.hardware.Camera.Size z:l){if(z.width>max||(ratio>0&&Math.abs((float)z.width/z.height-ratio)>.02f))continue;if(b==null||z.width*z.height>b.width*b.height)b=z;}
        return b!=null?b:(ratio>0?best(l,max,0):l.get(0));}
    void toggleTorch(Button b){
        if(cam==null)return;try{android.hardware.Camera.Parameters p=cam.getParameters();if(p.getSupportedFlashModes()==null||!p.getSupportedFlashModes().contains("torch")){toast("HP ini tidak mendukung senter");return;}
        torch=!torch;p.setFlashMode(torch?"torch":"off");cam.setParameters(p);b.setBackground(bg(torch?PEACH:NAVY2,28));b.setTextColor(torch?NAVY:Color.WHITE);}catch(Exception e){toast("Senternya tidak bisa dinyalakan");}}
    void takeShot(){
        if(cam==null||busy)return;busy=true;
        try{cam.takePicture(null,null,(data,c)->{Bitmap b=decode(data);stopCam();if(b!=null)scanBitmap(b);else{closeOverlay();toast("Fotonya gagal disimpan, coba lagi ya");}});}
        catch(Exception e){busy=false;toast("Belum sempat terfoto, coba lagi");}
    }
    Bitmap decode(byte[] data){
        try{BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(data,0,data.length,o);
            o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>2600)o.inSampleSize*=2;o.inJustDecodeBounds=false;
            Bitmap b=BitmapFactory.decodeByteArray(data,0,data.length,o);
            int x=new android.media.ExifInterface(new ByteArrayInputStream(data)).getAttributeInt("Orientation",1);
            int deg=x==6?90:x==3?180:x==8?270:0;if(deg==0)return b;Matrix m=new Matrix();m.postRotate(deg);return Bitmap.createBitmap(b,0,0,b.getWidth(),b.getHeight(),m,true);
        }catch(Exception e){return null;}
    }
    public void onRequestPermissionsResult(int req,String[] perms,int[] res){
        super.onRequestPermissionsResult(req,perms,res);
        if(req!=21||res.length==0)return;
        if(res[0]==android.content.pm.PackageManager.PERMISSION_GRANTED)openScanner();
        else new AlertDialog.Builder(this).setTitle("Kamera belum diizinkan").setMessage("Izin kamera dipakai buat memfoto struk. Kamu juga bisa pilih foto dari galeri.")
            .setPositiveButton("Buka pengaturan",(d,w)->openAppSettings()).setNeutralButton("Pilih dari galeri",(d,w)->pickImage()).setNegativeButton("Nanti",null).show();
    }
    void openAppSettings(){try{startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName())));}catch(Exception e){toast("Pengaturan tidak bisa dibuka");}}
    protected void onPause(){super.onPause();if(cam!=null)closeOverlay();}
    public void onBackPressed(){if(overlay!=null)closeOverlay();else if(root!=null&&tab!=0){tab=0;render();}else super.onBackPressed();}
    void pickImage(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,REQ_PICK);}
    protected void onActivityResult(int req,int res,Intent data){
        super.onActivityResult(req,res,data);
        if(res!=RESULT_OK||data==null)return;
        if(req==REQ_PROFILE&&data.getData()!=null){try{getContentResolver().takePersistableUriPermission(data.getData(),Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}prefs.edit().putString("photo",data.getData().toString()).apply();render();return;}
        if(req==REQ_PICK&&data.getData()!=null){pendingPhoto=data.getData();scanUri(data.getData());}
    }
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    void scanUri(Uri uri){
        try(InputStream in=getContentResolver().openInputStream(uri)){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[16384];int n;while((n=in.read(buf))>0)out.write(buf,0,n);
            Bitmap b=decode(out.toByteArray());if(b==null)throw new IOException();scanBitmap(b);}
        catch(Exception e){toast("Fotonya tidak bisa dibuka");}
    }
    void scanBitmap(Bitmap bmp){
        if(overlay!=null)root.removeView(overlay);overlay=newOverlay(NAVY);
        ImageView im=new ImageView(this);im.setImageBitmap(bmp);im.setPadding(dp(24),dp(60),dp(24),dp(130));overlay.addView(im,new FrameLayout.LayoutParams(-1,-1));
        overlay.addView(new ScanFrame(this,true),new FrameLayout.LayoutParams(-1,-1));
        TextView pill=tv("Struknya lagi dibaca…",15,NAVY,true);pill.setGravity(Gravity.CENTER);pill.setBackground(bg(Color.WHITE,999));place(pill,240,52,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL,0,48);
        final View mine=overlay;long start=SystemClock.uptimeMillis();
        recognizer.process(InputImage.fromBitmap(bmp,0)).addOnCompleteListener(first->{
            JSONObject a=first.isSuccessful()?parseReceipt(rows(first.getResult())):new JSONObject();
            if(a.optLong("total")>0&&!a.optString("store").isEmpty()){finishScan(mine,bmp,a,start);return;}
            recognizer.process(InputImage.fromBitmap(sharpen(bmp),0)).addOnCompleteListener(second->{
                JSONObject b=second.isSuccessful()?parseReceipt(rows(second.getResult())):new JSONObject();
                finishScan(mine,bmp,merge(a,b),start);
            });
        });
    }
    void finishScan(View mine,Bitmap bmp,JSONObject parsed,long start){
        new Handler(Looper.getMainLooper()).postDelayed(()->{
            if(overlay!=mine)return;
            closeOverlay();tab=2;render();lastShot=bmp;showForm(parsed,true);
            if(parsed.optLong("total")<=0)toast("Totalnya belum kebaca, isi manual ya");
        },Math.max(0,1400-(SystemClock.uptimeMillis()-start)));
    }
    JSONObject merge(JSONObject a,JSONObject b){
        boolean bBetter=a.optLong("total")<=0&&b.optLong("total")>0;
        JSONObject main=bBetter?b:a,other=bBetter?a:b;
        for(String k:new String[]{"store","time","items"})if(main.optString(k).isEmpty()&&!other.optString(k).isEmpty())try{main.put(k,other.optString(k));}catch(JSONException ignored){}
        return main;
    }
    // abu-abu + kontras tinggi, foto kecil diperbesar supaya tulisan tipis lebih jelas
    Bitmap sharpen(Bitmap src){
        float k=Math.max(1f,Math.min(2f,1800f/src.getWidth()));
        Bitmap out=Bitmap.createBitmap((int)(src.getWidth()*k),(int)(src.getHeight()*k),Bitmap.Config.ARGB_8888);
        ColorMatrix gray=new ColorMatrix();gray.setSaturation(0);
        float c=1.6f,t=128*(1-c);
        gray.postConcat(new ColorMatrix(new float[]{c,0,0,0,t, 0,c,0,0,t, 0,0,c,0,t, 0,0,0,1,0}));
        Paint p=new Paint(Paint.FILTER_BITMAP_FLAG);p.setColorFilter(new ColorMatrixColorFilter(gray));
        new Canvas(out).drawBitmap(src,null,new Rect(0,0,out.getWidth(),out.getHeight()),p);
        return out;
    }
    // susun ulang per baris: "Total" di kiri dan angkanya di kanan jadi satu baris
    String rows(Text result){
        List<Text.Line> all=new ArrayList<>();
        for(Text.TextBlock block:result.getTextBlocks())for(Text.Line line:block.getLines())if(line.getBoundingBox()!=null)all.add(line);
        Collections.sort(all,(a,b)->a.getBoundingBox().centerY()-b.getBoundingBox().centerY());
        StringBuilder out=new StringBuilder();List<Text.Line> row=new ArrayList<>();
        for(Text.Line line:all){
            if(!row.isEmpty()){Rect f=row.get(0).getBoundingBox();
                if(Math.abs(line.getBoundingBox().centerY()-f.centerY())>f.height()*0.6f){flush(out,row);row.clear();}}
            row.add(line);
        }
        flush(out,row);
        return out.toString();
    }
    void flush(StringBuilder out,List<Text.Line> row){
        Collections.sort(row,(a,b)->a.getBoundingBox().left-b.getBoundingBox().left);
        for(Text.Line l:row)out.append(l.getText()).append("  ");
        if(!row.isEmpty())out.append('\n');
    }
    // pilih total dari kata kuncinya, bukan sekadar angka terbesar
    long findTotal(List<String> lines){
        long best=0;int bestScore=0;
        for(int i=0;i<lines.size();i++){
            String low=lines.get(i).toLowerCase();
            if(low.matches(".*(sub ?total|total (item|qty|disc|diskon|hemat)|cashback|hemat|kembali|diskon|saldo|poin).*"))continue;
            int score=low.matches(".*(grand ?total|total (bayar|belanja|tagihan|pembayaran|transaksi)|kamu membayar|jumlah bayar).*")?3
                :low.contains("total")?2:low.matches(".*(jumlah|nominal|rp).*")&&!low.matches(".*(tunai|cash|harga).*")?1:0;
            if(score==0)continue;
            long v=money(lines.get(i));
            if(v==0&&score>1&&i+1<lines.size())v=money(lines.get(i+1));
            if(v>0&&(score>bestScore||(score==bestScore&&v>best))){best=v;bestScore=score;}
        }
        return best;
    }
    JSONObject parseReceipt(String text){
        JSONObject o=new JSONObject();String[] lines=text.split("\\n");List<String> clean=new ArrayList<>();
        for(String l:lines)if(!l.trim().isEmpty())clean.add(l.trim());
        try{
            String store="";long total=0;String date=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());String time="";String items="";
            for(int i=0;i<clean.size();i++){
                String l=clean.get(i),low=l.toLowerCase();
                if(low.matches(".*\\b(bayar ke|kirim ke)\\b.*")||low.startsWith("penerima")){
                    String rest=l.replaceAll("(?i).*?(bayar ke|kirim ke|penerima)[:\\s]*","").trim();
                    if(rest.length()>=2&&money(rest)==0)store=rest;
                    else{for(int j=i+1;j<Math.min(clean.size(),i+4);j++){String cand=clean.get(j);String cl=cand.toLowerCase();if(cand.length()>=2&&money(cand)==0&&!cl.contains("waktu")&&!cl.contains("rincian")&&!cl.contains("total")){store=cand;break;}}}
                }
                Matcher tm=Pattern.compile("(?<![\\d.,])([01]?\\d|2[0-3])[:.]([0-5]\\d)(?![.,]?\\d)").matcher(l);if(!low.contains("rp")&&!low.contains("total")&&tm.find()&&(time.isEmpty()||low.contains("waktu")||low.contains("tanggal")))time=String.format("%02d:%s",Integer.parseInt(tm.group(1)),tm.group(2));
                Matcher dm=Pattern.compile("(?<![\\d.])(\\d{1,2})[/\\-. ]([A-Za-z]{3,9}|\\d{1,2})[/\\-. ](\\d{4}|\\d{2})(?![\\d.])").matcher(l);
                if(dm.find()){int day=Integer.parseInt(dm.group(1));int mon=monthNum(dm.group(2));int yr=Integer.parseInt(dm.group(3));if(yr<100)yr+=2000;if(mon>=1&&mon<=12)date=String.format("%04d-%02d-%02d",yr,mon,day);}
            }
            total=findTotal(clean);
            if(text.toLowerCase().contains("transfer")){String best="";for(String l:clean){String t=l.trim();if(t.matches("[A-Z]{3,}( [A-Z]{2,})+")&&!t.contains("RINCIAN")&&!t.contains("TRANSFER")&&!t.contains("DITERIMA")&&!t.contains("PENERIMA")&&t.length()>best.length())best=t;}if(!best.isEmpty())store=best;}
            String payee=payee(clean);if(!payee.isEmpty())store=payee;
            if(store.toLowerCase().contains("promo")||store.toLowerCase().contains("cashback"))store="";
            if(store.toLowerCase().contains("membayar")||store.toLowerCase().contains("bayar ke"))store="";
            if(store.isEmpty())for(String l:clean){Matcher wm=Pattern.compile("\\b(IOH|IOH|PLN|PDAM|BPJS)\\b").matcher(l.toUpperCase());if(wm.find()){store=wm.group(1);break;}}
            if(store.isEmpty())for(String l:clean)if(l.trim().matches("[A-Z]{2,6}")){store=l.trim();break;}
            if(store.isEmpty())for(String l:clean){if(l.length()>2&&!l.toLowerCase().contains("rincian")&&!l.toLowerCase().contains("pembayaran")&&!l.toLowerCase().contains("waktu")&&!l.toLowerCase().contains("berhasil")&&!l.toLowerCase().contains("promo")&&!l.toLowerCase().contains("informasi")&&!l.toLowerCase().contains("kamu")&&!l.toLowerCase().contains("bayar")&&!l.toLowerCase().contains("cashback")&&!l.toLowerCase().contains("kirim")&&!l.toLowerCase().contains("membayar")&&money(l)==0){store=l;break;}}
            StringBuilder ib=new StringBuilder();
            for(String l:clean){long v=money(l);String low=l.toLowerCase();if(v>0&&v<total&&!low.contains("total")&&!low.contains("cashback")&&!low.contains("penghematan"))ib.append(l).append("\n");}
            String listed=listItems(clean);items=listed.isEmpty()?ib.toString().trim():listed;
            if(text.toLowerCase().contains("transfer"))items="";
            String all=text.toLowerCase();String method="Tunai";
            if(all.contains("transfer bank"))method="Transfer";else if(all.contains("qris"))method="QRIS";else if(all.contains("tunai")&&all.contains("kembali"))method="Tunai";else if(all.contains("dana")||all.contains("ovo")||all.contains("gopay")||all.contains("shopeepay")||all.contains("e-wallet")||all.contains("berhasil"))method="E-wallet";else if(all.contains("kartu")||all.contains("debit")||all.contains("kredit"))method="Kartu";else if(all.contains("transfer"))method="Transfer";
            String cat="Lainnya";Brand br=brandOf(all);if(br!=null)cat=br.category;
            if(all.contains("indomaret")||all.contains("alfamart")||all.contains("supermarket")||all.matches("(?s).*\\b(mart|minimarket|swalayan)\\b.*")||all.contains("belanja"))cat="Belanja";
            else if(all.contains("makan")||all.contains("kopi")||all.contains("resto")||all.contains("food"))cat="Makanan";
            else if(all.contains("bensin")||all.contains("parkir")||all.contains("gojek")||all.contains("grab")||all.contains("transport"))cat="Transport";
            else if(all.contains("listrik")||all.contains("pulsa")||all.contains("internet")||all.contains("tagihan")||all.contains("utilitas"))cat="Tagihan";
            else if(all.contains("apotek")||all.contains("obat")||all.contains("klinik"))cat="Kesehatan";
            o.put("store",store);o.put("date",date);o.put("time",time);o.put("total",total);o.put("items",items);o.put("method",method);o.put("category",cat);
        }catch(Exception ignored){}
        return o;
    }
    String payee(List<String> lines){
        for(int i=0;i<lines.size();i++){
            Matcher m=Pattern.compile("(?i)\\b(kirim ke|transfer ke)\\b(.*)").matcher(lines.get(i));
            if(!m.find())continue;
            String name=m.group(2).replaceAll(".*?([A-Z]{3,}.*)","$1").replaceAll("[^A-Za-z.' ]"," ").trim();
            if(name.length()<3||name.equalsIgnoreCase("bank"))continue;
            if(i+1<lines.size()){String next=lines.get(i+1).replaceAll("[>›]","").trim();if(next.matches("[A-Z][A-Z.' ]+"))name+=" "+next;}
            return name.replaceAll("\\s+"," ");
        }
        return "";
    }
    String listItems(List<String> lines){
        StringBuilder out=new StringBuilder();
        Pattern qty=Pattern.compile("^(\\d+)(?:[.,]\\d+)?\\s*[xX]\\s*\\S?\\s*[\\d.,]+[\\s:]+([\\d.,]{3,})\\s*$");
        for(int i=1;i<lines.size();i++){Matcher m=qty.matcher(lines.get(i).trim());
            if(m.find())out.append(m.group(1)).append("x ").append(lines.get(i-1).trim()).append(" - ").append(m.group(2)).append('\n');}
        return out.toString().trim();
    }
    int monthNum(String s){if(s.matches("\\d+"))return Integer.parseInt(s);String[] ms={"jan","feb","mar","apr","mei","jun","jul","agu","sep","okt","nov","des"};String[] en={"jan","feb","mar","apr","may","jun","jul","aug","sep","oct","nov","dec"};String low=s.toLowerCase().substring(0,3);for(int i=0;i<12;i++)if(low.equals(ms[i])||low.equals(en[i]))return i+1;return 0;}
    long money(String l){
        // betulkan salah baca yang umum di dalam angka: O jadi 0, l/I jadi 1
        String x=l;for(int k=0;k<4;k++)x=x.replaceAll("(?<=[\\d.,])[Oo]","0");x=x.replaceAll("(?<=\\d)[lI](?=[\\d.,])","1");
        x=x.replaceAll("(?<=\\d) ?([.,]) ?(?=\\d{3})","$1").replaceAll("[.,]00(?!\\d)","");
        Matcher m=Pattern.compile("(?<![\\d/:-])(\\d{1,3}(?:[.,]\\d{3})+|\\d{4,7})(?![\\d/:-])").matcher(x);
        long best=0;while(m.find()){long v=Long.parseLong(m.group(1).replaceAll("[.,]",""));if(v>best&&!(v>=2000&&v<=2100&&m.group(1).length()==4))best=v;}
        return best;
    }

    String selCat="Belanja",selMethod="Tunai",selType="expense",formSource="manual";
    void showForm(JSONObject init,boolean fromScan){
        formSource=fromScan?"scan":"manual";if(fromScan){content.removeAllViews();buildNav();header("Cek dulu ya",null);}
        LinearLayout c=card();c.setOnTouchListener(null);c.setPadding(dp(18),dp(22),dp(18),dp(22));add(content,c,-1,-2,14);
        if(fromScan&&lastShot!=null){Bitmap shot=lastShot;ImageView th=new ImageView(this);th.setImageBitmap(shot);th.setScaleType(ImageView.ScaleType.CENTER_CROP);th.setBackground(bg(PEACH2,20));th.setClipToOutline(true);add(c,th,-1,dp(130),0);
            th.setOnClickListener(v->{ImageView big=new ImageView(this);big.setImageBitmap(shot);big.setAdjustViewBounds(true);new AlertDialog.Builder(this).setView(big).setPositiveButton("Tutup",null).show();});
            TextView again=tv("Ketuk foto buat memperbesar  ·  Foto ulang",13,NAVY,true);again.setGravity(Gravity.CENTER);again.setPadding(0,dp(10),0,dp(14));again.setOnClickListener(v->openScanner());add(c,again,-1,-2,0);}
        selCat=init.optString("category","Belanja");selMethod=init.optString("method","Tunai");selType=init.optString("type","expense");if(!init.optString("source").isEmpty())formSource=init.optString("source");
        add(c,label("Jenis"),-1,-2,18);LinearLayout typeRow=row();for(String[] tp:new String[][]{{"expense","Pengeluaran"},{"income","Pemasukan"}}){Button tb=btn(tp[1],selType.equals(tp[0])?NAVY:Color.WHITE,selType.equals(tp[0])?Color.WHITE:NAVY);if(!selType.equals(tp[0]))tb.setBackground(bgLine(Color.WHITE,28,LINE));tb.setTextSize(13);tb.setOnClickListener(v->{selType=tp[0];for(int i=0;i<typeRow.getChildCount();i++){Button bb=(Button)typeRow.getChildAt(i);boolean on3=bb.getText().toString().equals(tp[1]);bb.setBackground(on3?bg(NAVY,28):bgLine(Color.WHITE,28,LINE));bb.setTextColor(on3?Color.WHITE:NAVY);}});LinearLayout.LayoutParams tlp=new LinearLayout.LayoutParams(0,-2,1);tlp.rightMargin=dp(tp[0].equals("expense")?10:0);tlp.height=dp(48);typeRow.addView(tb,tlp);}c.addView(typeRow);
        
        EditText store=input("Nama toko");store.setText(init.optString("store"));add(c,label("Toko"),-1,-2,0);add(c,store,-1,dp(54),6);
        TextView brandHint=tv("",13,GOLD_DARK,false);add(c,brandHint,-1,-2,8);
        Runnable brandCheck=()->{Brand b=brandOf(store.getText().toString());brandHint.setText(b==null?"Ikonnya ikut kategori":"Ikon otomatis "+b.name);};
        brandCheck.run();
        store.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence x,int a,int n,int m){}public void onTextChanged(CharSequence x,int a,int n,int m){brandCheck.run();}public void afterTextChanged(Editable e){}});
        LinearLayout dr=row();EditText date=input("tanggal");date.setText(init.optString("date",new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date())));
        EditText time=input("Jam");time.setText(init.optString("time"));
        dr.addView(date,new LinearLayout.LayoutParams(0,dp(54),1));View sp=new View(this);dr.addView(sp,new LinearLayout.LayoutParams(dp(10),1));dr.addView(time,new LinearLayout.LayoutParams(0,dp(54),1));
        add(c,label("Tanggal · jam"),-1,-2,18);add(c,dr,-1,-2,6);
        String today=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());
        TextView warn=tv("Tanggal ini bukan bulan ini, jadi sisa uang bulan ini tidak berubah. Ketuk untuk pakai tanggal hari ini.",13,0xFFB3261E,false);add(c,warn,-1,-2,8);
        warn.setOnClickListener(v->date.setText(today));
        Runnable check=()->warn.setVisibility(date.getText().toString().startsWith(today.substring(0,7))?View.GONE:View.VISIBLE);check.run();
        date.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence x,int a,int b,int n){}public void onTextChanged(CharSequence x,int a,int b,int n){check.run();}public void afterTextChanged(Editable e){}});
        EditText total=input("0");total.setInputType(InputType.TYPE_CLASS_NUMBER);if(init.optLong("total")>0)total.setText(init.optLong("total")+"");
        add(c,label("Total"),-1,-2,18);add(c,total,-1,dp(54),6);
        EditText items=input("Nama barang, satu per baris");items.setSingleLine(false);items.setMinLines(2);items.setText(init.optString("items"));add(c,label("Barang"),-1,-2,18);add(c,items,-1,-2,6);
        add(c,label("Kategori"),-1,-2,18);c.addView(chips(categories,true));
        add(c,label("Bayar pakai"),-1,-2,18);c.addView(chips(methods,false));
        Runnable doSave=()->{
            try{
                JSONObject o=new JSONObject();o.put("id",init.optLong("id",System.currentTimeMillis()));o.put("store",store.getText().toString().trim().isEmpty()?"Tanpa nama":store.getText().toString().trim());
                o.put("date",date.getText().toString().trim());o.put("time",time.getText().toString().trim());
                o.put("total",Long.parseLong(total.getText().toString().replaceAll("[^0-9]","").isEmpty()?"0":total.getText().toString().replaceAll("[^0-9]","")));
                o.put("items",items.getText().toString().trim());o.put("category",selCat);o.put("method",selMethod);o.put("type",selType);o.put("source",formSource);
                if(o.optLong("total")<=0){toast("Totalnya diisi dulu ya");return;}
                boolean replaced=false;for(int i=0;i<txs.length();i++)if(txAt(i).optLong("id")==o.optLong("id")){txs.put(i,o);replaced=true;}
                if(!replaced)txs.put(o);save();showSuccess(o);
            }catch(Exception e){toast("Masih ada yang belum pas, cek lagi ya");}
        };
        add(c,new SwipeView(this,doSave),-1,dp(62),22);
    }
    TextView label(String s){TextView t=tv(s,13,NAVY,true);t.setPadding(dp(4),0,0,dp(8));return t;}
    View chips(String[] opts,boolean isCat){
        LinearLayout wrap=col();
        LinearLayout r=null;
        for(int i=0;i<opts.length;i++){
            String opt=opts[i];
            if(i%3==0){r=row();wrap.addView(r,new LinearLayout.LayoutParams(-1,-2));if(i>0)((LinearLayout.LayoutParams)r.getLayoutParams()).topMargin=dp(10);}
            boolean on=(isCat?selCat:selMethod).equals(opt);Button b=btn(opt,on?NAVY:Color.WHITE,on?Color.WHITE:NAVY);b.setTextSize(13);b.setPadding(dp(4),0,dp(4),0);b.setSingleLine(true);b.setMinWidth(0);b.setMinimumWidth(0);if(!on)b.setBackground(bgLine(Color.WHITE,28,LINE));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(48),1);lp.rightMargin=dp(i%3==2?0:10);r.addView(b,lp);
            b.setOnClickListener(v->{if(isCat)selCat=opt;else selMethod=opt;renderChips(wrap,opt);});
        }
        for(int i=opts.length%3;i>0&&i<3;i++)r.addView(new android.widget.Space(this),new LinearLayout.LayoutParams(0,1,1));
        return wrap;
    }
    void renderChips(LinearLayout wrap,String opt){
        for(int i=0;i<wrap.getChildCount();i++){LinearLayout r=(LinearLayout)wrap.getChildAt(i);
            for(int j=0;j<r.getChildCount();j++){if(!(r.getChildAt(j) instanceof Button))continue;Button bb=(Button)r.getChildAt(j);boolean on2=bb.getText().toString().equals(opt);bb.setBackground(on2?bg(NAVY,28):bgLine(Color.WHITE,28,LINE));bb.setTextColor(on2?Color.WHITE:NAVY);}}
    }
    void showDetail(JSONObject t){
        content.removeAllViews();buildNav();header("Detail",null);
        LinearLayout c=card();add(content,c,-1,-2,16);
        LinearLayout dh=row();dh.addView(brandBadge(cleanStore(t.optString("store")),t.optString("category"),52),new LinearLayout.LayoutParams(dp(52),dp(52)));
        TextView dname=tv(cleanStore(t.optString("store")),22,INK,true);dname.setPadding(dp(14),0,0,0);dh.addView(dname,new LinearLayout.LayoutParams(0,-2,1));c.addView(dh);
        add(c,tv(fmtDate(t.optString("date"))+(t.optString("time").isEmpty()?"" : " "+t.optString("time").replace(":","."))+" · "+shortCat(t.optString("category")),14,MUTED,false),-1,-2,6);
        TextView total=tv(rp(t.optLong("total")),30,NAVY,true);add(c,total,-1,-2,12);
        add(c,kv("Bayar pakai",t.optString("method").toLowerCase()),-1,-2,10);
        if(!t.optString("items").isEmpty()){add(c,label("Barang"),-1,-2,18);add(c,tv(t.optString("items"),14,INK,false),-1,-2,6);}
        Button edit=btn("Ubah",PEACH,NAVY);edit.setOnClickListener(v->{content.removeAllViews();buildNav();header("Ubah",null);showForm(t,false);});add(c,edit,-1,-2,18);
        Button del=btn("Hapus",0xFFFFE3E3,0xFFB3261E);del.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Hapus catatan ini?").setPositiveButton("Hapus",(d,w)->{JSONArray n=new JSONArray();for(int i=0;i<txs.length();i++)if(txAt(i).optLong("id")!=t.optLong("id"))n.put(txAt(i));txs=n;save();tab=1;render();}).setNegativeButton("Batal",null).show());add(c,del,-1,-2,10);
        Button back=btn("Kembali",NAVY2,Color.WHITE);back.setOnClickListener(v->render());add(content,back,-1,-2,14);
    }



    // Ikon brand otomatis: cocokkan nama toko dengan kamus brand, tampilkan badge inisial warna brand.
    // Sengaja tidak hotlink logo asli dari internet supaya tetap jalan offline dan tidak melanggar hak cipta.
    static class Brand{String name,initials,category;int color;Brand(String n,String i,int c,String cat){name=n;initials=i;color=c;category=cat;}}
    static final Object[][] BRANDS={
        {"starbucks","Starbucks","S",0xFF00704A,"Makanan"},{"kopi kenangan","Kopi Kenangan","KK",0xFF7A4A2B,"Makanan"},
        {"fore coffee","Fore","F",0xFF1E6B52,"Makanan"},{"janji jiwa","Janji Jiwa","JJ",0xFF2B2B2B,"Makanan"},
        {"tomoro","Tomoro","T",0xFFB08D57,"Makanan"},{"point coffee","Point Coffee","P",0xFF8B5E34,"Makanan"},
        {"indomaret","Indomaret","In",0xFF0057A8,"Belanja"},{"alfamart","Alfamart","Al",0xFFD9232E,"Belanja"},
        {"alfamidi","Alfamidi","Am",0xFFD9232E,"Belanja"},{"lawson","Lawson","L",0xFF005BAC,"Belanja"},
        {"familymart","FamilyMart","FM",0xFF009444,"Belanja"},{"superindo","Super Indo","SI",0xFF0072BC,"Belanja"},
        {"hypermart","Hypermart","H",0xFFED1C24,"Belanja"},{"lotte","Lotte","Lo",0xFFDA291C,"Belanja"},
        {"tokopedia","Tokopedia","To",0xFF03AC0E,"Belanja"},{"shopee","Shopee","Sh",0xFFEE4D2D,"Belanja"},
        {"lazada","Lazada","La",0xFF0F146D,"Belanja"},{"blibli","Blibli","Bl",0xFF0095DA,"Belanja"},
        {"tiktok shop","TikTok Shop","TT",0xFF111111,"Belanja"},{"gojek","Gojek","Go",0xFF00AA13,"Transport"},
        {"grab","Grab","Gr",0xFF00B14F,"Transport"},{"maxim","Maxim","Mx",0xFFFFC400,"Transport"},
        {"pertamina","Pertamina","Pe",0xFFED1C24,"Transport"},{"shell","Shell","Sh",0xFFDD1D21,"Transport"},
        {"krl","KRL","K",0xFFD9232E,"Transport"},{"kai","KAI","K",0xFF0057A8,"Transport"},
        {"mcdonald","McDonald's","M",0xFFDA291C,"Makanan"},{"kfc","KFC","K",0xFFE4002B,"Makanan"},
        {"burger king","Burger King","BK",0xFFD62300,"Makanan"},{"pizza hut","Pizza Hut","PH",0xFFC8102E,"Makanan"},
        {"domino","Domino's","D",0xFF006491,"Makanan"},{"hokben","HokBen","H",0xFFE31837,"Makanan"},
        {"mie gacoan","Mie Gacoan","MG",0xFFE31837,"Makanan"},{"warteg","Warteg","W",0xFF2E7D32,"Makanan"},
        {"pln","PLN","PLN",0xFF00A2E9,"Tagihan"},{"pdam","PDAM","PD",0xFF0072BC,"Tagihan"},
        {"bpjs","BPJS","BP",0xFF009444,"Tagihan"},{"telkomsel","Telkomsel","Ts",0xFFED1C24,"Tagihan"},
        {"indihome","IndiHome","IH",0xFFED1C24,"Tagihan"},{"dana","DANA","D",0xFF108EE9,"Tagihan"},
        {"ovo","OVO","O",0xFF4C2A86,"Tagihan"},{"gopay","GoPay","GP",0xFF00AED6,"Tagihan"},
        {"shopeepay","ShopeePay","SP",0xFFEE4D2D,"Tagihan"},{"qris","QRIS","Q",0xFF111111,"Tagihan"},
        {"bca","BCA","B",0xFF005BAC,"Tagihan"},{"bri","BRI","B",0xFF00529C,"Tagihan"},
        {"mandiri","Mandiri","M",0xFF003D79,"Tagihan"},{"bni","BNI","B",0xFFED6A00,"Tagihan"},
        {"seabank","SeaBank","SB",0xFFFF6B00,"Tagihan"},{"apotek","Apotek","A",0xFF009444,"Kesehatan"},
        {"kimia farma","Kimia Farma","KF",0xFF009444,"Kesehatan"},{"halodoc","Halodoc","H",0xFFE31837,"Kesehatan"},
        {"netflix","Netflix","N",0xFFE50914,"Hiburan"},{"spotify","Spotify","Sp",0xFF1DB954,"Hiburan"},
        {"youtube","YouTube","Y",0xFFFF0000,"Hiburan"},{"steam","Steam","St",0xFF171A21,"Hiburan"},
        {"cgv","CGV","C",0xFFE31837,"Hiburan"},{"xxi","XXI","X",0xFF111111,"Hiburan"}
    };
    Brand brandOf(String store){
        if(store==null)return null;String low=" "+store.toLowerCase().replaceAll("[^a-z0-9 ]"," ")+" ";
        for(Object[] b:BRANDS){String key=(String)b[0];
            if(low.contains(" "+key+" ")||low.contains(key))return new Brand((String)b[1],(String)b[2],(Integer)b[3],(String)b[4]);}
        return null;
    }
    TextView brandBadge(String store,String category,int sizeDp){
        Brand b=brandOf(store);
        String text;int color;int fg=Color.WHITE;
        if(b!=null){text=b.initials;color=b.color;if(color==0xFFFFC400)fg=NAVY;}
        else{text=store.isEmpty()?"?":store.substring(0,1).toUpperCase();color=PEACH2;fg=GOLD_DARK;}
        TextView t=tv(text,text.length()>2?13:17,fg,true);t.setGravity(Gravity.CENTER);t.setBackground(bg(color,999));
        t.setScaleX(.7f);t.setScaleY(.7f);t.post(()->t.animate().scaleX(1).scaleY(1).setDuration(380).setInterpolator(new OvershootInterpolator(1.8f)).start());
        return t;
    }

    // Cadangan ke Google Spreadsheet lewat Apps Script milik Zar sendiri, tanpa login di aplikasi.
    boolean syncing=false;
    String sheetUrl(){return prefs.getString("sheetUrl","").trim();}
    void autoBackup(){if(googleConnected())backupGoogle(false);else if(!sheetUrl().isEmpty())backupSheets(false);}
    JSONObject backupPayload()throws Exception{
        JSONObject o=new JSONObject();o.put("action","backup");o.put("txs",txs);
        JSONObject money=new JSONObject();
        for(Map.Entry<String,?> e:prefs.getAll().entrySet())if(e.getKey().startsWith("money_"))money.put(e.getKey(),e.getValue());
        o.put("money",money);o.put("name",prefs.getString("name","Zar"));o.put("bio",prefs.getString("bio",""));
        return o;
    }
    String http(String url,String postBody)throws Exception{
        HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
        c.setConnectTimeout(15000);c.setReadTimeout(30000);c.setInstanceFollowRedirects(true);
        if(postBody!=null){c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");
            try(OutputStream out=c.getOutputStream()){out.write(postBody.getBytes(StandardCharsets.UTF_8));}}
        int code=c.getResponseCode();
        InputStream in=code>=200&&code<400?c.getInputStream():c.getErrorStream();
        StringBuilder sb=new StringBuilder();if(in!=null)try(BufferedReader r=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))){String l;while((l=r.readLine())!=null)sb.append(l);}
        if(code>=400)throw new IOException("HTTP "+code);
        return sb.toString();
    }
    void backupSheets(boolean manual){
        String url=sheetUrl();
        if(url.isEmpty()){if(manual)toast("Alamat spreadsheet belum diisi");return;}
        if(syncing)return;syncing=true;
        new Thread(()->{
            String msg;
            try{String res=http(url,backupPayload().toString());
                if(!res.contains("\"ok\""))throw new IOException(res);
                String when=new SimpleDateFormat("d MMM HH.mm",new Locale("id","ID")).format(new Date());
                prefs.edit().putString("lastSync",when).apply();msg="Sudah tercadangkan "+when;
            }catch(Exception e){msg="Cadangan belum berhasil, cek internet atau alamatnya";}
            syncing=false;final String m=msg;
            runOnUiThread(()->{if(manual){toast(m);if(tab==4)render();}});
        }).start();
    }
    void restoreSheets(){
        String url=sheetUrl();if(url.isEmpty()){toast("Alamat spreadsheet belum diisi");return;}
        new AlertDialog.Builder(this).setTitle("Ambil dari spreadsheet?")
            .setMessage("Catatan di HP diganti dengan isi spreadsheet.")
            .setPositiveButton("Ambil",(d,w)->{
                toast("Lagi mengambil…");
                new Thread(()->{
                    String msg;
                    try{String sep=url.contains("?")?"&":"?";JSONObject o=new JSONObject(http(url+sep+"action=restore",null));
                        JSONArray arr=o.optJSONArray("txs");if(arr==null)throw new IOException("kosong");
                        txs=arr;prefs.edit().putString("txs",txs.toString()).apply();
                        JSONObject money=o.optJSONObject("money");
                        if(money!=null){SharedPreferences.Editor ed=prefs.edit();Iterator<String> it=money.keys();while(it.hasNext()){String k=it.next();ed.putLong(k,money.optLong(k));}ed.apply();}
                        msg="Berhasil, "+txs.length()+" catatan diambil";
                    }catch(Exception e){msg="Belum berhasil, cek alamat spreadsheetnya";}
                    final String m=msg;runOnUiThread(()->{toast(m);render();});
                }).start();
            }).setNegativeButton("Batal",null).show();
    }

    // ===== Google Spreadsheet otomatis: login sekali, spreadsheet dibuat sendiri =====
    // Butuh OAuth Client ID (tipe Web / installed) dari Google Cloud milik Zar, diisi sekali.
    // Sesudah itu: klik Sambungkan Google -> login -> spreadsheet "Meowney" dibuat otomatis.
    static final String OAUTH_REDIRECT="id.zar.keuanganstruk://oauth2redirect";
    boolean googleConnected(){return !prefs.getString("gRefresh","").isEmpty();}
    String b64url(byte[] b){return android.util.Base64.encodeToString(b,android.util.Base64.URL_SAFE|android.util.Base64.NO_WRAP|android.util.Base64.NO_PADDING);}
    void googleConnect(){
        String cid=prefs.getString("gClientId","").trim();
        if(cid.isEmpty()){askClientId();return;}
        try{
            byte[] rnd=new byte[32];new java.security.SecureRandom().nextBytes(rnd);
            String verifier=b64url(rnd);
            prefs.edit().putString("gVerifier",verifier).apply();
            String challenge=b64url(java.security.MessageDigest.getInstance("SHA-256").digest(verifier.getBytes(StandardCharsets.US_ASCII)));
            String scope=URLEncoder.encode("https://www.googleapis.com/auth/spreadsheets https://www.googleapis.com/auth/drive.file","UTF-8");
            String url="https://accounts.google.com/o/oauth2/v2/auth?client_id="+URLEncoder.encode(cid,"UTF-8")
                +"&redirect_uri="+URLEncoder.encode(OAUTH_REDIRECT,"UTF-8")
                +"&response_type=code&scope="+scope+"&access_type=offline&prompt=consent"
                +"&code_challenge="+challenge+"&code_challenge_method=S256";
            startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));
        }catch(Exception e){toast("Login Google belum bisa dibuka");}
    }
    void askClientId(){
        LinearLayout box=col();box.setPadding(dp(22),dp(6),dp(22),dp(4));
        box.addView(tv("Sekali saja ya. Buat OAuth Client ID di Google Cloud Console, aktifkan Google Sheets API dan Drive API, lalu tempel Client ID-nya di sini. Panduannya ada di folder apps-script di source zip. Sesudah itu login Google tinggal sekali klik dan spreadsheet dibuat otomatis.",13,MUTED,false));
        EditText e=input("Client ID Google");e.setSingleLine(true);add(box,e,-1,dp(54),14);
        new AlertDialog.Builder(this).setTitle("Sambungkan Google").setView(box)
            .setPositiveButton("Simpan lalu login",(d,w)->{String v=e.getText().toString().trim();
                if(v.isEmpty()){toast("Client ID masih kosong");return;}
                prefs.edit().putString("gClientId",v).apply();googleConnect();})
            .setNegativeButton("Nanti saja",null).show();
    }
    void handleOAuth(Intent i){
        if(i==null||i.getData()==null)return;
        Uri u=i.getData();
        if(!"id.zar.keuanganstruk".equals(u.getScheme()))return;
        String code=u.getQueryParameter("code");
        if(code==null){toast("Login Google dibatalkan");return;}
        toast("Lagi menyambungkan Google…");
        new Thread(()->{
            String msg;
            try{
                String body="code="+URLEncoder.encode(code,"UTF-8")
                    +"&client_id="+URLEncoder.encode(prefs.getString("gClientId",""),"UTF-8")
                    +"&redirect_uri="+URLEncoder.encode(OAUTH_REDIRECT,"UTF-8")
                    +"&grant_type=authorization_code"
                    +"&code_verifier="+URLEncoder.encode(prefs.getString("gVerifier",""),"UTF-8");
                JSONObject tok=new JSONObject(httpForm("https://oauth2.googleapis.com/token",body,null));
                String refresh=tok.optString("refresh_token"),access=tok.optString("access_token");
                if(refresh.isEmpty()&&access.isEmpty())throw new IOException(tok.toString());
                if(!refresh.isEmpty())prefs.edit().putString("gRefresh",refresh).apply();
                if(!access.isEmpty())prefs.edit().putString("gAccess",access).putLong("gAccessExp",System.currentTimeMillis()+tok.optLong("expires_in",3600)*1000).apply();
                ensureSpreadsheet();
                msg="Google tersambung, spreadsheet Meowney siap";
                backupGoogle(true);
            }catch(Exception e){msg="Login Google belum berhasil, cek Client ID dan izin API-nya";}
            final String m=msg;runOnUiThread(()->{toast(m);if(root!=null&&tab==4)render();});
        }).start();
    }
    String httpForm(String url,String body,String bearer)throws Exception{
        HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
        c.setConnectTimeout(15000);c.setReadTimeout(30000);c.setRequestMethod("POST");c.setDoOutput(true);
        c.setRequestProperty("Content-Type","application/x-www-form-urlencoded");
        if(bearer!=null)c.setRequestProperty("Authorization","Bearer "+bearer);
        try(OutputStream out=c.getOutputStream()){out.write(body.getBytes(StandardCharsets.UTF_8));}
        return readHttp(c);
    }
    String readHttp(HttpURLConnection c)throws Exception{
        int code=c.getResponseCode();
        InputStream in=code>=200&&code<400?c.getInputStream():c.getErrorStream();
        StringBuilder sb=new StringBuilder();
        if(in!=null)try(BufferedReader r=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))){String l;while((l=r.readLine())!=null)sb.append(l);}
        if(code>=400)throw new IOException("HTTP "+code+" "+sb);
        return sb.toString();
    }
    String googleToken()throws Exception{
        String access=prefs.getString("gAccess","");
        if(!access.isEmpty()&&System.currentTimeMillis()<prefs.getLong("gAccessExp",0)-60000)return access;
        String body="client_id="+URLEncoder.encode(prefs.getString("gClientId",""),"UTF-8")
            +"&refresh_token="+URLEncoder.encode(prefs.getString("gRefresh",""),"UTF-8")
            +"&grant_type=refresh_token";
        JSONObject tok=new JSONObject(httpForm("https://oauth2.googleapis.com/token",body,null));
        access=tok.getString("access_token");
        prefs.edit().putString("gAccess",access).putLong("gAccessExp",System.currentTimeMillis()+tok.optLong("expires_in",3600)*1000).apply();
        return access;
    }
    String googleApi(String method,String url,String jsonBody)throws Exception{
        HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
        c.setConnectTimeout(15000);c.setReadTimeout(30000);c.setRequestMethod(method);
        c.setRequestProperty("Authorization","Bearer "+googleToken());
        if(jsonBody!=null){c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");
            try(OutputStream out=c.getOutputStream()){out.write(jsonBody.getBytes(StandardCharsets.UTF_8));}}
        return readHttp(c);
    }
    String ensureSpreadsheet()throws Exception{
        String id=prefs.getString("gSheetId","");
        if(!id.isEmpty())return id;
        // cari spreadsheet Meowney yang pernah dibuat aplikasi ini
        String q=URLEncoder.encode("name='Meowney' and mimeType='application/vnd.google-apps.spreadsheet' and trashed=false","UTF-8");
        JSONObject list=new JSONObject(googleApi("GET","https://www.googleapis.com/drive/v3/files?q="+q+"&fields=files(id,name)",null));
        JSONArray files=list.optJSONArray("files");
        if(files!=null&&files.length()>0)id=files.getJSONObject(0).getString("id");
        else{
            JSONObject created=new JSONObject(googleApi("POST","https://sheets.googleapis.com/v4/spreadsheets",
                new JSONObject().put("properties",new JSONObject().put("title","Meowney")).toString()));
            id=created.getString("spreadsheetId");
        }
        prefs.edit().putString("gSheetId",id).apply();
        return id;
    }
    JSONArray sheetRows()throws Exception{
        JSONArray rows=new JSONArray();
        rows.put(new JSONArray(new String[]{"id","tanggal","jam","toko","total","kategori","bayar","jenis","barang"}));
        for(JSONObject t:sorted()){
            JSONArray r=new JSONArray();
            r.put(t.optString("id"));r.put(t.optString("date"));r.put(t.optString("time"));
            r.put(t.optString("store"));r.put(t.optLong("total"));r.put(t.optString("category"));
            r.put(t.optString("method"));r.put(t.optString("type","expense"));r.put(t.optString("items"));
            rows.put(r);
        }
        // baris penanda uang bulanan + profil, biar ikut tercadangkan
        JSONObject money=new JSONObject();
        for(Map.Entry<String,?> e:prefs.getAll().entrySet())if(e.getKey().startsWith("money_"))money.put(e.getKey(),e.getValue());
        JSONArray meta=new JSONArray();meta.put("__meta__");meta.put(money.toString());
        meta.put(prefs.getString("name","Zar"));meta.put(prefs.getString("bio",""));
        rows.put(meta);
        return rows;
    }
    void backupGoogle(boolean manual){
        if(!googleConnected()){if(manual)googleConnect();return;}
        if(syncing)return;syncing=true;
        new Thread(()->{
            String msg;
            try{
                String id=ensureSpreadsheet();
                googleApi("POST","https://sheets.googleapis.com/v4/spreadsheets/"+id+"/values/Sheet1!A1:Z10000:clear","{}");
                JSONObject body=new JSONObject();body.put("range","Sheet1!A1");body.put("majorDimension","ROWS");body.put("values",sheetRows());
                googleApi("PUT","https://sheets.googleapis.com/v4/spreadsheets/"+id+"/values/Sheet1!A1?valueInputOption=RAW",body.toString());
                String when=new SimpleDateFormat("d MMM HH.mm",new Locale("id","ID")).format(new Date());
                prefs.edit().putString("lastSync",when).apply();msg="Sudah tercadangkan ke Spreadsheet "+when;
            }catch(Exception e){msg="Cadangan Spreadsheet belum berhasil, cek internetnya";}
            syncing=false;final String m=msg;
            runOnUiThread(()->{if(manual){toast(m);if(tab==4)render();}});
        }).start();
    }
    void restoreGoogle(){
        if(!googleConnected()){googleConnect();return;}
        new AlertDialog.Builder(this).setTitle("Ambil dari Spreadsheet?")
            .setMessage("Catatan di HP diganti dengan isi spreadsheet Meowney.")
            .setPositiveButton("Ambil",(d,w)->{
                toast("Lagi mengambil…");
                new Thread(()->{
                    String msg;
                    try{
                        String id=ensureSpreadsheet();
                        JSONObject o=new JSONObject(googleApi("GET","https://sheets.googleapis.com/v4/spreadsheets/"+id+"/values/Sheet1!A2:Z10000",null));
                        JSONArray vals=o.optJSONArray("values");if(vals==null)throw new IOException("kosong");
                        JSONArray arr=new JSONArray();
                        for(int i=0;i<vals.length();i++){
                            JSONArray r=vals.getJSONArray(i);
                            if(r.length()>0&&"__meta__".equals(r.optString(0))){
                                try{JSONObject money=new JSONObject(r.optString(1));
                                    SharedPreferences.Editor ed=prefs.edit();Iterator<String> it=money.keys();
                                    while(it.hasNext()){String k=it.next();ed.putLong(k,money.optLong(k));}
                                    if(r.length()>2)ed.putString("name",r.optString(2));
                                    if(r.length()>3)ed.putString("bio",r.optString(3));
                                    ed.apply();}catch(Exception ignored){}
                                continue;
                            }
                            JSONObject t=new JSONObject();
                            t.put("id",r.optString(0));t.put("date",r.optString(1));t.put("time",r.optString(2));
                            t.put("store",r.optString(3));
                            try{t.put("total",Long.parseLong(r.optString(4).replaceAll("[^0-9]","")));}catch(Exception e2){t.put("total",0);}
                            t.put("category",r.optString(5));t.put("method",r.optString(6));
                            t.put("type",r.optString(7,"expense"));t.put("items",r.optString(8));
                            arr.put(t);
                        }
                        txs=arr;prefs.edit().putString("txs",txs.toString()).apply();
                        msg="Berhasil, "+txs.length()+" catatan diambil";
                    }catch(Exception e){msg="Belum berhasil mengambil dari Spreadsheet";}
                    final String m=msg;runOnUiThread(()->{toast(m);render();});
                }).start();
            }).setNegativeButton("Batal",null).show();
    }
    void sheetsCard(){
        add(content,tv("Cadangan Spreadsheet",18,NAVY,true),-1,-2,24);
        LinearLayout c=card();c.setOnTouchListener(null);add(content,c,-1,-2,10);
        String last=prefs.getString("lastSync","");
        if(googleConnected()){
            c.addView(tv("Google sudah tersambung",15,INK,true));
            add(c,tv(last.isEmpty()?"Spreadsheet Meowney dibuat otomatis di Drive kamu.":"Terakhir tercadangkan "+last+". Spreadsheet Meowney ada di Drive kamu.",13,MUTED,false),-1,-2,6);
            Button now=btn("Cadangkan sekarang",PEACH,Color.WHITE);now.setOnClickListener(v->backupGoogle(true));add(c,now,-1,-2,14);
            Button restore=btn("Ambil dari Spreadsheet",Color.WHITE,NAVY);restore.setBackground(bgLine(Color.WHITE,28,LINE));
            restore.setOnClickListener(v->restoreGoogle());add(c,restore,-1,-2,10);
            Button open=btn("Buka spreadsheetnya",Color.WHITE,NAVY);open.setBackground(bgLine(Color.WHITE,28,LINE));
            open.setOnClickListener(v->{String id=prefs.getString("gSheetId","");
                if(id.isEmpty())toast("Spreadsheetnya belum dibuat, cadangkan dulu ya");
                else try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://docs.google.com/spreadsheets/d/"+id)));}catch(Exception e){toast("Tidak bisa dibuka");}});
            add(c,open,-1,-2,10);
            Button off=btn("Putuskan Google",Color.WHITE,GOLD_DARK);off.setBackground(bgLine(Color.WHITE,28,LINE));
            off.setOnClickListener(v->{prefs.edit().remove("gRefresh").remove("gAccess").remove("gSheetId").apply();toast("Google diputuskan");render();});
            add(c,off,-1,-2,10);
        }else{
            c.addView(tv("Login Google, langsung tersambung",15,INK,true));
            add(c,tv("Sekali klik login, spreadsheet Meowney dibuat otomatis di Drive kamu dan catatanmu tercadangkan sendiri tiap ada perubahan. Tidak perlu tempel alamat apa pun.",13,MUTED,false),-1,-2,6);
            Button connect=btn("Sambungkan Google",PEACH,Color.WHITE);connect.setOnClickListener(v->googleConnect());add(c,connect,-1,-2,14);
            Button old=btn("Cara lama pakai Apps Script",Color.WHITE,NAVY);old.setBackground(bgLine(Color.WHITE,28,LINE));old.setTextSize(13);
            LinearLayout oldBox=col();oldBox.setVisibility(View.GONE);
            EditText url=input("Alamat Apps Script");url.setText(sheetUrl());url.setSingleLine(true);
            add(oldBox,url,-1,dp(54),12);
            Button saveUrl=btn("Simpan alamat",NAVY,Color.WHITE);
            saveUrl.setOnClickListener(v->{prefs.edit().putString("sheetUrl",url.getText().toString().trim()).apply();toast("Alamat tersimpan");backupSheets(true);});
            add(oldBox,saveUrl,-1,-2,10);
            old.setOnClickListener(v->oldBox.setVisibility(oldBox.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));
            add(c,old,-1,-2,10);c.addView(oldBox);
        }
    }

    void showSuccess(JSONObject o){
        overlay=newOverlay(NAVY);SuccessView v=new SuccessView(this,o);overlay.addView(v,new FrameLayout.LayoutParams(-1,-1));
        v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);v.setOnClickListener(x->{closeOverlay();tab=0;render();});
    }
    class SuccessView extends View{
        final JSONObject o;final long start=SystemClock.uptimeMillis();final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        SuccessView(Context c,JSONObject o){super(c);this.o=o;}
        void text(Canvas cv,String s,float y,int size,int color,boolean bold){p.setColor(color);p.setTextSize(dp(size));p.setTypeface(bold?fontBold:font);p.setTextAlign(Paint.Align.CENTER);cv.drawText(s,getWidth()/2f,y,p);}
        protected void onDraw(Canvas cv){
            float t=(SystemClock.uptimeMillis()-start)/1000f,w=getWidth(),h=getHeight(),cy=h*.46f;
            p.setColor(0x22FF7A59);RectF ray=new RectF(w/2-h,cy-h,w/2+h,cy+h);for(int i=0;i<12;i++)cv.drawArc(ray,i*30+t*8,13,true,p);
            float k=Math.min(1,t/.6f),pop=1+2.7f*(float)Math.pow(k-1,3)+1.7f*(k-1)*(k-1);
            cv.save();cv.translate(w/2,cy+(float)Math.sin(t*3)*dp(6));cv.scale(pop,pop);p.setColor(PEACH2);cv.drawCircle(0,0,dp(112),p);cv.translate(-dp(105),-dp(105));drawCat(cv,dp(210),dp(210));cv.restore();
            text(cv,"Udah kecatat!",h*.2f,28,Color.WHITE,true);
            boolean in=o.optString("type","expense").equals("income");
            text(cv,(in?"+":"-")+rp((long)(o.optLong("total")*Math.min(1,t/.9))),h*.72f,36,Color.WHITE,true);
            text(cv,cleanStore(o.optString("store"))+" · "+o.optString("method"),h*.72f+dp(32),14,PEACH2,false);
            text(cv,"Ketuk di mana saja buat balik",h-dp(48),13,0xFFA9C6BC,false);
            int[] cols={PEACH,AMBER,MINT,Color.WHITE,PEACH2};Random r=new Random(7);
            if(t<3.5f)for(int i=0;i<80;i++){float x=r.nextFloat()*w,y=-r.nextFloat()*h*.6f+t*h*(.3f+r.nextFloat()*.5f);p.setColor(cols[i%5]);cv.save();cv.translate(x,y);cv.rotate(t*180+i*37);cv.drawRect(-dp(4),-dp(2),dp(4),dp(2),p);cv.restore();}
            postInvalidateOnAnimation();
        }
    }
    class ScanFrame extends View{
        final boolean moving;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        ScanFrame(Context c,boolean moving){super(c);this.moving=moving;}
        protected void onDraw(Canvas cv){
            float l=dp(32),r=getWidth()-l,t=dp(110),b=getHeight()-dp(184),n=dp(34);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(5));p.setStrokeCap(Paint.Cap.ROUND);p.setColor(PEACH);
            for(float[] q:new float[][]{{l,t,1,1},{r,t,-1,1},{l,b,1,-1},{r,b,-1,-1}}){cv.drawLine(q[0],q[1],q[0]+n*q[2],q[1],p);cv.drawLine(q[0],q[1],q[0],q[1]+n*q[3],p);}
            if(!moving)return;
            float k=(SystemClock.uptimeMillis()%1600)/800f;if(k>1)k=2-k;float y=t+(b-t)*k;
            p.setStyle(Paint.Style.FILL);p.setColor(0x44FF7A59);cv.drawRect(l,y-dp(22),r,y,p);p.setColor(PEACH);cv.drawRect(l,y,r,y+dp(3),p);
            postInvalidateOnAnimation();
        }
    }
    class SwipeView extends View{
        final Runnable action;float x;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        SwipeView(Context c,Runnable a){super(c);action=a;}
        protected void onDraw(Canvas cv){
            float h=getHeight(),w=getWidth();p.setColor(NAVY);cv.drawRoundRect(new RectF(0,0,w,h),h/2,h/2,p);
            p.setTextAlign(Paint.Align.CENTER);p.setTypeface(fontBold);p.setTextSize(dp(15));p.setColor(Color.WHITE);cv.drawText("Geser buat simpan",w/2+dp(16),h/2+dp(5),p);
            p.setColor(PEACH);cv.drawRoundRect(new RectF(dp(5),dp(5),x+h-dp(5),h-dp(5)),h/2,h/2,p);p.setColor(NAVY);p.setTextSize(dp(22));cv.drawText("»",x+h/2,h/2+dp(7),p);
        }
        public boolean onTouchEvent(MotionEvent e){
            float max=getWidth()-getHeight();
            if(e.getAction()==MotionEvent.ACTION_DOWN){if(e.getX()>getHeight()*1.5f)return false;getParent().requestDisallowInterceptTouchEvent(true);return true;}
            if(e.getAction()==MotionEvent.ACTION_MOVE)x=Math.max(0,Math.min(max,e.getX()-getHeight()/2f));
            else{boolean ok=e.getAction()==MotionEvent.ACTION_UP&&x>=max*.9f;ValueAnimator a=ValueAnimator.ofFloat(x,0);a.addUpdateListener(v->{x=(float)v.getAnimatedValue();invalidate();});a.setStartDelay(ok?250:0);a.start();if(ok){x=max;action.run();}}
            invalidate();return true;
        }
    }
    void countUp(TextView t,long value){ValueAnimator a=ValueAnimator.ofFloat(0,1);a.setDuration(1300);a.setInterpolator(new DecelerateInterpolator(1.8f));a.addUpdateListener(v->t.setText(rp((long)(value*(double)(float)v.getAnimatedValue()))));a.start();}
    class ChartView extends View{
        final long chartStart=SystemClock.uptimeMillis();
        ChartView(Context c){super(c);}
        protected void onMeasure(int w,int h){setMeasuredDimension(MeasureSpec.getSize(w),dp(170));}
        protected void onDraw(Canvas cv){
            Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);Calendar now=Calendar.getInstance();long max=1;long[] vals=new long[12];String[] labels=new String[12];
            for(int i=11;i>=0;i--){Calendar cc=(Calendar)now.clone();cc.add(Calendar.MONTH,-(11-i));vals[i]=monthTotal(cc.get(Calendar.YEAR),cc.get(Calendar.MONTH)+1);labels[i]=monthName(cc.get(Calendar.MONTH)+1).substring(0,3);max=Math.max(max,vals[i]);}
            float bw=getWidth()/12f;
            for(int i=0;i<12;i++){float grow=Math.min(1,(SystemClock.uptimeMillis()-chartStart-i*55)/700f);grow=grow<=0?0:1+(float)(2.2*Math.pow(grow-1,3)+1.2*Math.pow(grow-1,2));grow=Math.min(grow,1.06f);float bh=(float)vals[i]/max*dp(105)*Math.max(0,grow);RectF r=new RectF(i*bw+dp(4),dp(125)-bh,(i+1)*bw-dp(4),dp(125));
                if(i==11)p.setShader(new LinearGradient(0,r.top,0,r.bottom,AMBER,PEACH,Shader.TileMode.CLAMP));else p.setShader(new LinearGradient(0,r.top,0,r.bottom,MINT,NAVY2,Shader.TileMode.CLAMP));
                cv.drawRoundRect(r,dp(8),dp(8),p);p.setShader(null);
                if(bh>dp(8)){p.setColor(i==11?PEACH:MINT);cv.drawCircle(i*bw+bw/2,dp(125)-bh,dp(4),p);}
                p.setColor(MUTED);p.setTextSize(dp(10));p.setTypeface(font);p.setTextAlign(Paint.Align.CENTER);cv.drawText(labels[i],i*bw+bw/2,dp(145),p);}if(SystemClock.uptimeMillis()-chartStart<1600)postInvalidateOnAnimation();
        }
    }
    class CatDrawable extends android.graphics.drawable.Drawable{
        public void draw(Canvas cv){drawCat(cv,getBounds().width(),getBounds().height());}
        public void setAlpha(int a){}public void setColorFilter(ColorFilter f){}public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
    class CatView extends View{
        final int pose;
        CatView(Context c){this(c,0);}
        CatView(Context c,int pose){super(c);this.pose=pose;}
        protected void onDraw(Canvas cv){drawCat(cv,getWidth(),getHeight(),pose);}
    }
    void drawCat(Canvas cv,int w,int h){drawCat(cv,w,h,0);}
    void drawCat(Canvas cv,int w,int h,int pose){
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);float cx=w/2f,cy=h*0.46f,r=Math.min(w,h)*0.30f;
        if(pose==3){cv.save();cv.rotate(-9,cx,cy);} // melompat miring
        // sitting blob body
        p.setColor(NAVY);
        Path body=new Path();body.moveTo(cx-r*1.05f,h*0.94f);
        body.cubicTo(cx-r*1.15f,cy+r*0.7f,cx-r*0.72f,cy+r*0.55f,cx-r*0.62f,cy+r*0.2f);
        body.lineTo(cx+r*0.62f,cy+r*0.2f);
        body.cubicTo(cx+r*0.72f,cy+r*0.55f,cx+r*1.15f,cy+r*0.7f,cx+r*1.05f,h*0.94f);
        body.close();cv.drawPath(body,p);
        // ears
        Path ear=new Path();ear.moveTo(cx-r*0.82f,cy-r*0.42f);ear.lineTo(cx-r*0.98f,cy-r*1.28f);ear.lineTo(cx-r*0.10f,cy-r*0.86f);ear.close();cv.drawPath(ear,p);
        Path ear2=new Path();ear2.moveTo(cx+r*0.82f,cy-r*0.42f);ear2.lineTo(cx+r*0.98f,cy-r*1.28f);ear2.lineTo(cx+r*0.10f,cy-r*0.86f);ear2.close();cv.drawPath(ear2,p);
        p.setColor(PEACH);
        Path in1=new Path();in1.moveTo(cx-r*0.72f,cy-r*0.58f);in1.lineTo(cx-r*0.82f,cy-r*1.02f);in1.lineTo(cx-r*0.34f,cy-r*0.78f);in1.close();cv.drawPath(in1,p);
        Path in2=new Path();in2.moveTo(cx+r*0.72f,cy-r*0.58f);in2.lineTo(cx+r*0.82f,cy-r*1.02f);in2.lineTo(cx+r*0.34f,cy-r*0.78f);in2.close();cv.drawPath(in2,p);
        // head blob
        p.setColor(NAVY);cv.drawCircle(cx,cy,r,p);
        cv.drawCircle(cx-r*0.72f,cy+r*0.34f,r*0.42f,p);cv.drawCircle(cx+r*0.72f,cy+r*0.34f,r*0.42f,p);
        if(pose==2){ // tidur: mata terpejam
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(2f,r*0.07f));p.setStrokeCap(Paint.Cap.ROUND);p.setColor(Color.WHITE);
            cv.drawArc(new RectF(cx-r*0.62f,cy-r*0.18f,cx-r*0.14f,cy+r*0.22f),200,140,false,p);
            cv.drawArc(new RectF(cx+r*0.14f,cy-r*0.18f,cx+r*0.62f,cy+r*0.22f),200,140,false,p);
            p.setStyle(Paint.Style.FILL);p.setColor(MINT);p.setTextSize(r*0.55f);p.setTypeface(fontBold);p.setTextAlign(Paint.Align.CENTER);
            cv.drawText("z",cx+r*0.95f,cy-r*0.85f,p);p.setTextSize(r*0.38f);cv.drawText("z",cx+r*1.18f,cy-r*1.12f,p);
        }else if(pose==5){ // mata bintang, semangat
            p.setColor(AMBER);
            for(float ex:new float[]{cx-r*0.38f,cx+r*0.38f}){
                Path star=new Path();
                for(int i=0;i<10;i++){double ang=-Math.PI/2+i*Math.PI/5;float rr=i%2==0?r*0.34f:r*0.15f;
                    float x=ex+(float)(Math.cos(ang)*rr),y=cy-r*0.02f+(float)(Math.sin(ang)*rr);
                    if(i==0)star.moveTo(x,y);else star.lineTo(x,y);}
                star.close();cv.drawPath(star,p);}
        }else{
            p.setColor(Color.WHITE);cv.drawCircle(cx-r*0.38f,cy-r*0.02f,r*0.30f,p);cv.drawCircle(cx+r*0.38f,cy-r*0.02f,r*0.30f,p);
            p.setColor(NAVY);float look=pose==4?0:r*0.12f;
            cv.drawCircle(cx-r*0.38f+look,cy+(pose==4?r*0.10f:r*0.04f),r*0.15f,p);
            cv.drawCircle(cx+r*0.38f+look,cy+(pose==4?r*0.10f:r*0.04f),r*0.15f,p);
            p.setColor(Color.WHITE);cv.drawCircle(cx-r*0.43f+look,cy-r*0.02f,r*0.055f,p);cv.drawCircle(cx+r*0.33f+look,cy-r*0.02f,r*0.055f,p);
        }
        // nose and mouth
        p.setColor(PEACH);Path nose=new Path();nose.moveTo(cx-r*0.09f,cy+r*0.34f);nose.lineTo(cx+r*0.09f,cy+r*0.34f);nose.lineTo(cx,cy+r*0.47f);nose.close();cv.drawPath(nose,p);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(2f,r*0.055f));p.setStrokeCap(Paint.Cap.ROUND);p.setColor(Color.WHITE);
        cv.drawArc(new RectF(cx-r*0.24f,cy+r*0.36f,cx,cy+r*0.66f),15,150,false,p);
        cv.drawArc(new RectF(cx,cy+r*0.36f,cx+r*0.24f,cy+r*0.66f),15,150,false,p);
        // whiskers
        p.setColor(0xFF7FA396);p.setStrokeWidth(Math.max(1.5f,r*0.04f));
        cv.drawLine(cx-r*1.02f,cy+r*0.30f,cx-r*0.62f,cy+r*0.38f,p);
        cv.drawLine(cx-r*1.00f,cy+r*0.52f,cx-r*0.62f,cy+r*0.50f,p);
        cv.drawLine(cx+r*1.02f,cy+r*0.30f,cx+r*0.62f,cy+r*0.38f,p);
        cv.drawLine(cx+r*1.00f,cy+r*0.52f,cx+r*0.62f,cy+r*0.50f,p);
        p.setStyle(Paint.Style.FILL);
        // peach cheeks and paws
        p.setColor(PEACH);cv.drawCircle(cx-r*0.78f,cy+r*0.52f,r*0.14f,p);cv.drawCircle(cx+r*0.78f,cy+r*0.52f,r*0.14f,p);
        cv.drawCircle(cx-r*0.52f,h*0.93f,r*0.20f,p);cv.drawCircle(cx+r*0.52f,h*0.93f,r*0.20f,p);
        if(pose==1){ // paw melambai ke atas
            p.setColor(NAVY);cv.save();cv.translate(cx+r*0.95f,cy+r*0.55f);cv.rotate(-32);
            cv.drawRoundRect(new RectF(-r*0.17f,-r*1.05f,r*0.17f,0),r*0.17f,r*0.17f,p);cv.restore();
            p.setColor(PEACH);cv.drawCircle(cx+r*1.28f,cy-r*0.42f,r*0.21f,p);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(2f,r*0.06f));p.setStrokeCap(Paint.Cap.ROUND);p.setColor(MINT);
            cv.drawArc(new RectF(cx+r*1.02f,cy-r*0.92f,cx+r*1.58f,cy-r*0.36f),-70,80,false,p);
            cv.drawArc(new RectF(cx+r*0.92f,cy-r*1.08f,cx+r*1.74f,cy-r*0.26f),-70,80,false,p);
            p.setStyle(Paint.Style.FILL);
        }
        if(pose==4){ // baca struk
            p.setColor(Color.WHITE);
            RectF paper=new RectF(cx-r*0.58f,h*0.66f,cx+r*0.58f,h*0.97f);
            cv.drawRoundRect(paper,r*0.10f,r*0.10f,p);
            p.setColor(LINE);for(int i=0;i<3;i++)cv.drawRoundRect(new RectF(cx-r*0.40f,h*0.72f+i*r*0.24f,cx+r*0.40f,h*0.72f+i*r*0.24f+r*0.10f),r*0.05f,r*0.05f,p);
            p.setColor(PEACH);cv.drawCircle(cx-r*0.62f,h*0.82f,r*0.18f,p);cv.drawCircle(cx+r*0.62f,h*0.82f,r*0.18f,p);
        }else{
            p.setColor(PEACH);cv.drawCircle(cx,h*0.80f,r*0.30f,p);
            p.setColor(NAVY);p.setTextSize(r*0.42f);p.setTypeface(fontBold);p.setTextAlign(Paint.Align.CENTER);
            cv.drawText("Rp",cx,h*0.80f+r*0.15f,p);
        }
        if(pose==3)cv.restore();
    }

    class PageBg extends android.graphics.drawable.Drawable{
        public void draw(Canvas cv){
            Rect b=getBounds();Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setShader(new LinearGradient(0,0,b.width(),dp(190),NAVY,NAVY2,Shader.TileMode.CLAMP));
            cv.drawRect(b,p);p.setShader(null);
            // lingkaran lembut di area header saja, rapi tidak nabrak konten
            p.setColor(0x1C57C7A3);cv.drawCircle(b.width()*0.88f,dp(18),dp(74),p);
            p.setColor(0x18FF7A59);cv.drawCircle(b.width()*0.06f,dp(96),dp(46),p);
            p.setColor(0x14FFB25E);cv.drawCircle(b.width()*0.62f,dp(6),dp(34),p);
            // lembar cream dengan satu lengkungan halus
            float edge=dp(140);
            Path sheet=new Path();sheet.moveTo(b.left,edge-dp(18));
            sheet.quadTo(b.width()*0.5f,edge+dp(22),b.right,edge-dp(18));
            sheet.lineTo(b.right,b.bottom);sheet.lineTo(b.left,b.bottom);sheet.close();
            p.setColor(CREAM);cv.drawPath(sheet,p);
            Path line=new Path();line.moveTo(b.left,edge-dp(18));
            line.quadTo(b.width()*0.5f,edge+dp(22),b.right,edge-dp(18));
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setColor(PEACH);
            cv.drawPath(line,p);p.setStyle(Paint.Style.FILL);
        }
        public void setAlpha(int a){}public void setColorFilter(ColorFilter f){}public int getOpacity(){return PixelFormat.OPAQUE;}
    }
    class DripsView extends View{
        final long t0=SystemClock.uptimeMillis();final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        DripsView(Context c){super(c);}
        protected void onDraw(Canvas cv){
            float t=(SystemClock.uptimeMillis()-t0)/1000f,w=getWidth(),h=getHeight();
            // lingkaran cahaya lembut di belakang kucing
            for(int i=3;i>=1;i--){p.setColor(i==1?0x2AFF7A59:0x1457C7A3);
                float r=dp(90+i*46)+ (float)Math.sin(t*2.2+i)*dp(7);
                cv.drawCircle(w/2,h*0.44f,r,p);}
            // koin beterbangan naik
            Random rnd=new Random(11);
            for(int i=0;i<16;i++){float seed=rnd.nextFloat(),sp=.12f+rnd.nextFloat()*.16f;
                float y=h-((t*sp+seed)%1f)*h;
                float x=seed*w+(float)Math.sin(t*2+i*1.7)*dp(14);
                float r=dp(5)+seed*dp(8);
                p.setColor(i%3==0?MINT:(i%3==1?PEACH:AMBER));p.setAlpha(150);
                cv.drawCircle(x,y,r,p);
                p.setColor(NAVY);p.setAlpha(190);p.setTextSize(r*1.05f);p.setTypeface(fontBold);p.setTextAlign(Paint.Align.CENTER);
                cv.drawText("Rp",x,y+r*0.38f,p);p.setAlpha(255);}
            // jejak kaki kucing berjalan di bawah
            for(int i=0;i<5;i++){float k=((t*.55f)+i*.2f)%1f;float x=w*.16f+k*w*.68f;
                float y=h*.86f+(i%2==0?-dp(9):dp(9));float a=(float)Math.sin(k*Math.PI);
                p.setColor(PEACH2);p.setAlpha((int)(200*a));
                cv.save();cv.translate(x,y);cv.rotate(18);
                cv.drawOval(new RectF(-dp(9),-dp(7),dp(9),dp(9)),p);
                for(int j=-1;j<=1;j++)cv.drawCircle(j*dp(9),-dp(12),dp(4),p);
                cv.restore();p.setAlpha(255);}
            postInvalidateOnAnimation();
        }
    }
}
