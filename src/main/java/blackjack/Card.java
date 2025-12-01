package blackjack;

public class Card {
    private int suit;
    private int rank;
    private int value;

    public Card (int suit, int rank) {
        this.suit = suit;
        this.rank = rank;
        if (rank > 8)
            value = 10;
        else if (rank > 0)
            value = rank + 1;
        else
            value = 11;
    }

    public String suitToString() {
        if (suit == 0)
            return "diamond";
        else if (suit == 1)
            return "club";
        else if (suit == 2)
            return "heart";
        else
            return "spade";
    }

    public String rankToString() {
        if (rank == 0)
            return "ace";
        else if (rank == 1)
            return "two";
        else if (rank == 2)
            return "three";
        else if (rank == 3)
            return "four";
        else if (rank == 4)
            return "five";
        else if (rank == 5)
            return "six";
        else if (rank == 6)
            return "seven";
        else if (rank == 7)
            return "eight";
        else if (rank == 8)
            return "nine";
        else if (rank == 9)
            return "ten";
        else if (rank == 10)
            return "jack";
        else if (rank == 11)
            return "queen";
        else
            return "king";
    }

    public int getVal() { // deals with how royals are 10, aces are 1/11 logic
        return value;
    }

    public void setVal(int val) { // should only be used for aces, so might change code for this later
        value = val;
    }

    public int getRank() {
        return rank;
    }

}
