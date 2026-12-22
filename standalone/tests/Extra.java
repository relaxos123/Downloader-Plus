package com.buddyapps.downloaderplus;
class Extra {
 static int n,f;
 static void check(boolean ok,String name){n++;if(!ok){f++;System.out.println("FAIL "+name);}}
 public static void main(String[] args){
 String a="https://youtu.be/abc",b="https://fb.watch/abc";
 for(String s:new String[]{"","https://","ftp://a.cz","file:///tmp","abc","https://bad host","https://a.cz/%ZZ","https:///abc","javascript:test"}){
 boolean rejected=false;
 try{Rules.queue(a+" "+s);}catch(IllegalArgumentException ex){rejected=true;}
 check(rejected==!s.isEmpty(),"queue "+s);
 }
 check(Rules.queue(" \t\n").isEmpty(),"empty");
 check(Rules.queue((a+" "+b+"\n").repeat(5000)).equals(a+"\n"+b),"10000 links");
 check(Rules.platform("HTTPS://WWW.INSTAGRAM.COM/p/x")==1,"case");
 check(Rules.platform("https://youtube.com@example.org")==-1,"host");
 check(Rules.platform("https://youtube.com.example.org")==-1,"suffix");
 for(String s:new String[]{a+"!",a+", "+b,"<"+a+">","("+a+")","„"+a+"“"})check(Rules.first(s).equals(a),s);
 for(String s:new String[]{" ","..",".",".mp3"})check(Rules.rename("x.mp3",s).equals("x.mp3"),s);
 check(Rules.rename("x.mp3"," A.MP3 ").equals("A.mp3"),"extension");
 check(Rules.rename("x.mp4","A/B:C").equals("A_B_C.mp4"),"slash");
 for(String s:new String[]{"ž","🌸","a"})check(Rules.rename("x.mp4",s.repeat(500)).equals(s.repeat(210/s.getBytes(java.nio.charset.StandardCharsets.UTF_8).length)+".mp4"),"length "+s);
 System.out.println("Extra "+(n-f)+"/"+n);
 if(f>0)System.exit(1);
 }
}
