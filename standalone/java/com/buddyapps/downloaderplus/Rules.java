package com.buddyapps.downloaderplus;

import java.util.LinkedHashSet;
import java.net.URI;

public final class Rules {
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
