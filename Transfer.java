package plus;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.text.*;
import java.util.concurrent.*;
import java.util.regex.*;
import java.lang.ref.WeakReference;
import java.io.*;
import java.net.*;
import java.util.Locale;

public class Transfer extends Service {
    static final Handler ui = new Handler(Looper.getMainLooper());
    static final ExecutorService previews = Executors.newSingleThreadExecutor(r->new Thread(r,"plus-preview"));
    static final String[] choices = {"Automaticky", "720p", "1080p", "4K"};
    static final int[] heights = {0,720,1080,2160};
    static final String channel = "transfers";
    static volatile int quality;
    static volatile boolean running, cancelled, paused;
    static volatile java.lang.Process worker;
    static volatile String detail = "";
    static volatile long lastUpdate;
    static WeakReference<Activity> screen = new WeakReference<>(null);
    static String key, approved;
    static Transfer service;
    static final Pattern speed = Pattern.compile("([0-9.,]+%) .*? at +([^ ]+) +ETA +([0-9:]+)");
    static final Pattern pid = Pattern.compile("pid[= :]+([0-9]+)", Pattern.CASE_INSENSITIVE);

    static <T extends View> T find(Activity a, String name) {
        return a.findViewById(a.getResources().getIdentifier(name,"id",a.getPackageName()));
    }
    static SharedPreferences prefs(Activity a) {
        return a.getSharedPreferences("plus",0);
    }
    static void hide(Activity a, View v) {
        a.getSystemService(InputMethodManager.class).hideSoftInputFromWindow(v.getWindowToken(),0);
    }
    static TextView label(Activity a, String tag) {
        TextView t = new TextView(a);
        t.setTag(tag);
        t.setTextColor(0xffc7cede);
        t.setTextSize(14);
        t.setPadding(8,12,8,12);
        t.setVisibility(View.GONE);
        return t;
    }
    static void videoLabel(Activity a) {
        TextView video=find(a,"qualBest");
        video.setText(quality==0 ? "Video ▾" : "Video · "+choices[quality]+" ▾");
        video.setTextSize(13);
    }
    public static void menu(Activity a,String type,View v) {
        if(running || !"best".equals(type)) return;
        hide(a,v);
        PopupMenu popup=new PopupMenu(a,v);
        for(int i=0;i<choices.length;i++) popup.getMenu().add(1,i,i,choices[i]);
        popup.getMenu().setGroupCheckable(1,true,true);
        popup.getMenu().getItem(quality).setChecked(true);
        popup.setOnMenuItemClickListener(item->{
            quality=item.getItemId();
            prefs(a).edit().putInt("quality",quality).apply();
            videoLabel(a);
            return true;
        });
        popup.show();
    }
    public static String format() {
        if(quality==0) return "bv*+ba/b";
        String limit="[height<="+heights[quality]+"]";
        return "bv*"+limit+"+ba/b"+limit;
    }
    public static void install(Activity a) {
        screen=new WeakReference<>(a);
        quality=prefs(a).getInt("quality",0);
        videoLabel(a);
        EditText url=find(a,"urlInput");
        LinearLayout card=(LinearLayout)url.getParent();
        Options.install(a);
        Button start=find(a,"downloadBtn");
        TextView stats=label(a,"stats");
        stats.setOnClickListener(v->{
            if(needsPermission(a)) a.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},101);
        });
        card.addView(stats,card.indexOfChild(start)+1);
        LinearLayout controls=new LinearLayout(a);
        controls.setTag("controls");
        controls.setVisibility(View.GONE);
        for(String name:new String[]{"Pozastavit","Zrušit"}) {
            Button button=new Button(a);
            button.setText(name);
            button.setAllCaps(false);
            controls.addView(button,new LinearLayout.LayoutParams(0,-2,1));
        }
        card.addView(controls,card.indexOfChild(stats)+1);
        Button pause=(Button)controls.getChildAt(0);
        pause.setOnClickListener(v->{
            java.lang.Process p=worker;
            if(p==null || !p.isAlive()) return;
            Matcher m=pid.matcher(p.toString());
            if(!m.find()) { stats.setText("Proces nelze pozastavit."); return; }
            try {
                android.system.Os.kill(Integer.parseInt(m.group(1)),paused?18:19);
                paused=!paused;
                pause.setText(paused?"Pokračovat":"Pozastavit");
                refresh();
            } catch(Exception e) { stats.setText("Proces nelze pozastavit."); }
        });
        controls.getChildAt(1).setOnClickListener(v->{
            cancelled=true;
            java.lang.Process p=worker;
            if(p!=null && p.isAlive()) p.destroyForcibly();
            paused=false;
            refresh();
        });
        TextView preview=label(a,"preview");
        preview.setMaxLines(3);
        preview.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(preview,card.indexOfChild(controls)+1);
        url.addTextChangedListener(new TextWatcher(){
            int revision;
            Runnable pending;
            public void beforeTextChanged(CharSequence s,int i,int count,int after){}
            public void onTextChanged(CharSequence s,int i,int before,int count){
                if(count>5) hide(a,url);
            }
            public void afterTextChanged(Editable s){
                int current=++revision;
                if(pending!=null) ui.removeCallbacks(pending);
                preview.setVisibility(View.GONE);
                preview.setCompoundDrawables(null,null,null,null);
                String link=s.toString().trim();
                String host=Uri.parse(link).getHost();
                if(host==null || !host.matches("(?i)(.*[.])?(youtube[.]com|youtu[.]be|instagram[.]com|facebook[.]com|fb[.]watch)") || !link.startsWith("https://")) return;
                pending=()->{
                    if(!Options.allowed(a) || running || current!=revision || a.isDestroyed()) return;
                    if(!start.isEnabled()){ui.postDelayed(pending,800);return;}
                    previews.execute(()->{
                        try {
                            Class<?> engine=Class.forName("com.yausername.youtubedl_android.YoutubeDL");
                            Object info=engine.getMethod("getInfo",String.class).invoke(engine.getMethod("getInstance").invoke(null),link);
                            String title=(String)info.getClass().getMethod("getTitle").invoke(info);
                            int seconds=(Integer)info.getClass().getMethod("getDuration").invoke(info);
                            String thumbnail=(String)info.getClass().getMethod("getThumbnail").invoke(info);
                            long bytes=(Long)info.getClass().getMethod("getFileSize").invoke(info);
                            if(bytes<=0) bytes=(Long)info.getClass().getMethod("getFileSizeApproximate").invoke(info);
                            String size=bytes>0?" · cca "+android.text.format.Formatter.formatFileSize(a,bytes):"";
                            Bitmap image=thumbnail(thumbnail);
                            ui.post(()->{
                                if(current!=revision || a.isDestroyed() || running) return;
                                preview.setText(title+(seconds>0?"\n"+android.text.format.DateUtils.formatElapsedTime(seconds):"")+size);
                                if(image!=null){
                                    android.graphics.drawable.BitmapDrawable icon=new android.graphics.drawable.BitmapDrawable(a.getResources(),image);
                                    int width=(int)(88*a.getResources().getDisplayMetrics().density);
                                    icon.setBounds(0,0,width,width*9/16);
                                    preview.setCompoundDrawablePadding(18);
                                    preview.setCompoundDrawables(icon,null,null,null);
                                }
                                preview.setVisibility(View.VISIBLE);
                            });
                        } catch(Exception ignored) { /* A missing preview must not block downloads. */ }
                    });
                };
                ui.postDelayed(pending,950);
            }
        });
        url.setOnEditorActionListener((v,id,event)->{hide(a,v); return true;});
    }
    static Bitmap thumbnail(String url) {
        if(url==null || !url.startsWith("https://")) return null;
        try {
            URLConnection c=new URL(url).openConnection();
            c.setConnectTimeout(4000);
            c.setReadTimeout(4000);
            BitmapFactory.Options options=new BitmapFactory.Options();
            options.inSampleSize=4;
            try(InputStream input=c.getInputStream()){return BitmapFactory.decodeStream(input,null,options);}
        } catch(Exception e){return null;}
    }
    public static boolean duplicate(Activity a,String link,String type) {
        if(running || !Options.before(a,link)) return true;
        hide(a,find(a,"urlInput"));
        TextView folder=find(a,"savePathLabel");
        key=type+"|"+("audio".equals(type)?("192K".equals(Options.rate())?"0":Options.rate()):quality)+"|"+folder.getText()+"|"+link;
        if(key.equals(approved)){approved=null;return false;}
        String uri=prefs(a).getString(key,null);
        if(uri==null) return false;
        try(android.os.ParcelFileDescriptor fd=a.getContentResolver().openFileDescriptor(Uri.parse(uri),"r")){
            if(fd==null) return false;
        }catch(Exception e){return false;}
        String check=key;
        new AlertDialog.Builder(a).setTitle("Soubor už existuje").setMessage("Tento odkaz jste už v této kvalitě stáhli. Stáhnout znovu?")
            .setNegativeButton("Zpět",null).setPositiveButton("Stáhnout znovu",(d,i)->{
                approved=check; find(a,"downloadBtn").performClick(); approved=null;
            }).show();
        return true;
    }
    public static void saved(Activity a,Uri uri) {
        Options.saved=uri!=null;
        if(uri!=null && key!=null) prefs(a).edit().putString(key,uri.toString()).apply();
    }
    public static void begin(Activity a,String link) {
        Options.begin(a,link);
        declined=false; running=true; cancelled=false; paused=false; worker=null; detail="Připojuji se…";
        screen=new WeakReference<>(a);
        try {a.startForegroundService(new Intent(a,Transfer.class));}
        catch(RuntimeException e){Toast.makeText(a,"Stahování na pozadí není dostupné",0).show();}
        refresh();
    }
    private static volatile boolean declined;
    public static boolean allowFallback(Activity activity, String serviceName, String link) {
        if (!Options.allowed(activity) || !running || cancelled || declined || Looper.myLooper()==Looper.getMainLooper()) return false;
        CountDownLatch answered = new CountDownLatch(1);
        java.util.concurrent.atomic.AtomicBoolean accepted = new java.util.concurrent.atomic.AtomicBoolean();
        AlertDialog[] prompt = new AlertDialog[1];
        ui.post(() -> {
            if (declined || cancelled || !running || activity!=screen.get() ||
                    activity.isFinishing() || activity.isDestroyed() || !activity.hasWindowFocus()) {
                answered.countDown();
                return;
            }
            AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Předat odkaz službě " + serviceName + "?")
                .setMessage("Běžné stažení se nezdařilo. Služba " + serviceName +
                    " obdrží celý odkaz a zkusí vyhledat video. Souhlas platí jen pro tento pokus.\n\n" + link)
                .setPositiveButton("Předat jednou", (d, i) -> accepted.set(true))
                .setNegativeButton("Nepředávat", null)
                .create();
            prompt[0] = dialog;
            dialog.setOnDismissListener(d -> answered.countDown());
            try { dialog.show(); }
            catch (WindowManager.BadTokenException e) { answered.countDown(); }
        });
        try {
            if (answered.await(90, TimeUnit.SECONDS) && accepted.get() && running &&
                    !cancelled && activity==screen.get() && !activity.isDestroyed()) return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        declined = true;
        ui.post(() -> {
            if (prompt[0]!=null && prompt[0].isShowing() && !activity.isDestroyed()) prompt[0].dismiss();
        });
        return false;
    }
    public static void track(java.lang.Process p) {
        if(!running || Thread.currentThread().getName().equals("plus-preview")) return;
        if(Options.wifi && (screen.get()==null || !Options.allowed(screen.get()))){p.destroyForcibly();return;}
        worker=p;
        if(cancelled) p.destroyForcibly();
        ui.post(Transfer::refresh);
    }
    public static void line(String line){
        if(!running || line==null || SystemClock.elapsedRealtime()-lastUpdate<600) return;
        Matcher match=speed.matcher(line);
        if(!match.find()) return;
        lastUpdate=SystemClock.elapsedRealtime();
        detail=match.group(1)+" · "+match.group(2)+" · zbývá "+match.group(3);
        ui.post(Transfer::refresh);
    }
    static boolean needsPermission(Activity a){
        return Build.VERSION.SDK_INT>=33 && a.checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0;
    }
    static void refresh(){
        Activity a=screen.get();
        if(a==null || a.isDestroyed()) return;
        View root=a.getWindow().getDecorView();
        TextView stats=root.findViewWithTag("stats");
        LinearLayout controls=root.findViewWithTag("controls");
        if(stats==null || controls==null) return;
        stats.setVisibility(running?View.VISIBLE:View.GONE);
        boolean alive=worker!=null && worker.isAlive();
        controls.setVisibility(running && alive && !cancelled?View.VISIBLE:View.GONE);
        for(String id:new String[]{"qualBest","qualAudio"}) find(a,id).setEnabled(!running);
        stats.setText((cancelled?"Ruším…":paused?"Pozastaveno":detail)+(needsPermission(a)?"\nKlepnutím povolíte oznámení":""));
        ((Button)controls.getChildAt(0)).setText(paused?"Pokračovat":"Pozastavit");
        if(service!=null && running) service.notifyProgress();
    }
    public static void finish(Activity a){
        running=false;
        ui.post(()->Options.finish(a));
        worker=null;
        a.stopService(new Intent(a,Transfer.class));
        refresh();
        if(cancelled) ui.post(()->{
            if(!running) ((TextView)find(a,"statusLabel")).setText("Stahování zrušeno");
        });
    }
    public IBinder onBind(Intent intent){return null;}
    public void onCreate(){
        super.onCreate();
        service=this;
        getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel(channel,"Stahování",NotificationManager.IMPORTANCE_LOW));
        notifyProgress();
    }
    void notifyProgress(){
        Intent launch=getPackageManager().getLaunchIntentForPackage(getPackageName());
        PendingIntent open=PendingIntent.getActivity(this,0,launch,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        Notification n=new Notification.Builder(this,channel).setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle("Downloader Plus").setContentText(paused?"Pozastaveno":detail)
            .setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true).build();
        startForeground(23,n);
    }
    public void onDestroy(){service=null;super.onDestroy();}
}
