package blackjack;

public class User extends Player {

    public User(int turnID) {
        super(turnID);
        name = "You";
    }

    public void hit(Deck d) {
        addCard(d.drawCard());
        updateGameState();
    }

    public void stand() {
        gameState = 1;
    }
}
