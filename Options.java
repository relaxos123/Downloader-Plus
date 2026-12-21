package plus;
import android.app.*;
import android.content.*;
import android.net.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class Options {
    static volatile String bitrate="192K", stem="";
    static volatile boolean wifi;
    static String active="", retry="";
    static boolean saved, disconnected;
    static int attempts;
    static final Handler ui=new Handler(Looper.getMainLooper());
    static SharedPreferences prefs(Activity a){return Transfer.prefs(a);}
    static String text(Activity a){return ((EditText)Transfer.find(a,"urlInput")).getText().toString().trim();}
    public static String rate(){return bitrate;}
    public static String name(String file){return Rules.rename(file,stem);}
    static Network wireless(Activity a){
        ConnectivityManager cm=a.getSystemService(ConnectivityManager.class);
        Network n=cm.getActiveNetwork();
        NetworkCapabilities cap=cm.getNetworkCapabilities(n);
        return cap!=null && cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) &&
            cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)?n:null;
    }
    static boolean allowed(Activity a){return !wifi || wireless(a)!=null;}
    static void status(Activity a,String msg){((TextView)Transfer.find(a,"statusLabel")).setText(msg);}
    static void install(Activity a){
        bitrate=prefs(a).getString("rate","192K");
        wifi=prefs(a).getBoolean("wifi",false);
        View menu=a.getWindow().getDecorView().findViewWithTag("plusMenu");
        menu.setOnClickListener(v->{
            Transfer.hide(a,v);
            PopupMenu popup=new PopupMenu(a,v);
            Menu m=popup.getMenu();
            String q=prefs(a).getString("queue","");
            m.add(0,1,1,"Fronta odkazů ("+(q.isEmpty()?0:q.split("\n").length)+")").setEnabled(!Transfer.running);
            m.add(0,2,2,"Název příštího souboru").setEnabled(!Transfer.running);
            m.add(0,3,3,"Nastavení").setEnabled(!Transfer.running);
            m.add(0,4,4,"O aplikaci");
            popup.setOnMenuItemClickListener(item->{
                int id=item.getItemId();
                if(id==4){
                    try{a.getClass().getMethod("showAbout",View.class).invoke(a,v);}
                    catch(Exception e){status(a,"Downloader Plus 1.1");}
                }else if(id==3) settings(a);
                else editor(a,id==1);
                return true;
            });
            popup.show();
        });
        ConnectivityManager cm=a.getSystemService(ConnectivityManager.class);
        ConnectivityManager.NetworkCallback listener=new ConnectivityManager.NetworkCallback(){
            public void onLost(Network n){
                ui.post(()->{
                    if(!Transfer.running) return;
                    disconnected=true;
                    if(wifi && Transfer.worker!=null) Transfer.worker.destroyForcibly();
                });
            }
            public void onCapabilitiesChanged(Network n,NetworkCapabilities caps){
                if(caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED))
                    ui.postDelayed(()->resume(a),1500);
            }
        };
        cm.registerDefaultNetworkCallback(listener);
        menu.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
            public void onViewAttachedToWindow(View v){}
            public void onViewDetachedFromWindow(View v){cm.unregisterNetworkCallback(listener);}
        });
    }
    static void settings(Activity a){
        LinearLayout form=new LinearLayout(a);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(48,24,48,12);
        CheckBox only=new CheckBox(a);
        only.setText("Stahovat pouze přes Wi-Fi");
        only.setChecked(wifi);
        form.addView(only);
        TextView title=new TextView(a);
        title.setText("Kvalita MP3");
        form.addView(title);
        RadioGroup rates=new RadioGroup(a);
        for(int value:new int[]{128,192,320}){
            RadioButton b=new RadioButton(a);
            b.setId(value);
            b.setText(value+" kb/s");
            rates.addView(b);
            if(bitrate.equals(value+"K")) rates.check(value);
        }
        form.addView(rates);
        new AlertDialog.Builder(a).setTitle("Nastavení").setView(form).setNegativeButton("Zpět",null)
            .setPositiveButton("Uložit",(d,i)->{
                bitrate=rates.getCheckedRadioButtonId()+"K";
                wifi=only.isChecked();
                prefs(a).edit().putString("rate",bitrate).putBoolean("wifi",wifi).apply();
                resume(a);
            }).show();
    }
    static void editor(Activity a,boolean queue){
        EditText field=new EditText(a);
        field.setSingleLine(!queue);
        field.setMaxLines(queue?7:1);
        field.setHint(queue?"Jeden odkaz na řádek":"Prázdné pole ponechá původní název");
        field.setText(queue?prefs(a).getString("queue",""):stem);
        AlertDialog dialog=new AlertDialog.Builder(a).setTitle(queue?"Fronta odkazů":"Název bez přípony")
            .setView(field).setNegativeButton("Zpět",null).setPositiveButton(queue?"Spustit":"Uložit",null).create();
        dialog.show();
        dialog.getButton(-1).setOnClickListener(v->{
            if(queue){
                try{
                    String list=Rules.queue(field.getText().toString());
                    prefs(a).edit().putString("queue",list).apply();
                    retry="";
                    if(!list.isEmpty()) next(a);
                }catch(IllegalArgumentException ex){field.setError("Zkontrolujte adresy http nebo https.");return;}
            }else stem=field.getText().toString().trim();
            dialog.dismiss();
        });
    }
    static void next(Activity a){
        String list=prefs(a).getString("queue","");
        if(list.isEmpty() || a.isDestroyed() || Transfer.running) return;
        String link=list.split("\n",2)[0];
        ((EditText)Transfer.find(a,"urlInput")).setText(link);
        Transfer.find(a,"downloadBtn").performClick();
    }
    static boolean before(Activity a,String link){
        if(!allowed(a)){
            retry=link;
            status(a,"Čekám na Wi-Fi. Změnou odkazu čekání zrušíte.");
            return false;
        }
        retry="";
        return true;
    }
    static void begin(Activity a,String link){
        if(!active.equals(link)) attempts=0;
        active=link;
        saved=false;
        disconnected=false;
    }
    static void resume(Activity a){
        if(a.isDestroyed() || Transfer.running || retry.isEmpty() || !allowed(a)) return;
        if(!text(a).equals(retry)){retry="";return;}
        if(!Transfer.find(a,"downloadBtn").isEnabled()) return;
        retry="";
        Transfer.find(a,"downloadBtn").performClick();
    }
    static void finish(Activity a){
        if(Transfer.cancelled || a.isDestroyed()) return;
        if(saved){
            stem="";
            attempts=0;
            String[] list=prefs(a).getString("queue","").split("\n",2);
            if(list[0].equals(active)){
                prefs(a).edit().putString("queue",list.length>1?list[1]:"").apply();
                if(list.length>1) ui.postDelayed(()->next(a),600);
            }
        }else if(disconnected && attempts<3){
            attempts++;
            retry=active;
            status(a,"Výpadek připojení. Čekám na síť…");
            ui.postDelayed(()->resume(a),2500);
        }
    }
}
