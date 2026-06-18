package model;

public class Token {
    public String word;
    public String lemma;
    public String pos;

    public Token(String word, String lemma, String pos) {
        this.word = word;
        this.lemma = lemma;
        this.pos = pos;
    }
}
