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

public class MainActivity extends Activity {
    static final int NAVY=0xFF14142B, NAVY2=0xFF1E1E3F, PEACH=0xFFFFB59E, PEACH2=0xFFFFD9C7, CREAM=0xFFFFF7F0, INK=0xFF23233A, MUTED=0xFF8B8BA3;
    Typeface font, fontBold;
    FrameLayout root; LinearLayout content, nav;
    int tab=0; String searchQ="";String histFilter="Semua";
    JSONArray txs=new JSONArray();
    SharedPreferences prefs;
    TextRecognizer recognizer;
    Uri pendingPhoto; String pendingPhotoPath="";
    static final int REQ_PICK=11, REQ_PROFILE=12, REQ_CAMERA=13;
    String[] tabNames={"Home","Riwayat","Tambah","Ringkasan","Profile"};
    String[] categories={"Belanja Harian","Makanan dan Minuman","Transportasi","Tagihan","Kesehatan","Hiburan","Lainnya"};
    String[] methods={"Tunai","QRIS","E-wallet","Kartu","Transfer"};

    protected void onCreate(Bundle b){
        super.onCreate(b);
        prefs=getSharedPreferences("data",MODE_PRIVATE);
        try{ font=Typeface.createFromAsset(getAssets(),"font.ttf"); fontBold=Typeface.create(font,Typeface.BOLD);}catch(Exception e){font=Typeface.DEFAULT;fontBold=Typeface.DEFAULT_BOLD;}
        load();
        recognizer=TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        showSplash();
    }
    void load(){ try{txs=new JSONArray(prefs.getString("txs","[]"));}catch(Exception e){txs=new JSONArray();} }
    void save(){ prefs.edit().putString("txs",txs.toString()).apply(); }
    int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
    GradientDrawable bg(int color,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));return g;}
    TextView tv(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setTypeface(bold?fontBold:font);return t;}
    Button btn(String s,int color,int textColor){Button b=new Button(this);b.setText(s);b.setTextColor(textColor);b.setTypeface(fontBold);b.setTextSize(15);b.setBackground(bg(color,28));b.setAllCaps(false);b.setPadding(dp(18),dp(10),dp(18),dp(10));pressAnim(b);return b;}
    void pressAnim(View v){v.setOnTouchListener((view,ev)->{if(ev.getAction()==MotionEvent.ACTION_DOWN)view.animate().scaleX(.96f).scaleY(.96f).setDuration(90).start();else if(ev.getAction()==MotionEvent.ACTION_UP||ev.getAction()==MotionEvent.ACTION_CANCEL)view.animate().scaleX(1).scaleY(1).setDuration(160).setInterpolator(new OvershootInterpolator(2)).start();return false;});}
    LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    void add(LinearLayout p,View v,int w,int h,int mt){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(w,h);lp.topMargin=dp(mt);p.addView(v,lp);}
    String rp(long v){return "Rp"+NumberFormat.getNumberInstance(new Locale("id","ID")).format(v);}

    void showSplash(){
        FrameLayout f=new FrameLayout(this);f.setBackgroundColor(NAVY);
        LinearLayout c=col();c.setGravity(Gravity.CENTER);
        CatView cat=new CatView(this);add(c,cat,dp(170),dp(170),0);
        TextView title=tv("Meowney",30,Color.WHITE,true);title.setGravity(Gravity.CENTER);add(c,title,-1,-2,10);
        TextView sub=tv("Lagi unduh data tambahan...",15,PEACH2,false);sub.setGravity(Gravity.CENTER);add(c,sub,-1,-2,4);
        ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);pb.setMax(100);pb.setProgressTintList(android.content.res.ColorStateList.valueOf(PEACH));add(c,pb,dp(210),dp(8),28);
        f.addView(c,new FrameLayout.LayoutParams(-1,-1));
        setContentView(f);
        cat.animate().translationY(-dp(10)).setDuration(650).setInterpolator(new AccelerateDecelerateInterpolator()).withEndAction(()->cat.animate().translationY(0).setDuration(650).start()).start();
        ValueAnimator va=ValueAnimator.ofInt(0,100);va.setDuration(1300);va.addUpdateListener(a->pb.setProgress((int)a.getAnimatedValue()));va.start();
        new Handler(Looper.getMainLooper()).postDelayed(this::showMain,1450);
    }

    void showMain(){
        root=new FrameLayout(this);root.setBackgroundColor(NAVY);
        ScrollView sv=new ScrollView(this);sv.setFillViewport(true);
        content=col();content.setPadding(dp(20),dp(28),dp(20),dp(130));
        sv.addView(content);root.addView(sv,new FrameLayout.LayoutParams(-1,-1));
        nav=row();nav.setBackground(bg(Color.WHITE,34));nav.setPadding(dp(8),dp(8),dp(8),dp(8));nav.setElevation(dp(10));
        FrameLayout.LayoutParams nlp=new FrameLayout.LayoutParams(-1,dp(86),Gravity.BOTTOM);nlp.setMargins(dp(16),0,dp(16),dp(16));root.addView(nav,nlp);
        setContentView(root);
        render();
    }
    void render(){
        content.removeAllViews();buildNav();
        if(tab==0)pageHome();else if(tab==1)pageHistory();else if(tab==2)pageAdd();else if(tab==3)pageSummary();else pageProfile();
        content.setAlpha(0);content.setTranslationY(dp(18));content.animate().alpha(1).translationY(0).setDuration(320).setInterpolator(new DecelerateInterpolator()).start();
    }
    void buildNav(){
        nav.removeAllViews();
        String[] icons={"⌂","☰","+","◔","○"};
        for(int i=0;i<5;i++){
            final int idx=i;LinearLayout item=col();item.setGravity(Gravity.CENTER);
            TextView ic=tv(icons[i],idx==2?28:22,idx==tab?NAVY:MUTED,true);ic.setGravity(Gravity.CENTER);
            if(idx==tab){ic.setBackground(bg(PEACH,999));ic.setLayoutParams(new LinearLayout.LayoutParams(dp(52),dp(52)));ic.setTranslationY(-dp(18));ic.setElevation(dp(6));}
            item.addView(ic);
            TextView lb=tv(tabNames[i],11,idx==tab?NAVY:MUTED,idx==tab);lb.setGravity(Gravity.CENTER);if(idx==tab)lb.setTranslationY(-dp(14));item.addView(lb);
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
    String monthName(int m){return new String[]{"","Januari","Februari","Maret","April","Mei","Juni","Juli","Agustus","September","Oktober","November","Desember"}[m];}

    LinearLayout card(){LinearLayout c=col();c.setBackground(bg(Color.WHITE,34));c.setPadding(dp(20),dp(18),dp(20),dp(18));c.setElevation(dp(4));return c;}
    void header(String title,String sub){
        LinearLayout h=row();
        LinearLayout t=col();t.addView(tv(title,27,Color.WHITE,true));if(sub!=null)t.addView(tv(sub,14,PEACH2,false));
        h.addView(t,new LinearLayout.LayoutParams(0,-2,1));
        CatView cat=new CatView(this);h.addView(cat,new LinearLayout.LayoutParams(dp(64),dp(64)));
        add(content,h,-1,-2,0);
    }
    void pageHome(){
        Calendar now=Calendar.getInstance();int y=now.get(Calendar.YEAR),m=now.get(Calendar.MONTH)+1;
        String name=prefs.getString("name","Zar");
        header("Halo, "+name,monthName(m)+" "+y);
        LinearLayout c=card();add(content,c,-1,-2,18);
        c.addView(tv("Total saldo",14,MUTED,false));c.addView(tv(rp(balance()),30,NAVY,true));add(c,tv("Pengeluaran bulan ini",14,MUTED,false),-1,-2,14);
        TextView total=tv(rp(monthTotal(y,m)),34,NAVY,true);add(c,total,-1,-2,4);
        c.addView(tv("Bulan baru mulai dari nol lagi. Histori tetap tersimpan.",13,MUTED,false));
        LinearLayout bs=row();Button scan=btn("Catat atau scan struk",PEACH,NAVY);scan.setOnClickListener(v->showScanScreen());bs.addView(scan,new LinearLayout.LayoutParams(0,-2,1));
        Button manual=btn("Catat manual",NAVY2,Color.WHITE);manual.setOnClickListener(v->{tab=2;render();});LinearLayout.LayoutParams ml=new LinearLayout.LayoutParams(0,-2,1);ml.leftMargin=dp(10);bs.addView(manual,ml);
        add(c,bs,-1,-2,16);
        LinearLayout st=card();add(content,st,-1,-2,14);st.addView(tv("Streak catatan harian: "+streak()+" hari",16,NAVY,true));st.addView(tv("Catat tiap hari biar streak-nya jalan terus.",13,MUTED,false));
        add(content,tv("12 bulan terakhir",19,Color.WHITE,true),-1,-2,24);
        LinearLayout chart=card();add(content,chart,-1,-2,10);chart.addView(new ChartView(this));
        add(content,tv("Terbaru",19,Color.WHITE,true),-1,-2,24);
        List<JSONObject> l=sorted();
        if(l.isEmpty()){LinearLayout e=card();add(content,e,-1,-2,10);e.addView(tv("Belum ada catatan. Foto struk pertamamu yuk.",15,INK,false));}
        for(int i=0;i<Math.min(5,l.size());i++)txRow(l.get(i));
    }
    void txRow(JSONObject t){
        LinearLayout c=card();c.setPadding(dp(16),dp(13),dp(16),dp(13));add(content,c,-1,-2,10);
        LinearLayout r=row();
        TextView avatar=tv(t.optString("store","?").substring(0,1).toUpperCase(),18,NAVY,true);avatar.setGravity(Gravity.CENTER);avatar.setBackground(bg(PEACH2,999));r.addView(avatar,new LinearLayout.LayoutParams(dp(46),dp(46)));
        LinearLayout mid=col();mid.setPadding(dp(12),0,0,0);mid.addView(tv(t.optString("store","Tanpa nama"),16,INK,true));mid.addView(tv(t.optString("date")+(t.optString("time").isEmpty()?"" : " "+t.optString("time"))+" "+t.optString("category")+(t.optString("source").equals("scan")?" dari scan":""),12,MUTED,false));
        r.addView(mid,new LinearLayout.LayoutParams(0,-2,1));r.addView(tv((t.optString("type","expense").equals("income")?"+":"-")+rp(t.optLong("total")),15,t.optString("type","expense").equals("income")?0xFF1B7A43:NAVY,true));c.addView(r);
        pressAnim(c);c.setOnClickListener(v->showDetail(t));
    }
    void pageHistory(){
        header("Riwayat","semua catatan pengeluaran");
        LinearLayout filters=row();for(String f:new String[]{"Semua","Pengeluaran","Pemasukan"}){Button fb=btn(f,histFilter.equals(f)?PEACH:Color.WHITE,NAVY);fb.setTextSize(13);fb.setOnClickListener(v->{histFilter=f;render();});LinearLayout.LayoutParams flp=new LinearLayout.LayoutParams(0,-2,1);flp.rightMargin=dp(8);filters.addView(fb,flp);}add(content,filters,-1,-2,14);
        EditText search=input("Cari toko atau barang");search.setText(searchQ);
        add(content,search,-1,dp(54),16);
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int b,int c){}public void onTextChanged(CharSequence s,int a,int b,int c){searchQ=s.toString();renderListOnly();}public void afterTextChanged(Editable s){}});
        renderListOnly();
    }
    void renderListOnly(){
        // hapus baris lama setelah search (index >=2)
        while(content.getChildCount()>3)content.removeViewAt(3);
        String q=searchQ.toLowerCase();int shown=0;
        String lastDay="";for(JSONObject t:sorted()){String hay=(t.optString("store")+" "+t.optString("items")+" "+t.optString("category")).toLowerCase();boolean typeOk=histFilter.equals("Semua")||(histFilter.equals("Pemasukan")==t.optString("type","expense").equals("income"));if(typeOk&&(q.isEmpty()||hay.contains(q))){if(!t.optString("date").equals(lastDay)){lastDay=t.optString("date");add(content,tv(lastDay,14,PEACH2,true),-1,-2,16);}txRow(t);shown++;}}
        if(shown==0){LinearLayout e=card();add(content,e,-1,-2,12);e.addView(tv("Nggak ketemu.",15,INK,false));}
    }
    EditText input(String hint){EditText e=new EditText(this);e.setHint(hint);e.setTextColor(INK);e.setHintTextColor(MUTED);e.setTypeface(font);e.setTextSize(15);e.setBackground(bg(Color.WHITE,28));e.setPadding(dp(18),dp(8),dp(18),dp(8));e.setSingleLine(true);return e;}
    void pageAdd(){
        header("Tambah catatan","dari foto atau isi sendiri");
        LinearLayout c=card();add(content,c,-1,-2,18);
        c.addView(tv("Foto struk atau screenshot pembayaran",17,INK,true));
        c.addView(tv("Nama toko, tanggal, jam, total, barang, dan kategorinya dibaca otomatis di HP, tanpa unduh data tambahan.",14,MUTED,false));
        Button scan=btn("AI Scan Struk",PEACH,NAVY);scan.setOnClickListener(v->showScanScreen());add(c,scan,-1,-2,14);
        Button cam=btn("Ambil foto kamera",NAVY2,Color.WHITE);cam.setOnClickListener(v->{Intent i=new Intent(MediaStore.ACTION_IMAGE_CAPTURE);try{startActivityForResult(i,REQ_CAMERA);}catch(Exception e){toast("Kamera tidak tersedia");}});add(c,cam,-1,-2,10);
        add(content,tv("Atau catat manual",19,Color.WHITE,true),-1,-2,24);
        showForm(new JSONObject(),false);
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
        header("Ringkasan","bulan ini sekilas");
        Calendar now=Calendar.getInstance();int y=now.get(Calendar.YEAR),m=now.get(Calendar.MONTH)+1;
        long total=monthTotal(y,m);int day=now.get(Calendar.DAY_OF_MONTH);
        int count=0;JSONObject biggest=null;Map<String,Long> catMap=new LinkedHashMap<>();Map<String,Long> methMap=new LinkedHashMap<>();
        for(JSONObject t:sorted()){String d=t.optString("date");if(d.length()>=7&&Integer.parseInt(d.substring(0,4))==y&&Integer.parseInt(d.substring(5,7))==m&&t.optString("type","expense").equals("expense")){count++;if(biggest==null||t.optLong("total")>biggest.optLong("total"))biggest=t;catMap.put(t.optString("category","Lainnya"),catMap.getOrDefault(t.optString("category","Lainnya"),0L)+t.optLong("total"));methMap.put(t.optString("method","Tunai"),methMap.getOrDefault(t.optString("method","Tunai"),0L)+t.optLong("total"));}}
        LinearLayout c=card();add(content,c,-1,-2,16);
        c.addView(tv("Total "+monthName(m),14,MUTED,false));c.addView(tv(rp(total),32,NAVY,true));
        long income=monthSum(y,m,"income");c.addView(tv("Pemasukan "+rp(income)+" sisa "+rp(income-total),14,INK,false));
        c.addView(tv(count+" catatan, rata-rata "+rp(day>0?total/day:0)+" per hari",14,INK,false));
        Map<String,Long> perDay=new HashMap<>();for(JSONObject t:sorted())if(t.optString("type","expense").equals("expense")&&t.optString("date").startsWith(y+"-"+String.format("%02d",m)))perDay.put(t.optString("date"),perDay.getOrDefault(t.optString("date"),0L)+t.optLong("total"));
        String worst="";long worstV=0;for(Map.Entry<String,Long> e:perDay.entrySet())if(e.getValue()>worstV){worstV=e.getValue();worst=e.getKey();}
        if(!worst.isEmpty())c.addView(tv("Hari terboros: "+worst+" "+rp(worstV),14,INK,false));
        c.addView(tv("Streak catatan: "+streak()+" hari",14,INK,false));
        if(biggest!=null)c.addView(tv("Terbesar: "+biggest.optString("store")+" "+rp(biggest.optLong("total")),14,INK,false));
        add(content,tv("Ke mana uangnya pergi",19,Color.WHITE,true),-1,-2,22);
        if(catMap.isEmpty()){LinearLayout e=card();add(content,e,-1,-2,10);e.addView(tv("Belum ada pengeluaran bulan ini.",15,INK,false));}
        long max=1;for(long v:catMap.values())max=Math.max(max,v);
        for(Map.Entry<String,Long> e:catMap.entrySet()){LinearLayout cc=card();add(content,cc,-1,-2,10);LinearLayout r=row();r.addView(tv(e.getKey(),15,INK,true),new LinearLayout.LayoutParams(0,-2,1));r.addView(tv(rp(e.getValue())+(total>0?" "+(e.getValue()*100/total)+"%":""),15,NAVY,true));cc.addView(r);ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);pb.setMax(100);pb.setProgress((int)(e.getValue()*100/max));pb.setProgressTintList(android.content.res.ColorStateList.valueOf(PEACH));add(cc,pb,-1,dp(8),10);}
        add(content,tv("Cara bayar",19,Color.WHITE,true),-1,-2,22);
        for(Map.Entry<String,Long> e:methMap.entrySet()){LinearLayout cc=card();add(content,cc,-1,-2,10);LinearLayout r=row();r.addView(tv(e.getKey(),15,INK,true),new LinearLayout.LayoutParams(0,-2,1));r.addView(tv(rp(e.getValue()),15,NAVY,true));cc.addView(r);}
        add(content,tv("12 bulan terakhir",19,Color.WHITE,true),-1,-2,22);
        LinearLayout chart=card();add(content,chart,-1,-2,10);chart.addView(new ChartView(this));
    }
    void pageProfile(){
        header("Profile","tanpa login, tersimpan di HP ini");
        LinearLayout c=card();c.setGravity(Gravity.CENTER_HORIZONTAL);add(content,c,-1,-2,18);
        ImageView photo=new ImageView(this);photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        String pp=prefs.getString("photo","");
        if(!pp.isEmpty()){try{photo.setImageURI(Uri.parse(pp));}catch(Exception ignored){}}
        if(photo.getDrawable()==null)photo.setImageDrawable(new CatDrawable());
        photo.setBackground(bg(PEACH2,999));photo.setClipToOutline(true);
        c.addView(photo,new LinearLayout.LayoutParams(dp(104),dp(104)));
        Button change=btn("Ganti foto",PEACH,NAVY);change.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,REQ_PROFILE);});add(c,change,-2,-2,12);
        EditText name=input("Nama");name.setText(prefs.getString("name","Zar"));add(c,name,-1,dp(54),14);
        EditText bio=input("Bio");bio.setText(prefs.getString("bio",""));add(c,bio,-1,dp(54),10);
        Button saveB=btn("Simpan profile",NAVY2,Color.WHITE);saveB.setOnClickListener(v->{prefs.edit().putString("name",name.getText().toString().trim()).putString("bio",bio.getText().toString().trim()).apply();toast("Profile tersimpan");render();});add(c,saveB,-1,-2,14);
        Calendar now=Calendar.getInstance();long month=monthTotal(now.get(Calendar.YEAR),now.get(Calendar.MONTH)+1);long year=0;for(int i=0;i<12;i++){Calendar cc=(Calendar)now.clone();cc.add(Calendar.MONTH,-i);year+=monthTotal(cc.get(Calendar.YEAR),cc.get(Calendar.MONTH)+1);}
        LinearLayout stats=row();add(c,stats,-1,-2,18);
        stats.addView(statBox("Bulan ini",rp(month)),new LinearLayout.LayoutParams(0,-2,1));
        View sp=new View(this);stats.addView(sp,new LinearLayout.LayoutParams(dp(10),1));
        stats.addView(statBox("12 bulan",rp(year)),new LinearLayout.LayoutParams(0,-2,1));
        View sp2=new View(this);stats.addView(sp2,new LinearLayout.LayoutParams(dp(10),1));
        stats.addView(statBox("Catatan",txs.length()+""),new LinearLayout.LayoutParams(0,-2,1));
    }
    LinearLayout statBox(String label,String value){LinearLayout c=card();c.setPadding(dp(12),dp(14),dp(12),dp(14));c.addView(tv(label,12,MUTED,false));c.addView(tv(value,15,NAVY,true));return c;}

    void pickImage(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,REQ_PICK);}
    protected void onActivityResult(int req,int res,Intent data){
        super.onActivityResult(req,res,data);
        if(res!=RESULT_OK||data==null)return;
        if(req==REQ_PROFILE&&data.getData()!=null){try{getContentResolver().takePersistableUriPermission(data.getData(),Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}prefs.edit().putString("photo",data.getData().toString()).apply();render();return;}
        if(req==REQ_PICK&&data.getData()!=null){pendingPhoto=data.getData();scanUri(data.getData());}
        if(req==REQ_CAMERA&&data.getExtras()!=null){Bitmap bmp=(Bitmap)data.getExtras().get("data");if(bmp!=null)scanImage(InputImage.fromBitmap(bmp,0));}
    }
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    ProgressDialog loading;
    void scanUri(Uri uri){try{scanImage(InputImage.fromFilePath(this,uri));}catch(Exception e){toast("Foto tidak bisa dibuka");}}
    void scanImage(InputImage image){
        loading=new ProgressDialog(this);loading.setMessage("Membaca struk...");loading.setCancelable(false);loading.show();
        recognizer.process(image).addOnSuccessListener(result->{if(loading!=null)loading.dismiss();JSONObject parsed=parseReceipt(result.getText());tab=2;render();showForm(parsed,true);})
        .addOnFailureListener(e->{if(loading!=null)loading.dismiss();toast("Struknya nggak kebaca, isi manual aja");tab=2;render();showForm(new JSONObject(),true);});
    }
    JSONObject parseReceipt(String text){
        JSONObject o=new JSONObject();String[] lines=text.split("\\n");List<String> clean=new ArrayList<>();
        for(String l:lines)if(!l.trim().isEmpty())clean.add(l.trim());
        try{
            String store="";long total=0;String date=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());String time="";String items="";
            for(int i=0;i<clean.size();i++){
                String l=clean.get(i),low=l.toLowerCase();
                if(low.contains("bayar ke")||low.contains("kirim ke")||low.startsWith("penerima")){
                    String rest=l.replaceAll("(?i).*?(bayar ke|kirim ke|penerima)[:\\s]*","").trim();
                    if(rest.length()>=2&&money(rest)==0)store=rest;
                    else{for(int j=i+1;j<Math.min(clean.size(),i+4);j++){String cand=clean.get(j);String cl=cand.toLowerCase();if(cand.length()>=2&&money(cand)==0&&!cl.contains("waktu")&&!cl.contains("rincian")&&!cl.contains("total")){store=cand;break;}}}
                }
                Matcher tm=Pattern.compile("\\b([01]?\\d|2[0-3]):([0-5]\\d)\\b").matcher(l);if(tm.find()&&(time.isEmpty()||low.contains("waktu")||low.contains("tanggal")))time=String.format("%02d:%s",Integer.parseInt(tm.group(1)),tm.group(2));
                Matcher dm=Pattern.compile("(\\d{1,2})[/\\- ]([A-Za-z]{3,9}|\\d{1,2})[/\\- ](\\d{2,4})").matcher(l);
                if(dm.find()){int day=Integer.parseInt(dm.group(1));int mon=monthNum(dm.group(2));int yr=Integer.parseInt(dm.group(3));if(yr<100)yr+=2000;if(mon>=1&&mon<=12)date=String.format("%04d-%02d-%02d",yr,mon,day);}
                if(low.contains("total")||low.contains("kamu membayar")||low.contains("jumlah")||l.contains("-Rp")||l.contains("Rp")){
                    long v=money(l);if(v>total&&!low.contains("cashback")&&!low.contains("penghematan")&&!low.contains("kembalian")&&!low.contains("tunai"))total=v;
                }
            }
            if(text.toLowerCase().contains("transfer")){String best="";for(String l:clean){String t=l.trim();if(t.matches("[A-Z]{3,}( [A-Z]{2,})+")&&!t.contains("RINCIAN")&&!t.contains("TRANSFER")&&!t.contains("DITERIMA")&&!t.contains("PENERIMA")&&t.length()>best.length())best=t;}if(!best.isEmpty())store=best;}
            if(store.toLowerCase().contains("promo")||store.toLowerCase().contains("cashback"))store="";
            if(store.toLowerCase().contains("membayar")||store.toLowerCase().contains("bayar ke"))store="";
            if(store.isEmpty())for(String l:clean){Matcher wm=Pattern.compile("\\b(IOH|IOH|PLN|PDAM|BPJS)\\b").matcher(l.toUpperCase());if(wm.find()){store=wm.group(1);break;}}
            if(store.isEmpty())for(String l:clean)if(l.trim().matches("[A-Z]{2,6}")){store=l.trim();break;}
            if(store.isEmpty())for(String l:clean){if(l.length()>2&&!l.toLowerCase().contains("rincian")&&!l.toLowerCase().contains("pembayaran")&&!l.toLowerCase().contains("waktu")&&!l.toLowerCase().contains("berhasil")&&!l.toLowerCase().contains("promo")&&!l.toLowerCase().contains("informasi")&&!l.toLowerCase().contains("kamu")&&!l.toLowerCase().contains("bayar")&&!l.toLowerCase().contains("cashback")&&!l.toLowerCase().contains("kirim")&&!l.toLowerCase().contains("membayar")&&money(l)==0){store=l;break;}}
            StringBuilder ib=new StringBuilder();
            for(String l:clean){long v=money(l);String low=l.toLowerCase();if(v>0&&v<total&&!low.contains("total")&&!low.contains("cashback")&&!low.contains("penghematan"))ib.append(l).append("\n");}
            items=ib.toString().trim();
            String all=text.toLowerCase();String method="Tunai";
            if(all.contains("qris"))method="QRIS";else if(all.contains("dana")||all.contains("ovo")||all.contains("gopay")||all.contains("shopeepay")||all.contains("e-wallet")||all.contains("berhasil"))method="E-wallet";else if(all.contains("kartu")||all.contains("debit")||all.contains("kredit"))method="Kartu";else if(all.contains("transfer"))method="Transfer";
            String cat="Lainnya";
            if(all.contains("indomaret")||all.contains("alfamart")||all.contains("supermarket")||all.contains("belanja"))cat="Belanja Harian";
            else if(all.contains("makan")||all.contains("kopi")||all.contains("resto")||all.contains("food"))cat="Makanan dan Minuman";
            else if(all.contains("bensin")||all.contains("parkir")||all.contains("gojek")||all.contains("grab")||all.contains("transport"))cat="Transportasi";
            else if(all.contains("listrik")||all.contains("pulsa")||all.contains("internet")||all.contains("tagihan")||all.contains("utilitas"))cat="Tagihan";
            else if(all.contains("apotek")||all.contains("obat")||all.contains("klinik"))cat="Kesehatan";
            o.put("store",store);o.put("date",date);o.put("time",time);o.put("total",total);o.put("items",items);o.put("method",method);o.put("category",cat);
        }catch(Exception ignored){}
        return o;
    }
    int monthNum(String s){if(s.matches("\\d+"))return Integer.parseInt(s);String[] ms={"jan","feb","mar","apr","mei","jun","jul","agu","sep","okt","nov","des"};String[] en={"jan","feb","mar","apr","may","jun","jul","aug","sep","oct","nov","dec"};String low=s.toLowerCase().substring(0,3);for(int i=0;i<12;i++)if(low.equals(ms[i])||low.equals(en[i]))return i+1;return 0;}
    long money(String l){Matcher m=Pattern.compile("(\\d{1,3}(?:[.,]\\d{3})+|\\d{4,})").matcher(l.replace(" ",""));long best=0;while(m.find()){try{long v=Long.parseLong(m.group(1).replace(".","").replace(",",""));if(v>best)best=v;}catch(Exception ignored){}}return best;}

    String selCat="Belanja Harian",selMethod="Tunai",selType="expense",formSource="manual";
    void showForm(JSONObject init,boolean fromScan){
        formSource=fromScan?"scan":"manual";if(fromScan){content.removeAllViews();buildNav();header("Tinjau Struk","cek dulu, semua bisa diedit sebelum disimpan");}
        LinearLayout c=card();add(content,c,-1,-2,14);
        EditText store=input("Nama toko / penerima");store.setText(init.optString("store"));add(c,label("Toko"),-1,-2,0);add(c,store,-1,dp(54),6);
        LinearLayout dr=row();EditText date=input("Tanggal yyyy-mm-dd");date.setText(init.optString("date",new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date())));
        EditText time=input("Jam hh:mm");time.setText(init.optString("time"));
        dr.addView(date,new LinearLayout.LayoutParams(0,dp(54),1));View sp=new View(this);dr.addView(sp,new LinearLayout.LayoutParams(dp(10),1));dr.addView(time,new LinearLayout.LayoutParams(0,dp(54),1));
        add(c,label("Tanggal dan jam"),-1,-2,12);add(c,dr,-1,-2,6);
        EditText total=input("Total (Rp)");total.setInputType(InputType.TYPE_CLASS_NUMBER);if(init.optLong("total")>0)total.setText(init.optLong("total")+"");
        add(c,label("Total"),-1,-2,12);add(c,total,-1,dp(54),6);
        EditText items=input("Barang yang dibeli");items.setSingleLine(false);items.setMinLines(2);items.setText(init.optString("items"));add(c,label("Barang"),-1,-2,12);add(c,items,-1,-2,6);
        selCat=init.optString("category","Belanja Harian");selMethod=init.optString("method","Tunai");selType=init.optString("type","expense");if(!init.optString("source").isEmpty())formSource=init.optString("source");
        add(c,label("Jenis"),-1,-2,14);LinearLayout typeRow=row();for(String[] tp:new String[][]{{"expense","Pengeluaran"},{"income","Pemasukan"}}){Button tb=btn(tp[1],selType.equals(tp[0])?PEACH:0xFFF1E8E0,NAVY);tb.setTextSize(13);tb.setOnClickListener(v->{selType=tp[0];for(int i=0;i<typeRow.getChildCount();i++){Button bb=(Button)typeRow.getChildAt(i);bb.setBackground(bg(bb.getText().toString().equals(tp[1])?PEACH:0xFFF1E8E0,28));}});LinearLayout.LayoutParams tlp=new LinearLayout.LayoutParams(0,-2,1);tlp.rightMargin=dp(8);typeRow.addView(tb,tlp);}c.addView(typeRow);
        if(formSource.equals("scan"))add(c,tv("Catatan item terdeteksi ada di kolom Barang. Total besar di atas bisa diedit, pastikan cocok dengan rincian.",13,MUTED,false),-1,-2,12);
        add(c,label("Keperluan"),-1,-2,14);c.addView(chips(categories,true));
        add(c,label("Bayar pakai"),-1,-2,14);c.addView(chips(methods,false));
        Button saveB=btn("Simpan catatan",PEACH,NAVY);add(c,saveB,-1,-2,18);
        add(c,tv("atau geser untuk simpan",13,MUTED,false),-1,-2,14);
        SeekBar swipe=new SeekBar(this);swipe.setMax(100);swipe.setProgress(0);add(c,swipe,-1,dp(48),4);
        Runnable doSave=()->{
            try{
                JSONObject o=new JSONObject();o.put("id",init.optLong("id",System.currentTimeMillis()));o.put("store",store.getText().toString().trim().isEmpty()?"Tanpa nama":store.getText().toString().trim());
                o.put("date",date.getText().toString().trim());o.put("time",time.getText().toString().trim());
                o.put("total",Long.parseLong(total.getText().toString().replaceAll("[^0-9]","").isEmpty()?"0":total.getText().toString().replaceAll("[^0-9]","")));
                o.put("items",items.getText().toString().trim());o.put("category",selCat);o.put("method",selMethod);o.put("type",selType);o.put("source",formSource);
                boolean replaced=false;for(int i=0;i<txs.length();i++)if(txAt(i).optLong("id")==o.optLong("id")){txs.put(i,o);replaced=true;}
                if(!replaced)txs.put(o);save();showSuccess(o);
            }catch(Exception e){toast("Isinya belum lengkap");}
        };
        saveB.setOnClickListener(v->doSave.run());
        swipe.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){boolean done=false;public void onProgressChanged(SeekBar sb,int prog,boolean user){if(user&&prog>=92&&!done){done=true;doSave.run();}}public void onStartTrackingTouch(SeekBar sb){}public void onStopTrackingTouch(SeekBar sb){if(sb.getProgress()<92)sb.setProgress(0);}});
        content.post(()->{});
    }
    TextView label(String s){return tv(s,13,MUTED,true);}
    View chips(String[] opts,boolean isCat){
        HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
        LinearLayout r=row();
        for(String opt:opts){
            Button b=btn(opt,(isCat?selCat:selMethod).equals(opt)?PEACH:0xFFF1E8E0,NAVY);b.setTextSize(13);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);lp.rightMargin=dp(8);r.addView(b,lp);
            b.setOnClickListener(v->{if(isCat)selCat=opt;else selMethod=opt;for(int i=0;i<r.getChildCount();i++){Button bb=(Button)r.getChildAt(i);bb.setBackground(bg(bb.getText().toString().equals(opt)?PEACH:0xFFF1E8E0,28));}});
        }
        hs.addView(r);return hs;
    }
    void showDetail(JSONObject t){
        content.removeAllViews();buildNav();header("Detail",t.optString("category"));
        LinearLayout c=card();add(content,c,-1,-2,16);
        c.addView(tv(t.optString("store"),22,INK,true));
        c.addView(tv(t.optString("date")+(t.optString("time").isEmpty()?"" : " "+t.optString("time")),14,MUTED,false));
        TextView total=tv(rp(t.optLong("total")),30,NAVY,true);add(c,total,-1,-2,12);
        c.addView(tv("Bayar pakai: "+t.optString("method"),14,INK,false));
        if(!t.optString("items").isEmpty()){add(c,label("Barang"),-1,-2,14);c.addView(tv(t.optString("items"),14,INK,false));}
        Button edit=btn("Ubah detail",PEACH,NAVY);edit.setOnClickListener(v->{content.removeAllViews();buildNav();header("Ubah catatan",null);showForm(t,false);});add(c,edit,-1,-2,18);
        Button del=btn("Hapus",0xFFFFE3E3,0xFFB3261E);del.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Hapus catatan ini?").setPositiveButton("Hapus",(d,w)->{JSONArray n=new JSONArray();for(int i=0;i<txs.length();i++)if(txAt(i).optLong("id")!=t.optLong("id"))n.put(txAt(i));txs=n;save();tab=1;render();}).setNegativeButton("Batal",null).show());add(c,del,-1,-2,10);
        Button back=btn("Kembali",NAVY2,Color.WHITE);back.setOnClickListener(v->render());add(content,back,-1,-2,14);
    }


    void showSuccess(JSONObject o){
        content.removeAllViews();buildNav();
        LinearLayout c=card();c.setGravity(Gravity.CENTER_HORIZONTAL);add(content,c,-1,-2,30);
        ConfettiView conf=new ConfettiView(this);c.addView(conf,new LinearLayout.LayoutParams(-1,dp(190)));
        TextView t=tv("Struk Berhasil Dicatat",24,NAVY,true);t.setGravity(Gravity.CENTER);add(c,t,-1,-2,8);
        TextView d=tv(o.optString("store")+" "+rp(o.optLong("total")),15,INK,false);d.setGravity(Gravity.CENTER);add(c,d,-1,-2,6);
        Button done=btn("Selesai",PEACH,NAVY);done.setOnClickListener(v->{tab=0;render();});add(c,done,-1,-2,18);
        Button again=btn("Catat lagi",NAVY2,Color.WHITE);again.setOnClickListener(v->{tab=2;render();});add(c,again,-1,-2,10);
    }
    class ConfettiView extends View{
        final int[] cols={PEACH,0xFFFFD166,0xFF7BD3A8,0xFF8EC5FF,Color.WHITE};final float[] xs=new float[70],ys=new float[70],vs=new float[70];long start=System.currentTimeMillis();
        ConfettiView(Context c){super(c);Random r=new Random(7);for(int i=0;i<70;i++){xs[i]=r.nextFloat();ys[i]=r.nextFloat()*-1;vs[i]=.25f+r.nextFloat()*.6f;}}
        protected void onDraw(Canvas cv){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);float t=(System.currentTimeMillis()-start)/1000f;for(int i=0;i<70;i++){float y=((ys[i]+t*vs[i])%1.2f)*getHeight();p.setColor(cols[i%cols.length]);cv.save();cv.translate(xs[i]*getWidth(),y);cv.rotate((t*140+i*37)%360);cv.drawRect(-dp(4),-dp(2),dp(4),dp(2),p);cv.restore();}
            CatView cat=new CatView(getContext());cat.measure(MeasureSpec.makeMeasureSpec(dp(110),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(dp(110),MeasureSpec.EXACTLY));cat.layout(0,0,dp(110),dp(110));cv.save();cv.translate(getWidth()/2f-dp(55),getHeight()/2f-dp(55));cat.draw(cv);cv.restore();
            if(t<3.5f)postInvalidateDelayed(33);}
    }
    void showScanScreen(){
        content.removeAllViews();buildNav();header("AI Scan Struk","arahkan struk ke dalam bingkai");
        FrameView fv=new FrameView(this);add(content,fv,-1,dp(380),18);
        Button cam=btn("Buka kamera",PEACH,NAVY);cam.setOnClickListener(v->{Intent i=new Intent(MediaStore.ACTION_IMAGE_CAPTURE);try{startActivityForResult(i,REQ_CAMERA);}catch(Exception e){toast("Kamera tidak tersedia");}});add(content,cam,-1,-2,16);
        Button gal=btn("Pilih dari galeri",Color.WHITE,NAVY);gal.setOnClickListener(v->pickImage());add(content,gal,-1,-2,10);
    }
    class FrameView extends View{
        FrameView(Context c){super(c);}
        protected void onDraw(Canvas cv){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(NAVY2);cv.drawRoundRect(new RectF(0,0,getWidth(),getHeight()),dp(34),dp(34),p);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(3));p.setColor(PEACH);p.setPathEffect(new DashPathEffect(new float[]{dp(14),dp(10)},0));
            cv.drawRoundRect(new RectF(dp(34),dp(44),getWidth()-dp(34),getHeight()-dp(44)),dp(26),dp(26),p);
            p.setStyle(Paint.Style.FILL);p.setPathEffect(null);p.setColor(PEACH2);p.setTextSize(dp(15));p.setTypeface(font);p.setTextAlign(Paint.Align.CENTER);
            cv.drawText("Struk atau screenshot pembayaran",getWidth()/2f,getHeight()/2f-dp(8),p);cv.drawText("di dalam bingkai ini",getWidth()/2f,getHeight()/2f+dp(20),p);}
    }
    class ChartView extends View{
        ChartView(Context c){super(c);}
        protected void onMeasure(int w,int h){setMeasuredDimension(MeasureSpec.getSize(w),dp(170));}
        protected void onDraw(Canvas cv){
            Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);Calendar now=Calendar.getInstance();long max=1;long[] vals=new long[12];String[] labels=new String[12];
            for(int i=11;i>=0;i--){Calendar cc=(Calendar)now.clone();cc.add(Calendar.MONTH,-(11-i));vals[i]=monthTotal(cc.get(Calendar.YEAR),cc.get(Calendar.MONTH)+1);labels[i]=monthName(cc.get(Calendar.MONTH)+1).substring(0,3);max=Math.max(max,vals[i]);}
            float bw=getWidth()/12f;
            for(int i=0;i<12;i++){float bh=(float)vals[i]/max*dp(105);p.setColor(i==11?PEACH:NAVY2);RectF r=new RectF(i*bw+dp(4),dp(125)-bh,(i+1)*bw-dp(4),dp(125));cv.drawRoundRect(r,dp(8),dp(8),p);
                p.setColor(MUTED);p.setTextSize(dp(10));p.setTypeface(font);p.setTextAlign(Paint.Align.CENTER);cv.drawText(labels[i],i*bw+bw/2,dp(145),p);}
        }
    }
    class CatDrawable extends android.graphics.drawable.Drawable{
        public void draw(Canvas cv){drawCat(cv,getBounds().width(),getBounds().height());}
        public void setAlpha(int a){}public void setColorFilter(ColorFilter f){}public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
    class CatView extends View{
        CatView(Context c){super(c);}
        protected void onDraw(Canvas cv){drawCat(cv,getWidth(),getHeight());}
    }
    void drawCat(Canvas cv,int w,int h){
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);float cx=w/2f,cy=h/2f,r=Math.min(w,h)*0.34f;
        p.setColor(PEACH);cv.drawCircle(cx,cy,r*1.25f,p);
        p.setColor(NAVY2);
        Path ear=new Path();ear.moveTo(cx-r*.75f,cy-r*.45f);ear.lineTo(cx-r*.95f,cy-r*1.15f);ear.lineTo(cx-r*.15f,cy-r*.8f);ear.close();cv.drawPath(ear,p);
        Path ear2=new Path();ear2.moveTo(cx+r*.75f,cy-r*.45f);ear2.lineTo(cx+r*.95f,cy-r*1.15f);ear2.lineTo(cx+r*.15f,cy-r*.8f);ear2.close();cv.drawPath(ear2,p);
        cv.drawCircle(cx,cy,r,p);
        p.setColor(Color.WHITE);cv.drawCircle(cx-r*.36f,cy-r*.08f,r*.17f,p);cv.drawCircle(cx+r*.36f,cy-r*.08f,r*.17f,p);
        p.setColor(NAVY);cv.drawCircle(cx-r*.36f,cy-r*.05f,r*.08f,p);cv.drawCircle(cx+r*.36f,cy-r*.05f,r*.08f,p);
        p.setColor(PEACH);cv.drawCircle(cx,cy+r*.28f,r*.09f,p);
        p.setStrokeWidth(dp(2));p.setStyle(Paint.Style.STROKE);p.setColor(Color.WHITE);
        cv.drawArc(new RectF(cx-r*.25f,cy+r*.22f,cx,cy+r*.52f),0,180,false,p);cv.drawArc(new RectF(cx,cy+r*.22f,cx+r*.25f,cy+r*.52f),0,180,false,p);
        p.setStyle(Paint.Style.FILL);p.setColor(PEACH);cv.drawCircle(cx-r*.68f,cy+r*.32f,r*.13f,p);cv.drawCircle(cx+r*.68f,cy+r*.32f,r*.13f,p);
    }
}
