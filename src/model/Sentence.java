package model;

import java.util.List;

public class Sentence {
    public int index;
    public List<Token> tokens;

    public Sentence(int index, List<Token> tokens) {
        this.index = index;
        this.tokens = tokens;
    }
}
