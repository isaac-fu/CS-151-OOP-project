package blackjack;

public class PlayerAI extends Player {
 // includes computer players and dealer themself
    private boolean isDealer;
    private int hitLimit;
    private static String[] victoryMessages = new String[]{};
    private static String[] defeatMessages = new String[]{};

    public PlayerAI(int limit, boolean dealer) {
        super();
        hitLimit = limit;
        isDealer = dealer;
    }

    public void playTurn() { // bot makes turn
        
    }

    public String victoryMessage() { // chooses random victory msg
        return "";
    }

    public String defeatMessage() { // chooses random defeat msg
        return "";
    }

    public boolean canHit() { // deal with logic of soft 17 for dealer specifically, etc.
        return false;
    }

}
