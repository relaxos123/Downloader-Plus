package com.buddyapps.downloaderplus;

import android.app.AlertDialog;
import android.text.Html;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.*;
import static com.buddyapps.downloaderplus.Jobs.tr;

final class Fallback {
    static volatile MainActivity foreground;
    static String request(String link) throws InterruptedException {
        int platform=Rules.platform(link);
        if(platform!=1 && platform!=2)return null;
        String[] providers=platform==2?new String[]{"FDown"}:new String[]{"Snapinsta","SaveIG"};
        for(String provider:providers){
            if(!approve(provider,link) || Jobs.cancelled)return null;
            try{
                String encoded=URLEncoder.encode(link,"UTF-8");
                String result;
                if(provider.equals("FDown"))result=post("https://fdown.net/download.php","URLz="+encoded,"https://fdown.net/");
                else if(provider.equals("Snapinsta"))result=post("https://snapinsta.app/action2.php","url="+encoded+"&action=post&lang=en","https://snapinsta.app/");
                else result=post("https://v3.saveig.app/api/ajaxSearch","q="+encoded+"&t=media&lang=en","https://saveig.app/");
                if(result!=null)return result;
            }catch(IOException ignored){}
        }
        return null;
    }
    static boolean approve(String name,String link)throws InterruptedException{
        MainActivity a=foreground;
        if(a==null || Jobs.cancelled)return false;
        CountDownLatch answered=new CountDownLatch(1);
        AtomicBoolean yes=new AtomicBoolean();
        AlertDialog[] prompt=new AlertDialog[1];
        a.runOnUiThread(()->{
            if(a!=foreground || !a.hasWindowFocus() || a.isDestroyed() || Jobs.cancelled){answered.countDown();return;}
            prompt[0]=new AlertDialog.Builder(a)
                .setTitle(tr("Předat odkaz službě ","Send link to ")+name+"?")
                .setMessage(tr("Běžné stažení se nezdařilo. Služba obdrží celý odkaz pro tento pokus.","Download failed. This service will receive the full link for this attempt.")+"\n\n"+link)
                .setNegativeButton(tr("Nepředávat","Decline"),null)
                .setPositiveButton(tr("Předat jednou","Send once"),(d,i)->yes.set(true))
                .setOnDismissListener(d->answered.countDown()).show();
        });
        if(!answered.await(90,TimeUnit.SECONDS)){
            a.runOnUiThread(()->{if(prompt[0]!=null && !a.isDestroyed())prompt[0].dismiss();});
            return false;
        }
        return yes.get() && foreground==a && !Jobs.cancelled;
    }
    static String post(String endpoint,String data,String referer)throws IOException{
        HttpURLConnection c=(HttpURLConnection)new URL(endpoint).openConnection();
        c.setInstanceFollowRedirects(false);
        c.setDoOutput(true);c.setConnectTimeout(10000);c.setReadTimeout(15000);
        c.setRequestProperty("Content-Type","application/x-www-form-urlencoded");
        c.setRequestProperty("Referer",referer);
        try{
            try(OutputStream out=c.getOutputStream()){out.write(data.getBytes("UTF-8"));}
            if(c.getResponseCode()!=200)return null;
            StringBuilder page=new StringBuilder();
            try(Reader in=new InputStreamReader(c.getInputStream(),"UTF-8")){
                char[] buf=new char[4096];int n;
                while(page.length()<2000000 && (n=in.read(buf))!=-1)page.append(buf,0,n);
            }
            String html=page.toString().replace("\\/","/").replace("\\\"","\"");
            Matcher links=Pattern.compile("(?i)href=['\"](https://[^'\" ]+)").matcher(html);
            while(links.find()){
                String link=Html.fromHtml(links.group(1),0).toString();
                String host=new URL(link).getHost().toLowerCase(java.util.Locale.ROOT);
                if(host.endsWith(".fbcdn.net")||host.endsWith(".cdninstagram.com"))return link;
            }
            return null;
        }finally{c.disconnect();}
    }
}
