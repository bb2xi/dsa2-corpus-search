package model;

import java.util.List;

public class SearchResult {
    public int resultIndex;
    public Sentence sentence;
    public int tokenIndex;
    public List<Token> leftContext;
    public List<Token> rightContext;

    public SearchResult(int resultIndex, Sentence sentence, int tokenIndex,
                        List<Token> leftContext, List<Token> rightContext) {
        this.resultIndex = resultIndex;
        this.sentence = sentence;
        this.tokenIndex = tokenIndex;
        this.leftContext = leftContext;
        this.rightContext = rightContext;
    }
}
