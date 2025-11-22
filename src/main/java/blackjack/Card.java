package blackjack;

public class Card {
    private int suit;
    private int rank;
    private int value; // deals with how royals are 10, aces are 1/11 logic

    public Card (int suit, int rank) {
        this.suit = suit;
        this.rank = rank;
    }

    public String suitToString() {
        return "";
    }

    public String rankToString() {
        return "";
    }

    public int getVal() {
        return value;
    }
}
