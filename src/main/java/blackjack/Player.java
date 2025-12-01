package blackjack;

import java.util.ArrayList;
import java.util.List;

public abstract class Player {
    protected int money;
    protected int bet;
    protected int gameState; // 0, 1, 2, 3 (in-game, stand, win, lose)
    protected List<Card> hand;

    public Player () {
        hand = new ArrayList<>();
    }

    public void bet(int val) {
        bet = val;
    }

    // includes losing and winning bet cases
    // win: double bet and add it to money
    // lose: subtract bet from money
    public void claimBet() {
        if (gameState == 1) {
            money += bet;
            bet = 0;
        } else if (gameState == 2) {
            money -= bet;
            bet = 0;
        }
    }

    public int getHandTotal() {
        int total = 0;
        int aces = 0;
        for (Card card : hand) {
            if (card.getRank() == 0) {
                
            }

            total += card.getVal();
        }
        return total;
    }

    public List<Card> getHand() { // cant see this being useful for logic but more for displaying frontend
        return hand;
    }

    public void emptyHand(Deck deck) { // place current hand back into pile
        for (Card card : hand) {
            hand.remove(card);
            deck.addBack(card);
        }
    }

    public void setMoney(int money) {
        this.money = money;
    }

    public int getMoney() {
        return money;
    }

    public void setGameState(int val) {
        if (val >= 0 || val <= 2)
            gameState = val;
    }

    public boolean blackjack() {
        return getHandTotal() == 21 ? true : false;
    }

    public boolean losingHand() {
        return getHandTotal() > 21 ? true : false;
    }
}
