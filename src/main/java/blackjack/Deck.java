package blackjack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// deck of cards
public class Deck {

    private List<Card> cards;

    public Deck () {
        cards = new ArrayList<>();
        for (int i = 0; i < 4; ++i)
            for (int j = 0; j < 13; ++j)
                cards.add(new Card(i, j));
    }

    public void shuffle() {
        Collections.shuffle(cards);
    }

    public Card drawCard() {
        return cards.remove(cards.size() - 1);
    }

    public Card chooseCard(int suit, int rank) {
        for (Card card : cards) {
            if (card.getSuit() == suit && card.getRank() == rank) {
                cards.remove(card);
                return card;
            }
        }
        return null;
    }

    public boolean addBack(Card card) {
        return cards.add(card);
    }

    public int size() {
        return cards.size();
    }
}
