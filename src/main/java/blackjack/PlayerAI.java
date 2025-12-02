package blackjack;

public class PlayerAI extends Player {
 // includes computer players and dealer themself
    private boolean isDealer;
    private int hitLimit;
    private boolean hitMode;
    private final static String[] victoryMessages = new String[]{"Hoorah!", "As expected.", "Looks like I came on top again.", "Victory!", "Good game."};
    private final static String[] defeatMessages = new String[]{"I... lost?", "Good game.", "This can't be!", "I admit defeat.", "Impossible!"};

    public PlayerAI(int limit, boolean dealer) {
        super();
        hitLimit = limit;
        isDealer = dealer;
        hitMode = true;
    }

    public void playTurn(Deck d) { // bot makes turn
        if (!hitMode || gameState == 1) {
            gameState = 1;
            return;
        }
        hitMode = canHit();
        if (hitMode)
            addCard(d.drawCard());
        updateGameState();
    }   

    public String victoryMessage() { // chooses random victory msg
        int random = (int)(victoryMessages.length * Math.random());
        return victoryMessages[random];
    }

    public String defeatMessage() { // chooses random defeat msg
        int random = (int)(defeatMessages.length * Math.random());
        return defeatMessages[random];
    }

    private boolean canHit() { // deal with logic of soft 17 for dealer specifically, etc.
        if (isDealer) {
            int sum = 0;
            int aces = 0;
            for (Card card : getHand()) {
                if (card.getRank() == 0) {
                    ++aces;
                    if (aces > 1 || sum > 11) {
                        card.setVal(1);
                        // must stand now
                        return false;
                    }
                }
                sum += card.getVal();
            }
            if (sum <= hitLimit)
                    return true;
            return false;
        } else {
            int sum = 0;
            int aces = 0;
            for (Card card : getHand()) {
                if (card.getRank() == 0) {
                    ++aces;
                    if (aces > 1) {
                        card.setVal(1);
                    }
                }
                sum += card.getVal();
            }
            if (sum <= hitLimit)
                return true;
            return false;
        }
    }
}
