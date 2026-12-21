package com.buddyapps.downloaderplus;

import android.app.*;
import android.content.*;
import android.net.*;
import android.os.*;
import android.provider.MediaStore;
import android.system.Os;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import java.util.regex.*;

public class Jobs extends Service {
    static volatile String status="";
    static volatile boolean busy, cancelled, paused;
    static volatile java.lang.Process process;
    static boolean cs(){return Locale.getDefault().getLanguage().equals("cs");}
    static String tr(String cz,String en){return cs()?cz:en;}
    static SharedPreferences prefs(Context c){return c.getSharedPreferences("queue",0);}
    static void cancel(){
        cancelled=true;
        java.lang.Process p=process;
        if(p!=null) p.destroyForcibly();
    }
    static void pause() throws Exception {
        java.lang.Process p=process;
        if(p==null || !p.isAlive()) throw new IOException();
        Matcher m=Pattern.compile("pid[= :]+([0-9]+)",Pattern.CASE_INSENSITIVE).matcher(p.toString());
        if(!m.find()) throw new IOException();
        Os.kill(Integer.parseInt(m.group(1)),paused?18:19);
        paused=!paused;
    }
    public IBinder onBind(Intent intent){return null;}
    long updateTime;
    void report(String s){
        status=s;
        long now=SystemClock.elapsedRealtime();
        if(now-updateTime<700 && updateTime!=0) return;
        updateTime=now;
        PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE);
        startForeground(1,new Notification.Builder(this,"files").setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle("Downloader Plus Dev").setContentText(s).setOnlyAlertOnce(true).setContentIntent(open).build());
    }
    public int onStartCommand(Intent intent,int flags,int id){
        if(busy)return START_NOT_STICKY;
        busy=true; cancelled=false;
        getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("files","Downloader Plus",2));
        report(tr("Příprava…","Preparing…"));
        new Thread(()->{
            try{runQueue();}
            catch(Exception e){status=tr("Chyba: ","Error: ")+e.getMessage();}
            finally{
                if(cancelled) status=tr("Zrušeno","Cancelled");
                process=null;paused=false;
                new Handler(Looper.getMainLooper()).post(()->{stopForeground(true);stopSelf();busy=false;});
            }
        }).start();
        return START_NOT_STICKY;
    }
    static void copy(InputStream in,OutputStream out)throws IOException{
        byte[] buffer=new byte[65536];
        int n;
        while((n=in.read(buffer))!=-1){
            if(cancelled)throw new InterruptedIOException();
            out.write(buffer,0,n);
        }
    }
    File nativeDir,home;
    void prepare()throws Exception{
        nativeDir=new File(getApplicationInfo().nativeLibraryDir);
        home=new File(getFilesDir(),"runtime19");
        File done=new File(home,"ready");
        if(done.exists())return;
        home.mkdirs();
        for(String part:new String[]{"python","ffmpeg"}){
            File root=new File(home,part);
            Set<String> links=new HashSet<>();
            try(BufferedReader list=new BufferedReader(new InputStreamReader(getAssets().open("lib"+part+".zip.so.links")))){
                String name;
                while((name=list.readLine())!=null)links.add(name);
            }
            try(ZipInputStream zip=new ZipInputStream(new BufferedInputStream(new FileInputStream(new File(nativeDir,"lib"+part+".zip.so"))))){
                ZipEntry entry;
                while((entry=zip.getNextEntry())!=null){
                    if(entry.isDirectory())continue;
                    File dst=new File(root,entry.getName());
                    if(!dst.getCanonicalPath().startsWith(root.getCanonicalPath()+"/"))throw new IOException();
                    dst.getParentFile().mkdirs();
                    if(links.contains(entry.getName())){
                        ByteArrayOutputStream data=new ByteArrayOutputStream();
                        copy(zip,data);
                        String relative=data.toString("UTF-8");
                        if(!new File(dst.getParentFile(),relative).getCanonicalPath().startsWith(root.getCanonicalPath()+"/"))throw new IOException(relative);
                        try{Os.symlink(relative,dst.toString());}
                        catch(android.system.ErrnoException e){if(e.errno!=android.system.OsConstants.EEXIST)throw e;}
                        continue;
                    }
                    try(OutputStream out=new FileOutputStream(dst)){copy(zip,out);}
                }
            }
        }
        try(InputStream in=getAssets().open("ytdlp");OutputStream out=new FileOutputStream(new File(home,"yt"))){copy(in,out);}
        File bin=new File(home,"bin");
        bin.mkdirs();
        for(String cmd:new String[]{"ffmpeg","ffprobe","qjs"}){
            File target=new File(bin,cmd);
            if(!target.exists()) Os.symlink(new File(nativeDir,"lib"+cmd+".so").toString(),target.toString());
        }
        done.createNewFile();
    }
    boolean connected(boolean wifi){
        ConnectivityManager manager=getSystemService(ConnectivityManager.class);
        NetworkCapabilities cap=manager.getNetworkCapabilities(manager.getActiveNetwork());
        return cap!=null && cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            (!wifi || cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI));
    }
    void runQueue()throws Exception{
        SharedPreferences p=prefs(this);
        String[] links=p.getString("links","").split("\n");
        boolean audio=p.getBoolean("audio",false),wifi=p.getBoolean("wifi",false);
        int height=p.getInt("height",0),rate=p.getInt("rate",192);
        String folder=p.getString("folder","");
        prepare();
        for(int i=0;i<links.length && !cancelled;i++){
            String url=links[i];
            String key="saved:"+folder+"|"+url+"|"+(audio?"mp3"+rate:"video"+height);
            String prior=p.getString(key,null);
            if(prior!=null){
                try(ParcelFileDescriptor fd=getContentResolver().openFileDescriptor(Uri.parse(prior),"r")){
                    if(fd!=null){status=tr("Již staženo","Already downloaded");continue;}
                }catch(IOException|SecurityException ignored){}
            }
            File work=new File(getCacheDir(),UUID.randomUUID().toString());
            work.mkdirs();
            for(int attempt=0;attempt<4;attempt++){
                if(cancelled)return;
                if(!connected(wifi)){
                    report(wifi?tr("Čekám na Wi-Fi","Waiting for Wi-Fi"):tr("Čekám na síť","Waiting for network"));
                    for(int t=0;t<120 && !cancelled && !connected(wifi);t++)Thread.sleep(1000);
                    if(!connected(wifi)||cancelled)return;
                }
                report((i+1)+"/"+links.length+" · "+tr("Připojuji…","Connecting…"));
                String limit=height==0?"":"[height<="+height+"]";
                List<String> args=new ArrayList<>(Arrays.asList(nativeDir+"/libpython.so",home+"/yt","--no-playlist","--newline","--no-colors","--socket-timeout","15","--ffmpeg-location",home+"/bin","-o",work+"/%(title).120B.%(ext)s","-f",audio?"bestaudio/best":"bv*"+limit+"+ba/b"+limit));
                if(audio) Collections.addAll(args,"-x","--audio-format","mp3","--audio-quality",rate+"K");
                Collections.addAll(args,"--",url);
                ProcessBuilder builder=new ProcessBuilder(args).directory(work).redirectErrorStream(true);
                Map<String,String> env=builder.environment();
                env.put("LD_LIBRARY_PATH",home+"/python/usr/lib:"+home+"/ffmpeg/usr/lib:"+nativeDir);
                env.put("PYTHONHOME",home+"/python/usr");
                env.put("SSL_CERT_FILE",home+"/python/usr/etc/tls/cert.pem");
                env.put("PATH",home+"/bin:"+env.get("PATH"));
                env.put("HOME",getFilesDir().toString());
                env.put("TMPDIR",work.toString());
                process=builder.start();
                if(cancelled)process.destroyForcibly();
                String last="";
                try(BufferedReader reader=new BufferedReader(new InputStreamReader(process.getInputStream()))){
                    String line;
                    while((line=reader.readLine())!=null){
                        if(line.startsWith("[download]") && line.contains("%")) report(line.substring(10).trim());
                        if(line.startsWith("ERROR")||line.contains("Error:")||line.contains("CANNOT LINK"))last=line;
                        if(cancelled || (wifi&&!connected(true)))process.destroyForcibly();
                    }
                }
                int exit=process.waitFor();
                process=null;
                if(cancelled)return;
                if(exit==0)break;
                if(attempt==3 || (connected(wifi)&& !last.matches("(?i).*(timeout|timed out|network|connection|resolve).*")))
                    throw new IOException(last.isEmpty()?tr("Přenos selhal","Transfer failed")+" ("+exit+")":last);
                Thread.sleep(1500L*(attempt+1));
            }
            File[] files=work.listFiles(f->f.isFile()&&!f.getName().endsWith(".part")&&!f.getName().endsWith(".ytdl"));
            if(files==null || files.length!=1 || files[0].length()==0)throw new IOException(tr("Chybí výstup","Missing output"));
            File file=files[0];
            String name=Rules.rename(file.getName(),links.length==1?p.getString("stem",""):"");
            String mime=URLConnectionType(name,audio);
            ContentResolver resolver=getContentResolver();
            ContentValues values=new ContentValues();
            values.put("_display_name",name);
            values.put("mime_type",mime);
            values.put("is_pending",1);
            Uri dest;
            if(folder.isEmpty())dest=resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,values);
            else{
                Uri tree=Uri.parse(folder);
                dest=android.provider.DocumentsContract.createDocument(resolver,android.provider.DocumentsContract.buildDocumentUriUsingTree(tree,android.provider.DocumentsContract.getTreeDocumentId(tree)),mime,name);
            }
            if(dest==null)throw new IOException(tr("Nelze uložit","Cannot save"));
            try(InputStream in=new FileInputStream(file);OutputStream out=resolver.openOutputStream(dest)){copy(in,out);}
            if(folder.isEmpty()){values.clear();values.put("is_pending",0);resolver.update(dest,values,null,null);}
            p.edit().putString(key,dest.toString()).putString("last",dest.toString()).putString("stem","").apply();
            status=tr("Uloženo: ","Saved: ")+name;
        }
    }
    static String URLConnectionType(String name,boolean audio){
        String mime=java.net.URLConnection.guessContentTypeFromName(name);
        return audio?"audio/mpeg":mime==null?"video/*":mime;
    }
}
