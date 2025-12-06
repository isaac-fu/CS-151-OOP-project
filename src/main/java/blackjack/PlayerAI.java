package blackjack;

public class PlayerAI extends Player {
 // includes computer players and dealer themself
    private boolean isDealer;
    private int hitLimit;
    private boolean hitMode;
    // private final static String[] victoryMessages = new String[]{"Hoorah!", "As expected.", "Looks like I came on top again.", "Victory!", "Good game."};
    // private final static String[] defeatMessages = new String[]{"I... lost?", "Good game.", "This can't be!", "I admit defeat.", "Impossible!"};
    private final static String[] names = new String[]{"James", "Mark", "Luke", "John", "Matthew", "Paul", "Sarah", "Mary", "Hannah", "Ruth", "Anna", "Abigail"};

    public PlayerAI(int limit, boolean dealer, int turnID) {
        super(turnID);
        hitLimit = limit;
        isDealer = dealer;
        hitMode = true;
        if (isDealer)
            name = "Dealer";
        else
            name = names[(int)(Math.random()*names.length)];
    }

    public void playTurn(Deck d) {
        if (gameState != 0) {
            return;
        }

        hitMode = canHit();

        if (!hitMode) {
            gameState = 1;  // stand
            return;
        }

        addCard(d.drawCard());
        updateGameState(); // updates
    }

    // victory/defeat messages: still thinking if i want to add these b/c my idea is creating a chat log that both the user and bots can chat in
    // maybe like queue of messages of length like 7
    // probably wont do because too much work
    // public String victoryMessage() { // chooses random victory msg
    //     int random = (int)(victoryMessages.length * Math.random());
    //     return victoryMessages[random];
    // }

    // public String defeatMessage() { // chooses random defeat msg
    //     int random = (int)(defeatMessages.length * Math.random());
    //     return defeatMessages[random];
    // }

    private boolean canHit() {
        int total = getHandTotal();

        if (isDealer) {
            // stand on soft 17 and above: hit only if < hitLimit
            return total < hitLimit;
        } else {
            // CPUs: also stand at hitLimit and above
            return total < hitLimit;
        }
    }

    public boolean isDealer() {
        return isDealer;
    }

    public int getLimit() {
        return hitLimit;
    }
}
