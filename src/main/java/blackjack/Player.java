package blackjack;

import java.util.ArrayList;
import java.util.List;

public abstract class Player {
    private int money;
    private int bet;
    private List<Card> hand;

    public Player () {
        money = 0;
        bet = 0;
        hand = new ArrayList<>();
    }

    public void bet(int val) {
        
    }

    // includes losing and winning bet cases
    // win: double bet and add it to money
    // lose: subtract bet from money
    public void claimBet() {

    }

    public int getHandTotal() {
        int total = 0;
        for (Card card : hand)
            total += card.getVal();
        return total;
    }

    public List<Card> getHand() { // cant see this being useful for logic but more for displaying frontend
        return hand;
    }

    public void emptyHand(Deck deck) { // place current hand back into pile

    }

    public void setMoney(int money) {
        this.money = money;
    }

    public int getMoney() {
        return money;
    }

    private boolean blackjack() {
        return getHandTotal() == 21 ? true : false;
    }
}
