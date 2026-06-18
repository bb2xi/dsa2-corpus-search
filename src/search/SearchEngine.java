package search;

import model.SearchResult;
import model.Sentence;
import model.Token;

import java.util.ArrayList;
import java.util.List;

public class SearchEngine {

    private List<Sentence> corpus = new ArrayList<>();
    private List<SearchResult> sessionResults = new ArrayList<>();
    private int resultCounter = 0;

    public void loadCorpus(List<Sentence> sentences) {
        corpus = sentences;
        sessionResults.clear();
        resultCounter = 0;
    }

    public List<SearchResult> search(String query, String searchType,
                                     boolean caseSensitive,
                                     int leftNeighbors, int rightNeighbors) {
        List<SearchResult> results = new ArrayList<>();
        String q = caseSensitive ? query : query.toLowerCase();

        for (Sentence sentence : corpus) {
            for (int i = 0; i < sentence.tokens.size(); i++) {
                Token token = sentence.tokens.get(i);
                String field = getField(token, searchType, caseSensitive);

                if (field.equals(q)) {
                    int from  = Math.max(0, i - leftNeighbors);
                    int toR   = Math.min(sentence.tokens.size(), i + 1 + rightNeighbors);

                    List<Token> left  = new ArrayList<>(sentence.tokens.subList(from, i));
                    List<Token> right = new ArrayList<>(sentence.tokens.subList(i + 1, toR));

                    SearchResult result = new SearchResult(resultCounter++, sentence, i, left, right);
                    results.add(result);
                    sessionResults.add(result);
                }
            }
        }
        return results;
    }

    public List<SearchResult> getAllResults() {
        return sessionResults;
    }

    private String getField(Token token, String searchType, boolean caseSensitive) {
        switch (searchType) {
            case "lemma": return caseSensitive ? token.lemma : token.lemma.toLowerCase();
            case "pos":   return token.pos;
            default:      return caseSensitive ? token.word  : token.word.toLowerCase();
        }
    }
}
