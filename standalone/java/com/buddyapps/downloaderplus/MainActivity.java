package com.buddyapps.downloaderplus;

import android.app.*;
import android.content.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import static com.buddyapps.downloaderplus.Jobs.tr;

public class MainActivity extends Activity {
    SharedPreferences prefs;
    LinearLayout root, controls;
    EditText input;
    TextView status,folder;
    Button start,video,audio,pause;
    Handler handler=new Handler(Looper.getMainLooper());
    int dp(int value){return Math.round(value*getResources().getDisplayMetrics().density);}
    LinearLayout row(){
        LinearLayout row=new LinearLayout(this);
        root.addView(row,new LinearLayout.LayoutParams(-1,-2));
        return row;
    }
    void style(Button button,boolean active){
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(active?0xff65e6af:0xff203442);
        bg.setCornerRadius(dp(15));
        button.setBackground(bg);
        button.setTextColor(active?0xff0a2420:0xffeef6ff);
    }
    Button button(LinearLayout row,String label,View.OnClickListener action){
        Button b=new Button(this);
        b.setText(label);b.setAllCaps(false);b.setTextSize(15);
        style(b,false);
        b.setOnClickListener(action);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
        lp.setMargins(dp(4),dp(5),dp(4),dp(5));
        b.setMinHeight(dp(52));row.addView(b,lp);
        return b;
    }
    TextView caption(String label){
        TextView t=new TextView(this);
        t.setText(label);t.setTextSize(16);t.setTextColor(0xffc7dae4);
        t.setPadding(dp(6),dp(12),dp(6),dp(12));root.addView(t);
        return t;
    }
    void hide(){getSystemService(InputMethodManager.class).hideSoftInputFromWindow(input.getWindowToken(),0);}
    void format(){
        boolean mp3=prefs.getBoolean("audio",false);
        int height=prefs.getInt("height",0);
        video.setText("Video · "+(height==0?"Auto":height==2160?"4K":height+"p")+" ▾");
        audio.setText("MP3 · "+prefs.getInt("rate",192)+" kb/s ▾");
        style(video,!mp3);style(audio,mp3);
    }
    void choose(View anchor,boolean mp3){
        hide();
        PopupMenu menu=new PopupMenu(this,anchor);
        int[] values=mp3?new int[]{128,192,320}:new int[]{0,720,1080,2160};
        for(int v:values)menu.getMenu().add(0,v,0,mp3?v+" kb/s":v==0?"Auto":v==2160?"4K":v+"p");
        menu.setOnMenuItemClickListener(item->{
            prefs.edit().putBoolean("audio",mp3).putInt(mp3?"rate":"height",item.getItemId()).apply();
            format();return true;
        });menu.show();
    }
    void menu(View anchor){
        PopupMenu menu=new PopupMenu(this,anchor);
        String[] names={tr("Změnit složku","Choose folder"),tr("Přejmenovat soubor","Rename file"),tr("Pouze Wi-Fi","Wi-Fi only"),tr("Otevřít poslední soubor","Open last file"),tr("O aplikaci","About")};
        for(int i=0;i<names.length;i++)menu.getMenu().add(0,i,i,names[i]).setEnabled(!Jobs.busy||i>=3);
        menu.getMenu().getItem(2).setCheckable(true).setChecked(prefs.getBoolean("wifi",false));
        menu.setOnMenuItemClickListener(item->{
            switch(item.getItemId()){
                case 0:startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE),10);break;
                case 1:
                    EditText stem=new EditText(this);
                    stem.setHint(tr("Jedno video, bez přípony","Single file, no extension"));
                    stem.setText(prefs.getString("stem",""));
                    new AlertDialog.Builder(this).setTitle(names[1]).setView(stem).setPositiveButton("OK",(d,i)->prefs.edit().putString("stem",stem.getText().toString()).apply()).show();break;
                case 2:prefs.edit().putBoolean("wifi",!item.isChecked()).apply();break;
                case 3:
                    try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(prefs.getString("last",""))).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));}
                    catch(Exception e){Toast.makeText(this,tr("Soubor není dostupný","File unavailable"),0).show();}break;
                case 4:new AlertDialog.Builder(this).setTitle(names[4]).setMessage("Downloader Plus Dev\n"+tr("Verze","Version")+" 1.1").setPositiveButton("OK",null).show();
            }
            return true;
        });menu.show();
    }
    protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(result!=RESULT_OK || data==null || data.getData()==null)return;
        Uri uri=data.getData();
        getContentResolver().takePersistableUriPermission(uri,data.getFlags()&3);
        prefs.edit().putString("folder",uri.toString()).apply();
    }
    void download(){
        hide();
        try{
            String links=Rules.queue(input.getText().toString());
            if(links.isEmpty())throw new IllegalArgumentException();
            prefs.edit().putString("links",links).apply();
            startForegroundService(new Intent(this,Jobs.class));
        }catch(IllegalArgumentException ex){input.setError(tr("Vložte platné odkazy HTTP nebo HTTPS","Enter valid HTTP or HTTPS links"));}
    }
    protected void onNewIntent(Intent i){super.onNewIntent(i);if(!Jobs.busy)input.setText(i.getStringExtra(Intent.EXTRA_TEXT));}
    protected void onCreate(Bundle state){
        super.onCreate(state);
        prefs=Jobs.prefs(this);
        ScrollView scroll=new ScrollView(this);
        scroll.setBackgroundColor(0xff0c1923);
        scroll.setOnApplyWindowInsetsListener((v,insets)->{
            v.setPadding(0,insets.getSystemWindowInsetTop(),0,insets.getSystemWindowInsetBottom());return insets;});
        root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14),dp(16),dp(14),dp(24));scroll.addView(root);
        LinearLayout header=row();
        ImageView mark=new ImageView(this);mark.setImageResource(R.drawable.mark);header.addView(mark,dp(54),dp(54));
        TextView title=new TextView(this);title.setText("Downloader Plus");title.setTextSize(22);title.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(title,new LinearLayout.LayoutParams(0,dp(54),3));
        button(header,"•••",this::menu).setContentDescription(tr("Nabídka","Menu"));
        caption(tr("Jeden odkaz na řádek","One link per line"));
        input=new EditText(this);input.setHint("https://…");input.setMaxLines(5);input.setMinLines(2);
        input.setText(getIntent().getStringExtra(Intent.EXTRA_TEXT));
        root.addView(input);
        LinearLayout actions=row();
        button(actions,tr("Vložit","Paste"),v->{
            ClipboardManager clip=getSystemService(ClipboardManager.class);
            if(clip.hasPrimaryClip()){input.setText(clip.getPrimaryClip().getItemAt(0).coerceToText(this));hide();}
        });
        button(actions,tr("Poslední fronta","Last queue"),v->input.setText(prefs.getString("links","")));
        LinearLayout formats=row();
        video=button(formats,"Video",v->choose(v,false));audio=button(formats,"MP3",v->choose(v,true));format();
        start=button(row(),tr("Stáhnout","Download"),v->download());style(start,true);
        controls=row();
        pause=button(controls,"",v->{try{Jobs.pause();}catch(Exception e){Toast.makeText(this,tr("Pozastavení není dostupné","Pause unavailable"),0).show();}});
        button(controls,tr("Zrušit","Cancel"),v->Jobs.cancel());
        status=caption("");status.setTextColor(0xff65e6af);folder=caption("");
        setContentView(scroll);
    }
    Runnable refresh=new Runnable(){public void run(){
        status.setText(Jobs.status.isEmpty()?tr("Připraveno","Ready"):Jobs.status);
        start.setEnabled(!Jobs.busy);video.setEnabled(!Jobs.busy);audio.setEnabled(!Jobs.busy);
        controls.setVisibility(Jobs.busy?View.VISIBLE:View.GONE);
        pause.setText(Jobs.paused?tr("Pokračovat","Resume"):tr("Pozastavit","Pause"));
        folder.setText((prefs.getBoolean("wifi",false)?"Wi-Fi · ":"")+tr("Složka: ","Folder: ")+Uri.parse(prefs.getString("folder","Download")).getLastPathSegment());
        handler.postDelayed(this,500);
    }};
    protected void onResume(){super.onResume();refresh.run();}
    protected void onPause(){handler.removeCallbacks(refresh);super.onPause();}
}
