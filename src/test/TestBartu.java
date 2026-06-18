package test;

import model.SearchResult;
import model.Sentence;
import model.Token;
import scraper.Scraper;
import xml.XMLExporter;

import java.util.Arrays;
import java.util.List;

public class TestBartu {

    public static void main(String[] args) {
        testReadFile();
        testScrapeURL();
        testXMLExport();
    }

    static void testReadFile() {
        Scraper scraper = new Scraper();
        // Create a sample file first, then read it
        try {
            java.nio.file.Files.write(
                java.nio.file.Paths.get("test_input.txt"),
                "Hello world. This is a test sentence.".getBytes()
            );
            String text = scraper.readFile("test_input.txt");
            System.out.println("readFile OK: " + text.substring(0, Math.min(50, text.length())));
        } catch (Exception e) {
            System.err.println("readFile FAILED: " + e.getMessage());
        }
    }

    static void testScrapeURL() {
        Scraper scraper = new Scraper();
        String text = scraper.scrapeURL("https://en.wikipedia.org/wiki/Java_(programming_language)");
        if (!text.isEmpty()) {
            System.out.println("scrapeURL OK: " + text.substring(0, Math.min(100, text.length())) + "...");
        } else {
            System.err.println("scrapeURL returned empty text");
        }
    }

    static void testXMLExport() {
        List<Token> tokens = Arrays.asList(
            new Token("The", "the", "DT"),
            new Token("cat", "cat", "NN"),
            new Token("runs", "run", "VBZ"),
            new Token("fast", "fast", "RB")
        );
        Sentence sentence = new Sentence(0, tokens);
        SearchResult result = new SearchResult(
            0, sentence, 2,
            Arrays.asList(tokens.get(0), tokens.get(1)),
            Arrays.asList(tokens.get(3))
        );

        XMLExporter exporter = new XMLExporter();
        exporter.export(Arrays.asList(result), "test_output.xml");
        System.out.println("XMLExporter OK: check test_output.xml");
    }
}
