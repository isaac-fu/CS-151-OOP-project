package blackjack;

import java.util.ArrayList;
import java.util.List;

// deck of cards
public class Deck {

    private List<Card> cards;

    public Deck () {
        cards = new ArrayList<>();
    }

    public void shuffle() {

    }

    public Card drawCard() {
        return new Card(0,0);
    }

    public boolean add(Card card) {
        return false;
    }
}
