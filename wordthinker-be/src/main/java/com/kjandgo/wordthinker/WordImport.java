package com.kjandgo.wordthinker;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;

public class WordImport {
    public static void main(String[] args) throws IOException {
//        Document doc = Jsoup.connect("https://en.wikipedia.org/").get();
//        System.out.println(doc.title());
//        Elements newsHeadlines = doc.select("#mp-itn b a");
//        for (Element headline : newsHeadlines) {
//            System.out.println("%s"+headline.attr("title")+"\t"+headline.absUrl("href")+"%s");
//        }
        Document doc = Jsoup.connect("https://kaikki.org/kowiktionary/%EC%98%81%EC%96%B4/index.html").get();
        Elements elements = doc.body().getElementsByTag("li");
        elements.forEach(System.out::println);

    }


}
