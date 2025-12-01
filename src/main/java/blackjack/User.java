package blackjack;

public class User extends Player {

    public User() {
        super();
    }

    public void hit(Deck d) {
        hand.add(d.drawCard());
    }

    public void stand() {
        setGameState(1);
    }
}
