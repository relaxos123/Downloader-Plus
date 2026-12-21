package com.buddyapps.downloaderplus;
public class RulesTest {
    public static void main(String[] args) {
        assert Rules.rename("video.mp4","Píseň").equals("Píseň.mp4");
        assert Rules.rename("x.mp3","test.mp3").equals("test.mp3");
        assert Rules.rename("x.mp3","").equals("x.mp3");
        assert !Rules.rename("x.mp4","../test").contains("/");
        assert Rules.queue("https://a.cz https://a.cz\nhttps://b.cz").equals("https://a.cz\nhttps://b.cz");
        try { Rules.queue("file:///private"); throw new AssertionError(); }
        catch(IllegalArgumentException expected) {}
    }
}
