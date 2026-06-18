package scraper;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Scraper {

    public String readFile(String filePath) {
        try {
            return new String(Files.readAllBytes(Paths.get(filePath)));
        } catch (IOException e) {
            System.err.println("File could not be read: " + filePath);
            return "";
        }
    }

    public String scrapeURL(String url) {
        try {
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                    .timeout(10000)
                    .get();

            // Remove reference markers like [1], [2], etc.
            doc.select("sup.reference").remove();
            doc.select("sup.noprint").remove();

            Elements paragraphs = doc.select("#mw-content-text p");
            StringBuilder sb = new StringBuilder();
            for (Element p : paragraphs) {
                String text = p.text().trim();
                if (!text.isEmpty()) {
                    sb.append(text).append(" ");
                }
            }
            return sb.toString().trim();
        } catch (IOException e) {
            System.err.println("URL could not be scraped: " + url);
            return "";
        }
    }
}
