package com.buddyapps.downloaderplus;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.BitmapDrawable;
import android.net.*;
import android.text.*;
import android.view.View;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import org.json.JSONObject;

final class Preview implements TextWatcher {
    final MainActivity a;
    volatile int generation;
    volatile java.lang.Process process;
    final ExecutorService executor=Executors.newSingleThreadExecutor();
    Runnable pending;
    Preview(MainActivity activity){a=activity;}
    public void beforeTextChanged(CharSequence s,int start,int count,int after){}
    public void onTextChanged(CharSequence s,int start,int before,int count){if(count>5)a.hide();}
    public void afterTextChanged(Editable s){
        stop();
        String link=Rules.first(s.toString());
        int platform=Rules.platform(link);
        a.select(platform<0?0:MainActivity.platforms[platform]);
        if(platform<0 || !link.startsWith("https://"))return;
        int revision=generation;
        pending=()->{
            if(Jobs.busy || revision!=generation || a.isDestroyed())return;
            executor.execute(()->load(link,revision));
        };
        a.handler.postDelayed(pending,950);
    }
    void stop(){
        generation++;
        if(pending!=null)a.handler.removeCallbacks(pending);
        java.lang.Process p=process;
        if(p!=null)p.destroyForcibly();
        a.preview.setVisibility(View.GONE);
        if(a.isFinishing() || a.isDestroyed())executor.shutdownNow();
    }
    void load(String link,int revision){
        ConnectivityManager manager=a.getSystemService(ConnectivityManager.class);
        NetworkCapabilities cap=manager.getNetworkCapabilities(manager.getActiveNetwork());
        if(cap==null || (a.prefs.getBoolean("wifi",false) && !cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)))return;
        File home=new File(a.getFilesDir(),"runtime20261212");
        File nativeDir=new File(a.getApplicationInfo().nativeLibraryDir);
        try{
            Jobs.prepare(a,home,nativeDir);
            if(revision!=generation)return;
            List<String> args=Arrays.asList(nativeDir+"/libpython.so",home+"/yt","--js-runtimes","quickjs:"+nativeDir+"/libqjs.so","--no-playlist","--no-warnings","--socket-timeout","8","--retries","1","--print","%(.{title,duration,thumbnail,filesize,filesize_approx})j","--",link);
            process=Jobs.command(a,home,nativeDir,a.getCacheDir(),args).start();
            if(revision!=generation)return;
            try(BufferedReader reader=new BufferedReader(new InputStreamReader(process.getInputStream()))){
                String line;
                while((line=reader.readLine())!=null){
                    if(!line.startsWith("{"))continue;
                    JSONObject info=new JSONObject(line);
                    int seconds=info.optInt("duration");
                    long bytes=info.optLong("filesize",info.optLong("filesize_approx"));
                    String title=info.optString("title","");
                    String duration=seconds>0?"\n"+android.text.format.DateUtils.formatElapsedTime(seconds):"";
                    String size=bytes>0?" · "+Jobs.tr("cca ","ca. ")+android.text.format.Formatter.formatFileSize(a,bytes):"";
                    Bitmap image=thumbnail(info.optString("thumbnail",""));
                    a.runOnUiThread(()->{
                        if(revision!=generation || a.isDestroyed() || Jobs.busy)return;
                        a.preview.setText(title+duration+size);
                        BitmapDrawable icon=null;
                        if(image!=null){
                            icon=new BitmapDrawable(a.getResources(),image);
                            icon.setBounds(0,0,a.dp(88),a.dp(50));
                        }
                        a.preview.setCompoundDrawablePadding(a.dp(8));
                        a.preview.setCompoundDrawables(icon,null,null,null);
                        a.preview.setVisibility(View.VISIBLE);
                    });
                    break;
                }
            }
        }catch(Exception ignored){ /* Preview availability never blocks a download. */ }
        finally{if(process!=null)process.destroy();process=null;}
    }
    Bitmap thumbnail(String url){
        if(!url.startsWith("https://"))return null;
        try{
            java.net.URLConnection c=new java.net.URL(url).openConnection();
            c.setConnectTimeout(4000);c.setReadTimeout(4000);
            BitmapFactory.Options options=new BitmapFactory.Options();options.inSampleSize=4;
            try(InputStream in=c.getInputStream()){return BitmapFactory.decodeStream(in,null,options);}
        }catch(Exception ignored){return null;}
    }
}
