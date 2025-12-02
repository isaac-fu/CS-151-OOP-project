package blackjack;

public class User extends Player {

    public User() {
        super();
    }

    public void hit(Deck d) {
        addCard(d.drawCard());
        updateGameState();
    }

    public void stand() {
        gameState = 1;
    }
}
