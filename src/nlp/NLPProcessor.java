package nlp;

import model.Sentence;
import model.Token;
import opennlp.tools.postag.POSModel;
import opennlp.tools.postag.POSTaggerME;
import opennlp.tools.sentdetect.SentenceDetectorME;
import opennlp.tools.sentdetect.SentenceModel;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.tokenize.TokenizerModel;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class NLPProcessor {

    private SentenceDetectorME sentenceDetector;
    private TokenizerME tokenizer;
    private POSTaggerME posTagger;

    public NLPProcessor() {
        try {
            sentenceDetector = new SentenceDetectorME(new SentenceModel(loadModel("en-sent.bin")));
            tokenizer        = new TokenizerME(new TokenizerModel(loadModel("en-token.bin")));
            posTagger        = new POSTaggerME(new POSModel(loadModel("en-pos-maxent.bin")));
        } catch (Exception e) {
            System.err.println("OpenNLP models not found in models/ — falling back to basic processing.");
            System.err.println("Download models from: https://opennlp.sourceforge.net/models-1.5/");
        }
    }

    public List<Sentence> process(String text) {
        List<Sentence> sentences = new ArrayList<>();
        if (text == null || text.isBlank()) return sentences;

        String[] sentenceStrings = detectSentences(text.trim());

        for (int i = 0; i < sentenceStrings.length; i++) {
            String[] words = tokenize(sentenceStrings[i]);
            if (words.length == 0) continue;
            String[] tags  = tag(words);

            List<Token> tokens = new ArrayList<>();
            for (int j = 0; j < words.length; j++) {
                String word  = words[j];
                String pos   = tags[j];
                String lemma = lemmatize(word, pos);
                tokens.add(new Token(word, lemma, pos));
            }
            sentences.add(new Sentence(i, tokens));
        }
        return sentences;
    }

    // ── private helpers ──────────────────────────────────────────────────────

    private InputStream loadModel(String filename) throws Exception {
        // Try models/ folder first, then classpath
        try {
            return new FileInputStream("models/" + filename);
        } catch (Exception e) {
            InputStream is = getClass().getResourceAsStream("/models/" + filename);
            if (is == null) throw new Exception("Model not found: " + filename);
            return is;
        }
    }

    private String[] detectSentences(String text) {
        if (sentenceDetector != null) return sentenceDetector.sentDetect(text);
        return text.split("(?<=[.!?])\\s+");
    }

    private String[] tokenize(String sentence) {
        if (tokenizer != null) return tokenizer.tokenize(sentence);
        return sentence.split("[\\s,]+");
    }

    private String[] tag(String[] words) {
        if (posTagger != null) return posTagger.tag(words);
        String[] tags = new String[words.length];
        for (int i = 0; i < words.length; i++) tags[i] = guessPOS(words[i]);
        return tags;
    }

    // Simple rule-based lemmatizer (used when no OpenNLP model is available)
    private String lemmatize(String word, String pos) {
        String w = word.toLowerCase();
        if (pos.startsWith("VB")) {
            if (w.endsWith("ing") && w.length() > 5) return w.substring(0, w.length() - 3);
            if (w.endsWith("ed")  && w.length() > 4) return w.substring(0, w.length() - 2);
            if (w.endsWith("s")   && w.length() > 3) return w.substring(0, w.length() - 1);
        }
        if (pos.startsWith("NN") && w.endsWith("s") && w.length() > 3) {
            if (w.endsWith("ies")) return w.substring(0, w.length() - 3) + "y";
            if (w.endsWith("ses") || w.endsWith("xes") || w.endsWith("zes")) return w.substring(0, w.length() - 2);
            return w.substring(0, w.length() - 1);
        }
        if (pos.startsWith("JJ")) {
            if (w.endsWith("est") && w.length() > 5) return w.substring(0, w.length() - 3);
            if (w.endsWith("er")  && w.length() > 4) return w.substring(0, w.length() - 2);
        }
        return w;
    }

    private String guessPOS(String word) {
        String w = word.toLowerCase();
        if (w.endsWith("ing"))                          return "VBG";
        if (w.endsWith("ed"))                           return "VBD";
        if (w.endsWith("ly"))                           return "RB";
        if (w.endsWith("tion") || w.endsWith("ness"))  return "NN";
        if (w.endsWith("ous")  || w.endsWith("ful") || w.endsWith("al")) return "JJ";
        if (word.matches("[A-Z].*"))                    return "NNP";
        return "NN";
    }
}
