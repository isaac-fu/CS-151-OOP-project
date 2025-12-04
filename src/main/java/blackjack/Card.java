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
            return "diamonds";
        else if (suit == 1)
            return "clubs";
        else if (suit == 2)
            return "hearts";
        else
            return "spades";
    }

    public String rankToString() {
        if (rank == 0)
            return "A";
        else if (rank == 1)
            return "2";
        else if (rank == 2)
            return "3";
        else if (rank == 3)
            return "4";
        else if (rank == 4)
            return "5";
        else if (rank == 5)
            return "6";
        else if (rank == 6)
            return "7";
        else if (rank == 7)
            return "8";
        else if (rank == 8)
            return "9";
        else if (rank == 9)
            return "10";
        else if (rank == 10)
            return "J";
        else if (rank == 11)
            return "Q";
        else
            return "K";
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

    public int getSuit() {
        return suit;
    }

}
