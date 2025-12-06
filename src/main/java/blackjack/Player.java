package blackjack;

import java.util.ArrayList;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public abstract class Player {
    private int money;
    private int bet;
    protected String name;
    protected int gameState; // 0, 1, 2, 3 (in-game, stand, win, lose)
    private ObservableList<Card> hand;
    private int turnID;

    public Player (int turnID) {
        this.turnID = turnID;
        hand = FXCollections.observableArrayList();
        money = 1000;
    }

    public int getTurnID() {
        return turnID;
    }

    public void bet(int val) {
        bet = val;
    }

    // includes losing and winning bet cases
    // win: double bet and add it to money
    // lose: subtract bet from money
    public void claimBet() {
        if (gameState == 2) {
            money += bet;
        } else if (gameState == 3) {
            money -= bet;
        }
        bet = 0;
    }


    public int getHandTotal() {
        int sum = 0;
        int aces = 0;

        for (Card card : getHand()) {
            if (card.getRank() == 0) { // Ace
                aces++;
            } else {
                sum += card.getVal();
            }
        }

        int total = sum + aces * 11;

        while (total > 21 && aces > 0) {
            total -= 10; // turn one Ace from 11 to 1
            aces--;
        }

        return total;
    }

    public void addCard(Card card) {
        hand.add(card);
    }

    public void removeCard(Card card) {
        hand.remove(card);
    }


    public ObservableList<Card> getHand() { // cant see this being useful for logic but more for displaying frontend
        return hand;
    }

    public void emptyHand(Deck deck) {
        for (Card card : new ArrayList<>(hand)) {
            deck.addBack(card);
        }
        hand.clear(); // or just clear after addBack calls if deck copies
    }


    public void setMoney(int money) {
        this.money = money;
    }

    public int getMoney() {
        return money;
    }

    public void updateGameState() {
        if (getHandTotal() == 21)
            gameState = 2;
        else if (getHandTotal() > 21)
            gameState = 3;
        // else keep the same
    }

    public void setGameState(int state) {
        gameState = state;
    }

    public int getGameState() {
        return gameState;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public int getBet() {
        return bet;
    }
}
