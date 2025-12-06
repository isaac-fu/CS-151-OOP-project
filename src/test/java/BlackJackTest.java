import org.junit.jupiter.api.Test;

import blackjack.Card;
import blackjack.Deck;
import blackjack.Player;
import blackjack.User;

import static org.junit.jupiter.api.Assertions.*;

public class BlackJackTest {
    @Test
    void deckHas52Cards() {
        Deck deck = new Deck();
        assertEquals(52, deck.size(), "A new deck should have 52 cards");
    }

    @Test
    void drawCardRemovesOneCard() {
        Deck deck = new Deck();
        deck.drawCard();
        assertEquals(51, deck.size());
    }

    @Test
    void handTotalAceAs11() {
        Player p = new User(0);

        p.getHand().add(new Card(0, 0));
        p.getHand().add(new Card(0, 9));

        assertEquals(21, p.getHandTotal());
    }

    @Test
    void multipleAcesTotal() {
        Player p = new User(0);

        p.getHand().add(new Card(0, 0));
        p.getHand().add(new Card(1, 0));
        p.getHand().add(new Card(2, 0));
        p.getHand().add(new Card(3, 0));

        assertEquals(14, p.getHandTotal());
    }
}
