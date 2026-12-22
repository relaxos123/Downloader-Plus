package com.buddyapps.downloaderplus;

import java.util.LinkedHashSet;
import java.net.URI;

public final class Rules {
    static String first(String text){
        java.util.regex.Matcher m=java.util.regex.Pattern.compile("(?i)https?://[^\\s<>]+").matcher(text);
        if(!m.find()) return text.trim();
        String url=m.group().replaceFirst("[.,;!]+$","");
        if(m.start()==0) return url;
        char before=text.charAt(m.start()-1);
        if((before=='„' && url.endsWith("“")) ||
           (before=='“' && url.endsWith("”")))
            return url.substring(0,url.length()-1);
        if(before=='(' && url.endsWith(")")){
            int depth=0;
            for(int i=0;i<url.length()-1;i++){
                if(url.charAt(i)=='(') depth++;
                if(url.charAt(i)==')') depth--;
            }
            if(depth==0) return url.substring(0,url.length()-1);
        }
        return url;
    }
    static int platform(String url){
        try{
            String host=URI.create(url).getHost();
            if(host==null)return -1;
            host=host.toLowerCase(java.util.Locale.ROOT);
            if(host.matches("(.*[.])?(youtube[.]com|youtu[.]be|youtube-nocookie[.]com)"))return 0;
            if(host.matches("(.*[.])?(instagram[.]com|instagr[.]am)"))return 1;
            if(host.matches("(.*[.])?(facebook[.]com|fb[.]watch|fb[.]com)"))return 2;
        }catch(IllegalArgumentException ignored){}
        return -1;
    }
    static String rename(String original,String stem) {
        String clean=stem.trim().replaceAll("[\\p{Cntrl}/\\\\:*?\"<>|]","_");
        if(clean.isEmpty() || clean.equals(".") || clean.equals("..")) return original;
        int dot=original.lastIndexOf('.');
        String ext=dot>0?original.substring(dot):"";
        if(!ext.isEmpty() && clean.regionMatches(true,clean.length()-ext.length(),ext,0,ext.length()))
            clean=clean.substring(0,clean.length()-ext.length());
        if(clean.isEmpty()) return original;
        while(clean.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>210)
            clean=clean.substring(0,clean.offsetByCodePoints(clean.length(),-1));
        return clean+ext;
    }
    static String queue(String input) {
        LinkedHashSet<String> urls=new LinkedHashSet<>();
        for(String line:input.split("\\s+")){
            if(line.isEmpty()) continue;
            URI uri=URI.create(line);
            if(uri.getHost()==null || !("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme())))
                throw new IllegalArgumentException();
            urls.add(line);
        }
        return String.join("\n",urls);
    }
}
