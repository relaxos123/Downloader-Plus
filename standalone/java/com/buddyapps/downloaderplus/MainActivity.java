package com.buddyapps.downloaderplus;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.text.*;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.*;
import static com.buddyapps.downloaderplus.Jobs.tr;

public class MainActivity extends Activity {
    SharedPreferences prefs;
    LinearLayout card, controls;
    EditText input;
    TextView status, folder, video, audio, preview;
    Button start, pause, play;
    ProgressBar progress;
    Handler handler=new Handler(Looper.getMainLooper());
    Preview previews;
    boolean renaming;
    Dialog renameDialog;
    static final int[] platforms={R.id.btnYoutube,R.id.btnInstagram,R.id.btnFacebook};
    int dp(int value){return Math.round(value*getResources().getDisplayMetrics().density);}
    void hide(){getSystemService(InputMethodManager.class).hideSoftInputFromWindow(input.getWindowToken(),0);}
    void show(String message){Toast.makeText(this,message,Toast.LENGTH_SHORT).show();}
    void style(TextView view,boolean selected){
        GradientDrawable bg=new GradientDrawable();
        bg.setCornerRadius(dp(14));
        if(selected){
            bg.setColors(new int[]{getColor(R.color.accent),getColor(R.color.accent_2)});
            bg.setOrientation(GradientDrawable.Orientation.LEFT_RIGHT);
            view.setTextColor(getColor(R.color.on_accent));
        }else{
            bg.setColor(getColor(R.color.bg_elevated));
            bg.setStroke((int)getResources().getDisplayMetrics().density,getColor(R.color.border));
            view.setTextColor(getColor(R.color.text_secondary));
        }
        view.setBackground(bg);
    }
    static int brighten(int color){
        return Color.rgb(
            Math.min(255,(int)(Color.red(color)+(255-Color.red(color))*.15f)),
            Math.min(255,(int)(Color.green(color)+(255-Color.green(color))*.15f)),
            Math.min(255,(int)(Color.blue(color)+(255-Color.blue(color))*.15f)));
    }
    static int darken(int color){
        return Color.rgb((int)(Color.red(color)*.85f),(int)(Color.green(color)*.85f),(int)(Color.blue(color)*.85f));
    }
    void format(){
        boolean mp3=prefs.getBoolean("audio",false);
        int height=prefs.getInt("height",0);
        int rate=prefs.getInt("rate",192);
        video.setText(height==0?"Video ▾":"Video · "+(height==2160?"4K":height+"p")+" ▾");
        audio.setText("MP3 · "+rate+" kb/s ▾");
        video.setTextSize(13);
        audio.setTextSize(13);
        style(video,!mp3);style(audio,mp3);
    }
    void select(int selected){
        int[] colors={0xffff2d55,0xfff97316,0xff2d7ff9};
        int tint=getColor(R.color.accent);
        for(int i=0;i<platforms.length;i++){
            LinearLayout tile=findViewById(platforms[i]);
            if(platforms[i]==selected){
                tint=colors[i];
                GradientDrawable bg=new GradientDrawable();
                bg.setCornerRadius(dp(18));
                bg.setColors(new int[]{brighten(tint),tint,darken(tint)});
                bg.setOrientation(GradientDrawable.Orientation.TL_BR);
                tile.setBackground(bg);
            }else tile.setBackgroundResource(R.drawable.platform_card_bg);
        }
        progress.setProgressTintList(android.content.res.ColorStateList.valueOf(tint));
    }
    void choose(View anchor){
        hide();
        prefs.edit().putBoolean("audio",false).apply();
        format();
        PopupMenu popup=new PopupMenu(this,anchor);
        for(int value:new int[]{0,720,1080,2160}){
            String label=value==0?tr("Automaticky","Automatic"):value==2160?"4K":value+"p";
            popup.getMenu().add(1,value,0,label);
        }
        popup.getMenu().setGroupCheckable(1,true,true);
        popup.getMenu().findItem(prefs.getInt("height",0)).setChecked(true);
        popup.setOnMenuItemClickListener(item->{
            prefs.edit().putInt("height",item.getItemId()).apply();
            format();return true;
        });popup.show();
    }
    void chooseAudio(View anchor){
        hide();
        prefs.edit().putBoolean("audio",true).apply();
        format();
        PopupMenu popup=new PopupMenu(this,anchor);
        for(int value:new int[]{128,192,320}){
            popup.getMenu().add(2,value,0,value+" kb/s");
        }
        popup.getMenu().setGroupCheckable(2,true,true);
        popup.getMenu().findItem(prefs.getInt("rate",192)).setChecked(true);
        popup.setOnMenuItemClickListener(item->{
            prefs.edit().putInt("rate",item.getItemId()).apply();
            format();return true;
        });popup.show();
    }
    void menu(View anchor){
        hide();
        PopupMenu popup=new PopupMenu(this,anchor);
        String q=prefs.getString("pending","");
        MenuItem wifi=popup.getMenu().add(10,0,0,tr("Stahovat pouze přes Wi-Fi","Download over Wi-Fi only"));
        wifi.setCheckable(true);
        wifi.setChecked(prefs.getBoolean("wifi",false));
        popup.getMenu().add(0,1,1,tr("Fronta odkazů","Link queue")+" ("+(q.isEmpty()?0:q.split("\n").length)+")").setEnabled(!Jobs.busy);
        popup.getMenu().add(0,2,2,tr("O aplikaci","About"));
        popup.setOnMenuItemClickListener(item->{
            switch(item.getItemId()){
                case 0:
                    boolean enabled=!prefs.getBoolean("wifi",false);
                    prefs.edit().putBoolean("wifi",enabled).apply();
                    show(enabled?tr("Stahování jen přes Wi-Fi zapnuto","Wi-Fi only downloads on"):tr("Stahování jen přes Wi-Fi vypnuto","Wi-Fi only downloads off"));
                    break;
                case 1: editor();break;
                case 2: new AlertDialog.Builder(this).setTitle(tr("O aplikaci","About")).setMessage("Downloader Plus\n"+tr("Verze","Version")+" 1.1").setPositiveButton("OK",null).show();
            }
            return true;
        });popup.show();
    }
    void editor(){
        EditText field=new EditText(this);
        field.setMaxLines(7);
        field.setHint(tr("Jeden odkaz na řádek","One link per line"));
        field.setText(prefs.getString("pending",""));
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(tr("Fronta odkazů","Link queue"))
            .setView(field).setNegativeButton(tr("Zpět","Back"),null).setPositiveButton(tr("Spustit","Start"),null).create();
        dialog.show();
        dialog.getButton(-1).setOnClickListener(v->{
            try{
                String list=Rules.queue(field.getText().toString());
                prefs.edit().putString("pending",list).apply();
                if(!list.isEmpty()){input.setText(list.split("\n")[0]);download(list);}
            }catch(IllegalArgumentException ex){field.setError(tr("Zkontrolujte adresy","Check the links"));return;}
            dialog.dismiss();
        });
    }
    void renameNext(){
        if(renaming)return;
        String[] item=Jobs.renames.peek();
        if(item==null)return;
        renaming=true;
        String original=item[1];
        EditText field=new EditText(this);
        int dot=original.lastIndexOf('.');
        String ext=dot>0?original.substring(dot):"";
        Dialog dialog=new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        ScrollView scroll=new ScrollView(this);
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20),dp(22),dp(20),dp(20));
        scroll.addView(box);
        GradientDrawable panel=new GradientDrawable();
        panel.setColor(0xff12121e);
        panel.setStroke(dp(1),0xff2e2e4a);
        panel.setCornerRadius(dp(26));
        dialog.getWindow().setBackgroundDrawable(panel);
        TextView title=new TextView(this);
        title.setText(tr("Přejmenovat soubor","Rename file"));
        title.setTextSize(21);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xffc6f833);
        box.addView(title);
        TextView note=new TextView(this);
        note.setText(tr("Soubor je uložený.","File saved.")+(ext.isEmpty()?"":tr(" Přípona "," The ")+ext+tr(" zůstane zachována."," extension stays the same.")));
        note.setTextSize(14);
        note.setTextColor(0xffc5c5d8);
        note.setPadding(0,dp(6),0,dp(16));
        box.addView(note);
        field.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        field.setMaxLines(3);
        field.setText(dot>0?original.substring(0,dot):original);
        field.setHint(tr("Název souboru","File name"));
        field.setSelectAllOnFocus(true);
        field.setTextSize(16);
        field.setTextColor(Color.WHITE);
        field.setHighlightColor(0x6641cf84);
        field.setBackgroundResource(R.drawable.rounded_input);
        field.setPadding(dp(14),dp(14),dp(14),dp(14));
        box.addView(field);
        LinearLayout row=new LinearLayout(this);
        row.setPadding(0,dp(18),0,0);
        box.addView(row);
        Button keep=new Button(this), save=new Button(this);
        keep.setText(tr("Ponechat","Keep"));
        save.setText(tr("Přejmenovat","Rename"));
        boolean stack=getResources().getConfiguration().screenWidthDp<360 || getResources().getConfiguration().fontScale>1.1f;
        row.setOrientation(stack?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);
        for(Button btn:new Button[]{keep,save}){
            btn.setAllCaps(false);
            btn.setTextSize(14);
            btn.setTypeface(Typeface.DEFAULT_BOLD);
            btn.setBackgroundTintList(null);
            btn.setBackgroundResource(btn==save?R.drawable.rounded_button:R.drawable.rounded_input);
            btn.setTextColor(btn==save?0xff0a1400:0xffeeeeff);
            btn.setPadding(dp(5),dp(10),dp(5),dp(10));
            btn.setMinHeight(dp(48));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(stack?-1:0,-2,stack?0:btn==save?1.25f:1f);
            if(btn==save){if(stack)lp.topMargin=dp(10);else lp.leftMargin=dp(10);}
            row.addView(btn,lp);
        }
        dialog.setContentView(scroll);
        dialog.getWindow().setLayout(Math.min(dp(460),getResources().getDisplayMetrics().widthPixels-dp(36)),-2);
        dialog.setOnCancelListener(d->finishRename(null));
        keep.setOnClickListener(v->dialog.cancel());
        renameDialog=dialog;
        dialog.setOnShowListener(d->{
            save.setOnClickListener(v->{
                String proposed=Rules.rename(original,field.getText().toString());
                if(proposed.equals(original) || renameFile(item[0],proposed)){
                    finishRename(proposed.equals(original)?null:proposed);
                    dialog.dismiss();
                }else field.setError(tr("Soubor se nepodařilo přejmenovat","Could not rename the file"));
            });
            field.requestFocus();
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        });
        dialog.show();
    }
    void finishRename(String newName){
        if(!renaming)return;
        Jobs.renames.poll();
        renaming=false;
        renameDialog=null;
        if(newName!=null){
            if(!Jobs.busy)Jobs.status=tr("Hotovo! ","Done! ")+newName;
            show(tr("Přejmenováno: ","Renamed: ")+newName);
        }
    }
    boolean renameFile(String uriString,String name){
        try{
            Uri uri=Uri.parse(uriString);
            if(prefs.getString("folder","").isEmpty()){
                ContentValues values=new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME,name);
                return getContentResolver().update(uri,values,null,null)>0;
            }
            return DocumentsContract.renameDocument(getContentResolver(),uri,name)!=null;
        }catch(Exception e){return false;}
    }
    void history(){
        String entries=prefs.getString("history",prefs.getString("links",""));
        if(entries.isEmpty()){show(tr("Historie je prázdná","History is empty"));return;}
        String[] links=entries.split("\n");
        new AlertDialog.Builder(this).setTitle(R.string.history).setItems(links,(d,i)->input.setText(links[i])).show();
    }
    void open(boolean file){
        String tree=prefs.getString("folder","");
        Intent intent=new Intent(Intent.ACTION_VIEW);
        if(file)intent.setData(Uri.parse(prefs.getString("last","")));
        else if(tree.isEmpty())intent=new Intent(android.app.DownloadManager.ACTION_VIEW_DOWNLOADS);
        else{
            Uri uri=Uri.parse(tree);
            intent.setDataAndType(DocumentsContract.buildDocumentUriUsingTree(uri,DocumentsContract.getTreeDocumentId(uri)),DocumentsContract.Document.MIME_TYPE_DIR);
        }
        try{startActivity(intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));}
        catch(Exception e){show(tr("Nelze otevřít","Unable to open"));}
    }
    protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(result!=RESULT_OK || data==null || data.getData()==null)return;
        Uri uri=data.getData();
        try{
            getContentResolver().takePersistableUriPermission(uri,data.getFlags()&3);
            prefs.edit().putString("folder",uri.toString()).apply();
        }catch(SecurityException e){show(tr("Chybí přístup ke složce","Folder access denied"));}
    }
    void download(String text){
        hide();
        try{
            String links=Rules.queue(text);
            if(links.isEmpty())throw new IllegalArgumentException();
            String key=Jobs.key(prefs,links);
            String prior=prefs.getString(key,null);
            if(prior!=null){
                try(ParcelFileDescriptor fd=getContentResolver().openFileDescriptor(Uri.parse(prior),"r")){
                    if(fd!=null){
                        new AlertDialog.Builder(this).setTitle(tr("Soubor už existuje","File already exists"))
                          .setMessage(tr("Tento odkaz jste už v této kvalitě stáhli. Stáhnout znovu?","Already downloaded at this quality. Download again?"))
                          .setNegativeButton(tr("Zpět","Back"),null).setPositiveButton(tr("Stáhnout znovu","Download again"),(d,i)->launch(links,true)).show();
                        return;
                    }
                }catch(Exception ignored){}
            }
            launch(links,false);
        }catch(IllegalArgumentException ex){input.setError(tr("Vložte platný odkaz HTTP nebo HTTPS","Enter a valid HTTP or HTTPS link"));}
    }
    void launch(String links,boolean repeat){
        if(Jobs.busy)return;
        LinkedHashSet<String> history=new LinkedHashSet<>(Arrays.asList(links.split("\n")));
        for(String url:prefs.getString("history",prefs.getString("links","")).split("\n")){
            if(history.size()>=50)break;
            if(!url.isEmpty())history.add(url);
        }
        prefs.edit().putString("links",links).putString("history",String.join("\n",history)).apply();
        previews.stop();
        startForegroundService(new Intent(this,Jobs.class).putExtra("repeat",repeat));
    }
    void accept(Intent intent){
        String text=intent.getStringExtra(Intent.EXTRA_TEXT);
        if(text!=null && !Jobs.busy)input.setText(Rules.first(text));
    }
    protected void onNewIntent(Intent i){super.onNewIntent(i);accept(i);}
    protected void onCreate(Bundle state){
        super.onCreate(state);
        prefs=Jobs.prefs(this);
        setContentView(R.layout.main);
        findViewById(R.id.scroll).setOnApplyWindowInsetsListener((v,insets)->{
            v.setPadding(0,insets.getSystemWindowInsetTop(),0,insets.getSystemWindowInsetBottom());return insets;});
        card=findViewById(R.id.card);
        input=findViewById(R.id.urlInput);
        status=findViewById(R.id.statusLabel);
        folder=findViewById(R.id.savePathLabel);
        video=findViewById(R.id.qualBest);audio=findViewById(R.id.qualAudio);
        start=findViewById(R.id.downloadBtn);play=findViewById(R.id.openBtn);
        progress=findViewById(R.id.progressBar);
        for(int id:new int[]{R.id.changeFolder,R.id.openFolder}){
            Button b=findViewById(id);
            GradientDrawable pill=new GradientDrawable();
            pill.setColor(0xff37526d);
            pill.setCornerRadius(dp(32));
            b.setBackgroundTintList(null);
            b.setBackground(pill);
            b.setMinHeight(dp(58));
            b.setPadding(dp(6),dp(6),dp(6),dp(6));
            b.setTextSize(15);
        }
        if(!prefs.contains("lastAudio") && prefs.contains("last")){
            String uri=prefs.getString("last","");
            for(Map.Entry<String,?> entry:prefs.getAll().entrySet()){
                if(entry.getKey().startsWith("saved:") && uri.equals(entry.getValue())){
                    prefs.edit().putBoolean("lastAudio",entry.getKey().matches(".*[|]mp3[0-9]+$")).apply();
                    break;
                }
            }
        }
        findViewById(R.id.menu).setOnClickListener(this::menu);
        for(int id:platforms)findViewById(id).setOnClickListener(v->select(id));
        input.setOnEditorActionListener((v,id,event)->{hide();return true;});
        findViewById(R.id.pasteBtn).setOnClickListener(v->{
            ClipData clip=getSystemService(android.content.ClipboardManager.class).getPrimaryClip();
            if(clip!=null && clip.getItemCount()>0)input.setText(Rules.first(clip.getItemAt(0).coerceToText(this).toString()));
            hide();
        });
        findViewById(R.id.clearBtn).setOnClickListener(v->input.setText(""));
        findViewById(R.id.showHistory).setOnClickListener(v->history());
        findViewById(R.id.changeFolder).setOnClickListener(v->startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE),10));
        findViewById(R.id.openFolder).setOnClickListener(v->open(false));
        play.setOnClickListener(v->open(true));
        video.setOnClickListener(this::choose);
        audio.setOnClickListener(this::chooseAudio);
        format();
        start.setOnClickListener(v->download(Rules.first(input.getText().toString())));
        controls=new LinearLayout(this);
        pause=new Button(this);
        pause.setOnClickListener(v->{try{Jobs.pause();}catch(Exception e){show(tr("Pozastavení není dostupné","Pause unavailable"));}});
        Button cancel=new Button(this);cancel.setText(tr("Zrušit","Cancel"));cancel.setOnClickListener(v->Jobs.cancel());
        for(Button b:new Button[]{pause,cancel}){b.setAllCaps(false);controls.addView(b,new LinearLayout.LayoutParams(0,-2,1));}
        card.addView(controls,card.indexOfChild(start)+1);
        preview=new TextView(this);preview.setVisibility(View.GONE);preview.setTextColor(0xffc7cede);preview.setTextSize(14);preview.setMaxLines(3);preview.setEllipsize(TextUtils.TruncateAt.END);
        preview.setPadding(0,dp(8),0,dp(8));card.addView(preview,card.indexOfChild(controls)+1);
        previews=new Preview(this);
        input.addTextChangedListener(previews);
        accept(getIntent());
    }
    Runnable refresh=new Runnable(){public void run(){
        status.setText(Jobs.status.isEmpty()?getString(R.string.ready):Jobs.status);
        status.setTextColor(Jobs.status.startsWith(tr("Chyba:","Error:"))?0xfffb7185:Jobs.busy?0xff9598b8:0xff34d399);
        start.setAlpha(Jobs.busy?.5f:1f);
        start.setEnabled(!Jobs.busy);video.setEnabled(!Jobs.busy);audio.setEnabled(!Jobs.busy);
        findViewById(R.id.changeFolder).setEnabled(!Jobs.busy);
        controls.setVisibility(Jobs.busy?View.VISIBLE:View.GONE);
        if(Jobs.busy && android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0){
            status.append(tr("\nKlepnutím povolíte oznámení","\nTap to enable notifications"));
            status.setOnClickListener(v->requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},101));
        }else status.setOnClickListener(null);
        play.setVisibility(!Jobs.busy && prefs.contains("last")?View.VISIBLE:View.GONE);
        play.setText(prefs.getBoolean("lastAudio",false)?tr("▶   Přehrát zvuk","▶   Play audio"):getString(R.string.play));
        progress.setProgress(Jobs.percent);
        pause.setText(Jobs.paused?tr("Pokračovat","Resume"):tr("Pozastavit","Pause"));
        String path=Uri.parse(prefs.getString("folder","Download")).getLastPathSegment();
        folder.setText(path.substring(Math.max(path.lastIndexOf('/'),path.lastIndexOf(':'))+1));
        renameNext();
        handler.postDelayed(this,500);
    }};
    protected void onResume(){super.onResume();Fallback.foreground=this;refresh.run();}
    protected void onPause(){Fallback.foreground=null;handler.removeCallbacks(refresh);super.onPause();}
    protected void onDestroy(){previews.stop();super.onDestroy();}
}
