package com.example.privatelauncher;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    SharedPreferences p; ImageView bg; GridView grid; TextView clock;
    List<ResolveInfo> apps=new ArrayList<>();List<ResolveInfo> visible=new ArrayList<>();
    int[] presets={0xFF0F2027,0xFF1A1A2E,0xFF232526,0xFF3A1C71,0xFF134E5E,0xFF41295A,0xFF000000,0xFFF5F5F5};
    String[] names={"Ocean","Midnight","Charcoal","Purple","Teal","Plum","Black","White"};
    protected void onCreate(Bundle b){super.onCreate(b);p=getSharedPreferences("ui",0);
        FrameLayout root=new FrameLayout(this);
        bg=new ImageView(this);bg.setScaleType(ImageView.ScaleType.CENTER_CROP);root.addView(bg,-1,-1);
        LinearLayout col=new LinearLayout(this);col.setOrientation(1);col.setPadding(36,70,36,30);root.addView(col,-1,-1);
        clock=new TextView(this);clock.setTextSize(42);clock.setGravity(Gravity.CENTER);col.addView(clock);
        TextView date=new TextView(this);date.setGravity(Gravity.CENTER);date.setTextSize(15);
        date.setText(new SimpleDateFormat("EEEE, MMM d",Locale.US).format(new Date()));col.addView(date);
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER);row.setPadding(0,25,0,20);
        row.addView(btn("Settings",v->settings()));row.addView(btn("Wallpaper",v->pick()));row.addView(btn("Calculator",v->calc()));
        col.addView(row);
        grid=new GridView(this);col.addView(grid,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);loadApps();apply(date);
        root.setOnLongClickListener(v->{settings();return true;});
    }
    Button btn(String t,View.OnClickListener l){Button b=new Button(this);b.setText(t);b.setAllCaps(false);b.setTextSize(13);b.setPadding(28,0,28,0);
        GradientDrawable g=new GradientDrawable();g.setColor(0x55000000);g.setCornerRadius(60);b.setBackground(g);
        b.setTextColor(Color.WHITE);b.setOnClickListener(l);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);lp.setMargins(10,0,10,0);b.setLayoutParams(lp);return b;}
    void apply(TextView date){
        String uri=p.getString("wall",null);int c=p.getInt("color",presets[1]);
        if(uri!=null){try{bg.setImageURI(Uri.parse(uri));}catch(Exception e){bg.setImageDrawable(null);bg.setBackgroundColor(c);}}
        else{GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{c,Color.BLACK});bg.setImageDrawable(g);}
        bg.setColorFilter(Color.argb(p.getInt("dim",70),0,0,0),PorterDuff.Mode.SRC_OVER);
        int tc=p.getBoolean("darkText",false)?Color.BLACK:Color.WHITE;
        clock.setTextColor(tc);date.setTextColor(tc);
        clock.setText(new SimpleDateFormat("h:mm",Locale.US).format(new Date()));
        grid.setNumColumns(p.getInt("cols",4));visible.clear();for(ResolveInfo r:apps)if(!priv().contains(r.activityInfo.packageName))visible.add(r);grid.setAdapter(new Adapter());
    }
    void loadApps(){Intent i=new Intent(Intent.ACTION_MAIN);i.addCategory(Intent.CATEGORY_LAUNCHER);
        apps=getPackageManager().queryIntentActivities(i,0);
        Collections.sort(apps,(a,b)->a.loadLabel(getPackageManager()).toString().compareToIgnoreCase(b.loadLabel(getPackageManager()).toString()));}
    class Adapter extends BaseAdapter{
        public int getCount(){return visible.size();}public Object getItem(int i){return visible.get(i);}public long getItemId(int i){return i;}
        public View getView(int i,View v,ViewGroup parent){
            LinearLayout l=new LinearLayout(MainActivity.this);l.setOrientation(1);l.setGravity(Gravity.CENTER);l.setPadding(8,22,8,22);
            ResolveInfo r=visible.get(i);ImageView im=new ImageView(MainActivity.this);
            int s=p.getInt("icon",150);im.setLayoutParams(new LinearLayout.LayoutParams(s,s));
            im.setImageDrawable(r.loadIcon(getPackageManager()));l.addView(im);
            if(p.getBoolean("labels",true)){TextView t=new TextView(MainActivity.this);
                t.setText(r.loadLabel(getPackageManager()));t.setGravity(Gravity.CENTER);t.setTextSize(12);t.setMaxLines(1);
                t.setTextColor(p.getBoolean("darkText",false)?Color.BLACK:Color.WHITE);
                t.setShadowLayer(6,0,2,Color.BLACK);l.addView(t);}
            l.setOnClickListener(x->openApp(r));
            return l;}}

    java.util.Set<String> priv(){return new java.util.HashSet<>(Arrays.asList(p.getString("private","").split(",")));}
    void savePriv(java.util.Set<String> set){StringBuilder sb=new StringBuilder();
        for(String x:set)if(!x.isEmpty())sb.append(x).append(",");
        p.edit().putString("private",sb.toString()).apply();}
    void privateApps(){
        ScrollView sv=new ScrollView(this);
        LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(45,80,45,50);sv.addView(l);
        sv.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xFF1A1A2E,0xFF0F2027}));
        TextView t=new TextView(this);t.setText("🔒 Private apps");t.setTextSize(30);
        t.setTypeface(null,Typeface.BOLD);t.setTextColor(Color.WHITE);l.addView(t);
        TextView sub=new TextView(this);
        sub.setText("Open opens the app now. Home decides if it shows on the home screen.");
        sub.setTextColor(0xFFB8C4D8);sub.setTextSize(15);sub.setPadding(0,12,0,35);l.addView(sub);
        for(ResolveInfo r:apps){
            LinearLayout card=new LinearLayout(this);card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(30,22,30,22);
            GradientDrawable cg=new GradientDrawable();cg.setColor(0x22FFFFFF);cg.setCornerRadius(35);
            card.setBackground(cg);
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.setMargins(0,0,0,18);
            ImageView im=new ImageView(this);im.setImageDrawable(r.loadIcon(getPackageManager()));
            im.setLayoutParams(new LinearLayout.LayoutParams(110,110));card.addView(im);
            TextView name=new TextView(this);name.setText(r.loadLabel(getPackageManager()));
            name.setTextColor(Color.WHITE);name.setTextSize(17);name.setPadding(28,0,10,0);
            card.addView(name,new LinearLayout.LayoutParams(0,-2,1));
            Button open=new Button(this);open.setText("Open");open.setAllCaps(false);open.setTextColor(Color.WHITE);
            GradientDrawable og=new GradientDrawable();og.setColor(0xFF1565D8);og.setCornerRadius(40);
            open.setBackground(og);
            open.setOnClickListener(v->{Intent in=getPackageManager()
                .getLaunchIntentForPackage(r.activityInfo.packageName);
                if(in!=null)startActivity(in);});
            card.addView(open);
            LinearLayout homeCol=new LinearLayout(this);homeCol.setOrientation(1);homeCol.setGravity(Gravity.CENTER);
            homeCol.setPadding(25,0,0,0);
            TextView hl=new TextView(this);hl.setText("Home");hl.setTextColor(0xFFB8C4D8);hl.setTextSize(12);
            homeCol.addView(hl);
            Switch sw=new Switch(this);sw.setChecked(!priv().contains(r.activityInfo.packageName));
            sw.setOnCheckedChangeListener((v,c)->{java.util.Set<String> set=priv();
                if(c)set.remove(r.activityInfo.packageName);else set.add(r.activityInfo.packageName);
                savePriv(set);});
            homeCol.addView(sw);card.addView(homeCol);
            l.addView(card,cp);
        }
        Button back=new Button(this);back.setText("←  Back");back.setAllCaps(false);back.setTextColor(Color.WHITE);
        GradientDrawable bg2=new GradientDrawable();bg2.setColor(0x33FFFFFF);bg2.setCornerRadius(40);
        back.setBackground(bg2);back.setOnClickListener(v->recreate());l.addView(back);
        setContentView(sv);}
    java.util.Set<String> locked(){return new java.util.HashSet<>(Arrays.asList(p.getString("locked","").split(",")));}
    void openApp(ResolveInfo r){
        Intent in=getPackageManager().getLaunchIntentForPackage(r.activityInfo.packageName);
        if(in==null)return;String pin=p.getString("pin","");
        if(locked().contains(r.activityInfo.packageName)&&!pin.isEmpty())denied(in,pin);
        else startActivity(in);}
    void denied(Intent in,String pin){
        getWindow().setSoftInputMode(0x10);
        ScrollView sv=new ScrollView(this);
        LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setGravity(Gravity.CENTER_HORIZONTAL);
        l.setPadding(70,90,70,60);sv.addView(l);
        sv.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xFFDCEBFA,0xFFFFFFFF,0xFFCFE3F7}));
        TextView lock=new TextView(this);lock.setText("🔒🚫");lock.setTextSize(70);lock.setGravity(Gravity.CENTER);l.addView(lock);
        TextView t=new TextView(this);t.setText("Access Denied");t.setTextSize(34);t.setTypeface(null,Typeface.BOLD);
        t.setTextColor(0xFF0A1931);t.setGravity(Gravity.CENTER);l.addView(t);
        TextView sub=new TextView(this);sub.setText("You do not have permission to access this app or setting.");
        sub.setTextSize(16);sub.setTextColor(0xFF334155);sub.setGravity(Gravity.CENTER);sub.setPadding(0,18,0,40);l.addView(sub);
        EditText e=new EditText(this);e.setHint("Write your request…");e.setInputType(0x00000001|0x00020000);
        e.setVisibility(View.GONE);e.setBackgroundColor(0xFFFFFFFF);e.setPadding(35,30,35,30);
        l.addView(e,new LinearLayout.LayoutParams(-1,-2));
        Button send=new Button(this);send.setText("Send");send.setAllCaps(false);send.setVisibility(View.GONE);
        send.setTextColor(Color.WHITE);GradientDrawable sg=new GradientDrawable();sg.setColor(0xFF1565D8);
        sg.setCornerRadius(35);send.setBackground(sg);
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.setMargins(0,25,0,0);l.addView(send,sp);
        TextView reviewed=new TextView(this);reviewed.setText("✓  Your request will be reviewed.");
        reviewed.setTextSize(16);reviewed.setTextColor(0xFF1565D8);reviewed.setGravity(Gravity.CENTER);
        reviewed.setPadding(0,30,0,0);reviewed.setVisibility(View.GONE);l.addView(reviewed);
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER);row.setPadding(0,35,0,0);
        Button req=new Button(this);req.setText("➤  Request Access");req.setAllCaps(false);req.setTextColor(Color.WHITE);
        GradientDrawable rg=new GradientDrawable();rg.setColor(0xFF1565D8);rg.setCornerRadius(35);req.setBackground(rg);
        Button back=new Button(this);back.setText("←  Go Back");back.setAllCaps(false);back.setTextColor(0xFF0A1931);
        GradientDrawable bg2=new GradientDrawable();bg2.setColor(0xFFFFFFFF);bg2.setCornerRadius(35);
        bg2.setStroke(2,0xFFB6C6D9);back.setBackground(bg2);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);lp.setMargins(12,0,12,0);
        row.addView(req,lp);row.addView(back,lp);l.addView(row);
        req.setOnClickListener(v->{e.setVisibility(View.VISIBLE);send.setVisibility(View.VISIBLE);
            e.setFocusableInTouchMode(true);e.requestFocus();
            e.postDelayed(()->((android.view.inputmethod.InputMethodManager)
                getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(e,1),150);});
        send.setOnClickListener(v->{
            if(e.getText().toString().trim().equals(pin)){startActivity(in);recreate();}
            else{e.setText("");reviewed.setVisibility(View.VISIBLE);
                ((android.view.inputmethod.InputMethodManager)
                 getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(e.getWindowToken(),0);}});
        back.setOnClickListener(v->recreate());setContentView(sv);}
    void setPin(){EditText e=new EditText(this);e.setInputType(0x00000001|0x00000080);
        e.setHint("New password (any length)");
        new AlertDialog.Builder(this).setTitle("Set Password").setView(e)
         .setPositiveButton("Save",(d,w)->{String v=e.getText().toString();
            if(v.length()>=1){p.edit().putString("pin",v).apply();Toast.makeText(this,"Password saved",0).show();}
            else Toast.makeText(this,"Empty",0).show();}).setNegativeButton("Cancel",null).show();}
    void chooseLocked(){String[] labels=new String[apps.size()];boolean[] checked=new boolean[apps.size()];
        java.util.Set<String> cur=locked();
        for(int i=0;i<apps.size();i++){labels[i]=apps.get(i).loadLabel(getPackageManager()).toString();
            checked[i]=cur.contains(apps.get(i).activityInfo.packageName);}
        new AlertDialog.Builder(this).setTitle("Locked apps").setMultiChoiceItems(labels,checked,(d,w,c)->checked[w]=c)
         .setPositiveButton("Save",(d,w)->{StringBuilder sb=new StringBuilder();
            for(int i=0;i<apps.size();i++)if(checked[i])sb.append(apps.get(i).activityInfo.packageName).append(",");
            p.edit().putString("locked",sb.toString()).apply();Toast.makeText(this,"Saved",0).show();})
         .setNegativeButton("Cancel",null).show();}

    double calcA=0;String calcOp="";boolean calcNew=true;
    void calc(){
        LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(45,90,45,45);
        l.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xFF1A1A2E,0xFF0F2027}));
        TextView hist=new TextView(this);hist.setTextColor(0xFF8FA3BF);hist.setTextSize(20);
        hist.setGravity(Gravity.END);l.addView(hist);
        TextView disp=new TextView(this);disp.setText("0");disp.setTextColor(Color.WHITE);
        disp.setTextSize(64);disp.setTypeface(null,Typeface.BOLD);disp.setGravity(Gravity.END);
        disp.setPadding(0,10,0,50);disp.setSingleLine(true);l.addView(disp);
        String[][] rows={{"C","⌫","%","÷"},{"7","8","9","×"},{"4","5","6","−"},{"1","2","3","+"},{"±","0",".","="}};
        for(String[] row:rows){LinearLayout r=new LinearLayout(this);
            for(String k:row){Button b=new Button(this);b.setText(k);b.setAllCaps(false);b.setTextSize(26);
                boolean op="÷×−+=".contains(k),fn="C⌫%±".contains(k);
                b.setTextColor(fn?0xFF0A1931:Color.WHITE);
                GradientDrawable g=new GradientDrawable();g.setCornerRadius(60);
                g.setColor(k.equals("=")?0xFF1565D8:op?0xFF2B3A55:fn?0xFFB8C4D8:0x22FFFFFF);
                b.setBackground(g);
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,190,1);lp.setMargins(9,9,9,9);
                b.setOnClickListener(v->calcKey(k,disp,hist));r.addView(b,lp);}
            l.addView(r);}
        Button back=new Button(this);back.setText("←  Back");back.setAllCaps(false);back.setTextColor(Color.WHITE);
        GradientDrawable bg2=new GradientDrawable();bg2.setColor(0x22FFFFFF);bg2.setCornerRadius(40);
        back.setBackground(bg2);back.setOnClickListener(v->recreate());
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2);bp.setMargins(9,30,9,0);
        l.addView(back,bp);setContentView(l);}
    String fmt(double d){if(d==Math.floor(d)&&Math.abs(d)<1e15)return String.valueOf((long)d);
        return String.valueOf(Math.round(d*1e10)/1e10);}
    double eval(double a,String op,double b){
        switch(op){case "+":return a+b;case "−":return a-b;case "×":return a*b;
            case "÷":return b==0?0:a/b;default:return b;}}
    void calcKey(String k,TextView disp,TextView hist){
        String cur=disp.getText().toString();
        if(k.matches("[0-9]")){disp.setText(calcNew||cur.equals("0")?k:cur+k);calcNew=false;}
        else if(k.equals(".")){if(calcNew){disp.setText("0.");calcNew=false;}
            else if(!cur.contains("."))disp.setText(cur+".");}
        else if(k.equals("C")){disp.setText("0");hist.setText("");calcA=0;calcOp="";calcNew=true;}
        else if(k.equals("⌫")){disp.setText(cur.length()>1?cur.substring(0,cur.length()-1):"0");}
        else if(k.equals("±")){disp.setText(cur.startsWith("-")?cur.substring(1):"-"+cur);}
        else if(k.equals("%")){disp.setText(fmt(Double.parseDouble(cur)/100));}
        else if(k.equals("=")){
            if(!cur.isEmpty()&&cur.equals(p.getString("pin",""))){privateApps();return;}
            double b=Double.parseDouble(cur);
            double res=calcOp.isEmpty()?b:eval(calcA,calcOp,b);
            hist.setText(fmt(calcA)+" "+calcOp+" "+fmt(b)+" =");
            disp.setText(fmt(res));calcOp="";calcNew=true;}
        else{double b=Double.parseDouble(cur);
            if(!calcOp.isEmpty()&&!calcNew){calcA=eval(calcA,calcOp,b);disp.setText(fmt(calcA));}
            else calcA=b;
            calcOp=k;hist.setText(fmt(calcA)+" "+k);calcNew=true;}}
    void pick(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(i,7);}
    protected void onActivityResult(int req,int res,Intent d){super.onActivityResult(req,res,d);
        if(req==7&&res==RESULT_OK&&d!=null){Uri u=d.getData();
            try{getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception e){}
            p.edit().putString("wall",u.toString()).apply();recreate();}}
    void settings(){
        LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(50,30,50,10);
        ScrollView sv=new ScrollView(this);sv.addView(l);
        l.addView(label("Wallpaper color"));
        for(int i=0;i<presets.length;i++){final int c=presets[i];Button b=new Button(this);b.setText(names[i]);
            b.setOnClickListener(v->{p.edit().remove("wall").putInt("color",c).apply();recreate();});l.addView(b);}
        Button gal=new Button(this);gal.setText("Choose from gallery…");gal.setOnClickListener(v->pick());l.addView(gal);
        l.addView(label("Dim wallpaper"));l.addView(seek(180,p.getInt("dim",70),"dim"));
        l.addView(label("Icon size"));l.addView(seek(220,p.getInt("icon",150)-80,"iconOff"));
        l.addView(label("Columns (3-5)"));l.addView(seek(2,p.getInt("cols",4)-3,"colsOff"));
        CheckBox lab=new CheckBox(this);lab.setText("Show app names");lab.setChecked(p.getBoolean("labels",true));
        lab.setOnCheckedChangeListener((v,c)->p.edit().putBoolean("labels",c).apply());l.addView(lab);
        CheckBox dk=new CheckBox(this);dk.setText("Dark text");dk.setChecked(p.getBoolean("darkText",false));
        dk.setOnCheckedChangeListener((v,c)->p.edit().putBoolean("darkText",c).apply());l.addView(dk);
        l.addView(label("App lock"));
        Button pinB=new Button(this);pinB.setText(p.getString("pin","").isEmpty()?"Set Password":"Change Password");
        pinB.setOnClickListener(v->setPin());l.addView(pinB);
        Button lockB=new Button(this);lockB.setText("Choose locked apps…");
        lockB.setOnClickListener(v->chooseLocked());l.addView(lockB);
        Button privB=new Button(this);privB.setText("Private apps…");
        privB.setOnClickListener(v->privateApps());l.addView(privB);
        Button sys=new Button(this);sys.setText("Android Settings");
        sys.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_SETTINGS)));l.addView(sys);
        new AlertDialog.Builder(this).setTitle("Launcher Settings").setView(sv)
            .setPositiveButton("Done",(d,w)->recreate()).show();
    }
    TextView label(String t){TextView v=new TextView(this);v.setText(t);v.setPadding(0,30,0,5);v.setTextSize(16);return v;}
    SeekBar seek(int max,int val,String key){SeekBar s=new SeekBar(this);s.setMax(max);s.setProgress(val);
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar b,int pr,boolean f){
                if(key.equals("dim"))p.edit().putInt("dim",pr).apply();
                if(key.equals("iconOff"))p.edit().putInt("icon",pr+80).apply();
                if(key.equals("colsOff"))p.edit().putInt("cols",pr+3).apply();}
            public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});return s;}
    protected void onResume(){super.onResume();if(clock!=null)clock.setText(new SimpleDateFormat("h:mm",Locale.US).format(new Date()));}
}