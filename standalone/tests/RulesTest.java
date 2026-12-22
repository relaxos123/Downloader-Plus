package com.buddyapps.downloaderplus;
public class RulesTest {
    public static void main(String[] args) {
        assert Rules.platform("https://m.youtube.com/watch?v=abc")==0;
        assert Rules.platform("https://youtu.be/abc")==0;
        assert Rules.platform("https://www.instagram.com/reel/abc")==1;
        assert Rules.platform("https://fb.watch/abc")==2;
        assert Rules.platform("https://facebook.com.invalid/test")==-1;
        assert Rules.first("Sdílet https://youtu.be/abc text").equals("https://youtu.be/abc");
        String link="https://example.org/a(b)";
        assert Rules.first("("+link+")").equals(link);
        assert Rules.first("„"+link+"“.").equals(link);
        assert Rules.first(link).equals(link);
        assert Rules.first("("+link).equals(link);
        assert Rules.first("Text “"+link+"”").equals(link);
        assert Rules.rename("video.mp4","Píseň").equals("Píseň.mp4");
        assert Rules.rename("x.mp3","test.mp3").equals("test.mp3");
        assert Rules.rename("x.mp3","").equals("x.mp3");
        assert !Rules.rename("x.mp4","../test").contains("/");
        assert Rules.queue("https://a.cz https://a.cz\nhttps://b.cz").equals("https://a.cz\nhttps://b.cz");
        try { Rules.queue("file:///private"); throw new AssertionError(); }
        catch(IllegalArgumentException expected) {}
    }
}
