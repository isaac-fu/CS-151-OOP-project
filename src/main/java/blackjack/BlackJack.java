package blackjack;

import java.util.ArrayList;
import java.util.List;

import javafx.beans.binding.Bindings;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Screen;
import javafx.stage.Stage;
import menu.MainMenu;
import snake.SnakeGame;
import menu.GameType;
import menu.HighScoreManager;

// missing: lose/game over when money = 0, loading save (works?), fix win logic bugs, dealer hide card first round in the game
public class BlackJack {

    private final Stage primaryStage;
    private MainMenu menu;
    private int turn; // 0, 1, 2, 3 for each player
    public static int BLACKJACKHIGHSCORE = 1000; // initial 1000, 1000 for each win -> maybe in the future include money in score

    private Player dealer, user, bot1, bot2;
    private Deck deck;

    private PlayerView dealerView, userView, bot1View, bot2View;

    private Button save, next, hit, stand;
    private TextField betField;
    private Button betButton;
    private Text betText;
    private Text stats;
    private String username;
    private GameType type;

    public BlackJack(Stage primaryStage, MainMenu main, String username, GameType type) { // from MainMenu, add saveState string to menu
        this.primaryStage = primaryStage;
        menu = main;
        this.username = username;
        this.type = type;
    }

    public void start() {

        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        double screenWidth = screenBounds.getWidth();
        double screenHeight = screenBounds.getHeight();

        System.out.println("Black Jack Game started.");

        Group root = new Group();
        Scene scene = new Scene(root, screenWidth, screenHeight);

        primaryStage.setScene(scene);
        primaryStage.setTitle("Black Jack");
        primaryStage.show();

        showTitleScreen(scene, root);

    }

    private void showTitleScreen(Scene scene, Group root) {
        root.getChildren().clear();

        Text title = new Text("BlackJack");
        title.setStyle("-fx-font-size: 64px; -fx-font-weight: bold;");
        title.setFill(Color.BLACK);

        Button newGameButton = new Button("New Game");
        Button loadGameButton = new Button("Load Game");

        TextField saveInput = new TextField();
        saveInput.setPromptText("Paste save string here");
        Button loadConfirmButton = new Button("Start Loaded Game");

        saveInput.setVisible(false);
        saveInput.setManaged(false);
        loadConfirmButton.setVisible(false);
        loadConfirmButton.setManaged(false);

        double centerX = scene.getWidth() / 2.0;
        double centerY = scene.getHeight() / 2.0;

        title.setX(centerX - 170);
        title.setY(centerY - 120);

        newGameButton.setLayoutX(centerX - 60);
        newGameButton.setLayoutY(centerY - 40);

        loadGameButton.setLayoutX(centerX - 60);
        loadGameButton.setLayoutY(centerY + 10);

        saveInput.layoutXProperty().bind(
                scene.widthProperty().divide(2).subtract(saveInput.widthProperty().divide(2))
        );
        saveInput.setLayoutY(centerY + 60);

        loadConfirmButton.layoutXProperty().bind(
                scene.widthProperty().divide(2).subtract(loadConfirmButton.widthProperty().divide(2))
        );
        loadConfirmButton.layoutYProperty().bind(saveInput.layoutYProperty().add(40));

        newGameButton.setOnAction(e -> {
            root.getChildren().clear();
            startGame(scene, root); // your existing method
        });

        loadGameButton.setOnAction(e -> {
            saveInput.setVisible(true);
            saveInput.setManaged(true);
            loadConfirmButton.setVisible(true);
            loadConfirmButton.setManaged(true);
        });

        loadConfirmButton.setOnAction(e -> {
            String saveString = saveInput.getText();
            if (saveString == null || saveString.isEmpty()) {
                return;
            }
            root.getChildren().clear();
            loadGameFromSaveString(saveString, scene, root);
        });

        root.getChildren().addAll(title, newGameButton, loadGameButton, saveInput, loadConfirmButton);
    }

    private void startGame(Scene scene, Group root) {
        initButtons();

        // players (fresh game)
        dealer = new PlayerAI(17, true, 3);
        user   = new User(0);
        bot1   = new PlayerAI(16 + (int)(Math.random() * 5), false, 1);
        bot2   = new PlayerAI(16 + (int)(Math.random() * 5), false, 2);

        deck = new Deck();
        deck.shuffle();

        setupGameUIAfterPlayers(scene, root);
    }

    private void startNewRound() {
        turn = 0;

        deck = new Deck();
        deck.shuffle();

        // reset players
        for (Player p : new Player[]{user, bot1, bot2, dealer}) {
            p.setGameState(0);
            p.bet(0);
            // clear hand (this will also clear card nodes via PlayerView listener)
            p.getHand().clear();
        }

        // reset overlays + money text
        userView.updateBustOverlay();
        bot1View.updateBustOverlay();
        bot2View.updateBustOverlay();
        dealerView.updateBustOverlay();

        userView.updateNameAndMoney();
        bot1View.updateNameAndMoney();
        bot2View.updateNameAndMoney();
        dealerView.updateNameAndMoney();

        // reset stats text
        stats.setText("");
        betText.setText("You have $" + user.getMoney());

        // show bet UI again
        betField.clear();
        betField.setVisible(true);
        betField.setManaged(true);
        betButton.setVisible(true);
        betButton.setManaged(true);
        betText.setVisible(true);
        betText.setManaged(true);

        // disable next / hide hit & stand
        next.setDisable(true);
        hideButtons(hit, stand);
        userView.hideInfo();
        bot1View.hideInfo();
        bot2View.hideInfo();
        dealerView.hideInfo();
    }

    private void dealInitialHands(Player user, Player bot1, Player bot2, Player dealer, Deck deck) {
        user.getHand().add(deck.drawCard());
        user.getHand().add(deck.drawCard());
        bot1.getHand().add(deck.drawCard());
        bot1.getHand().add(deck.drawCard());
        bot2.getHand().add(deck.drawCard());
        bot2.getHand().add(deck.drawCard());
        dealer.getHand().add(deck.drawCard());
        dealer.getHand().add(deck.drawCard());
    }

    private void initializeGroupPositions(Group dealer, Group user, Group bot1, Group bot2, Scene scene) {
        double cardWidthPercent = 0.08;

        dealer.layoutXProperty().bind(scene.widthProperty().multiply(0.5 - cardWidthPercent / 2));
        dealer.layoutYProperty().bind(scene.heightProperty().multiply(0.05));

        user.layoutXProperty().bind(scene.widthProperty().multiply(0.2 - cardWidthPercent / 2));
        user.layoutYProperty().bind(scene.heightProperty().multiply(0.75));

        bot1.layoutXProperty().bind(scene.widthProperty().multiply(0.5 - cardWidthPercent / 2));
        bot1.layoutYProperty().bind(scene.heightProperty().multiply(0.75));

        bot2.layoutXProperty().bind(scene.widthProperty().multiply(0.8 - cardWidthPercent / 2));
        bot2.layoutYProperty().bind(scene.heightProperty().multiply(0.75));
    }

    private void initializeButtons(Button save, Button next, Button hit, Button stand, Scene scene, Group userGroup) {
    
        hit.layoutXProperty().bind(scene.widthProperty().multiply(0.2).subtract(hit.widthProperty().divide(2)));
        hit.layoutYProperty().bind(userGroup.layoutYProperty().subtract(40));

        stand.layoutXProperty().bind(hit.layoutXProperty().add(80));
        stand.layoutYProperty().bind(hit.layoutYProperty());
        // Save button → middle-left
        save.layoutXProperty().bind(scene.widthProperty().multiply(0.15));
        save.layoutYProperty().bind(scene.heightProperty().divide(2).subtract(save.heightProperty().divide(2)));

        // Next button → middle-right
        next.layoutXProperty().bind(scene.widthProperty().multiply(0.85).subtract(next.widthProperty().divide(2)));
        next.layoutYProperty().bind(scene.heightProperty().divide(2).subtract(next.heightProperty().divide(2)));

    }

    private void userTurn(Player user, Deck deck, Button hit, Button stand, Text stats, Player bot1, Player bot2, Player dealer, PlayerView userView) {
        if (user.getGameState() != 0) {
            ++turn;
            return;
        }
        hit.setVisible(true);
        stand.setVisible(true);
        hit.setManaged(true);
        stand.setManaged(true);
        User p = (User)user;

        hit.setOnAction(e -> {
            p.hit(deck);
            userView.updateBustOverlay();
            updateStats(stats, user, bot1, bot2, dealer);
            hideButtons(hit, stand);
            ++turn;
        });

        stand.setOnAction(e -> {
            p.stand();
            updateStats(stats, user, bot1, bot2, dealer);
            hideButtons(hit, stand);
            ++turn;
        });
    }


    private void bot1Turn(Player bot1, Deck deck) {
        if (bot1.getGameState() != 0) {
            ++turn;
            return;
        }
        System.out.println("bot 1 turn");
        PlayerAI p = (PlayerAI)bot1;
        p.playTurn(deck);
        ++turn;
    }

    private void bot2Turn(Player bot2, Deck deck) {
        if (bot2.getGameState() != 0) {
            ++turn;
            return;
        }
        System.out.println("bot 2 turn");
        PlayerAI p = (PlayerAI)bot2;
        p.playTurn(deck);
        ++turn;
    }

    private void dealerTurn(Player dealer, Deck deck) {
        if (dealer.getGameState() != 0) {
            turn = 0;
            return;
        }
        System.out.println("dealer turn");
        PlayerAI p = (PlayerAI)dealer;
        p.playTurn(deck);
        turn = 0;
    }

    public int getTurn() {
        return turn;
    }

    private void updateStats(Text stats, Player user, Player bot1, Player bot2, Player dealer) {
        stats.setText(
            "User: " + user.getHandTotal() +
            "\nBot 1: " + bot1.getHandTotal() +
            "\nBot 2: " + bot2.getHandTotal() +
            "\nDealer: " + dealer.getHandTotal()
        );
    }

    private void hideButtons(Button hit, Button stand) {
        hit.setVisible(false);
        hit.setManaged(false);
        stand.setVisible(false);
        stand.setManaged(false);
    }

    private boolean gameIsOver(Player p1, Player p2, Player p3, Player dealer) {
        int finalScore = user.getMoney();
        HighScoreManager.updateHighScores(username, finalScore, GameType.BLACKJACK);
        return p1.getGameState() != 0 && p2.getGameState() != 0 && p3.getGameState() != 0 && dealer.getGameState() != 0 ? true : false;
    }

    // only includes players
    private List<Player> getWinners(Player p1, Player p2, Player p3, Player dealer) {
        List<Player> winners = new ArrayList<>();
        // assumes game is over, no gameState at 0 unless dealer lost
        if (dealer.getGameState() == 3) {
            // case: dealer lost
            if (p1.getGameState() != 3)
                winners.add(p1);
            if (p2.getGameState() != 3)
                winners.add(p2);
            if (p3.getGameState() != 3)
                winners.add(p3);
        } else if (dealer.getGameState() == 2) {
            // case: dealer won
            if (p1.getGameState() == 2)
                winners.add(p1);
            if (p2.getGameState() == 2)
                winners.add(p2);
            if (p3.getGameState() == 2)
                winners.add(p3);
        } else { // case: dealer stand
            int dealerVal = dealer.getHandTotal();
            if (p1.getHandTotal() >= dealerVal)
                winners.add(p1);
            if (p2.getHandTotal() >= dealerVal)
                winners.add(p2);
            if (p3.getHandTotal() >= dealerVal)
                winners.add(p3);
        }
        for (Player p : winners)
            p.setGameState(2);
        return winners;
    }

    // only includes players
    private List<Player> getLosers(Player p1, Player p2, Player p3, Player dealer) {
        List<Player> losers = new ArrayList<>();
        // assumes game is over, no gameState at 0 unless dealer lost
        if (dealer.getGameState() == 3) {
            // case: dealer lost
            if (p1.getGameState() == 3)
                losers.add(p1);
            if (p2.getGameState() == 3)
                losers.add(p2);
            if (p3.getGameState() == 3)
                losers.add(p3);
        } else if (dealer.getGameState() == 2) {
            // case: dealer won
            if (p1.getGameState() != 2)
                losers.add(p1);
            if (p2.getGameState() != 2)
                losers.add(p2);
            if (p3.getGameState() != 2)
                losers.add(p3);
        } else { // case: dealer stand
            int dealerVal = dealer.getHandTotal();
            if (p1.getHandTotal() < dealerVal)
                losers.add(p1);
            if (p2.getHandTotal() < dealerVal)
                losers.add(p2);
            if (p3.getHandTotal() < dealerVal)
                losers.add(p3);
        }
        for (Player p : losers)
            p.setGameState(3);
        return losers;
    }

    private String encodeCard(Card c) {
        return c.getRank() + "-" + c.getSuit();
    }

    private String encodeHand(Iterable<Card> hand) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        boolean first = true;
        for (Card c : hand) {
            if (!first) sb.append(",");
            first = false;
            sb.append("\"").append(encodeCard(c)).append("\"");
        }
        sb.append("]");
        return sb.toString();
    }

    private Card decodeCard(String code) {
        if (code == null || code.isEmpty()) return null;

        String[] parts = code.split("-");
        if (parts.length != 2) return null;

        int rank = Integer.parseInt(parts[0]);
        int suit = Integer.parseInt(parts[1]);

        return new Card(rank, suit); // ✔ matches your constructor
    }

    private void showSaveDialog(String saveString) {
        // copy to clipboard
        Clipboard clipboard = Clipboard.getSystemClipboard();
        ClipboardContent content = new ClipboardContent();
        content.putString(saveString);
        clipboard.setContent(content);

        // show in a dialog with a text area
        TextArea area = new TextArea(saveString);
        area.setEditable(true);      // let user select / edit if they want
        area.setWrapText(true);
        area.setPrefColumnCount(40);
        area.setPrefRowCount(6);

        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("BlackJack Save");
        alert.setHeaderText("Your save code has been copied to the clipboard.\nYou can also copy it from below:");
        alert.getDialogPane().setContent(area);
        alert.showAndWait();
    }

    private String buildSaveString() {
        // turn|user|bot1|bot2|dealer
        StringBuilder sb = new StringBuilder();
        sb.append(turn).append("|");
        sb.append(encodePlayer(user)).append("|");
        sb.append(encodePlayer(bot1)).append("|");
        sb.append(encodePlayer(bot2)).append("|");
        sb.append(encodePlayer(dealer));
        return sb.toString();
    }


    private void loadGameFromSaveString(String saveString, Scene scene, Group root) {
        try {
            // turn|user|bot1|bot2|dealer
            String[] chunks = saveString.split("\\|");
            if (chunks.length != 5) {
                startGame(scene, root);
                return;
            }

            this.turn = Integer.parseInt(chunks[0]);

            root.getChildren().clear();

            // init buttons (same as startGame)
            save  = new Button("Save Game");
            next  = new Button("Next Turn");
            hit   = new Button("Hit");
            stand = new Button("Stand");
            hit.setVisible(false);
            stand.setVisible(false);
            hit.setManaged(false);
            stand.setManaged(false);
            next.setDisable(true);

            // decode players in fixed order
            user   = decodePlayer(chunks[1]); // turnID 0
            bot1   = decodePlayer(chunks[2]); // turnID 1
            bot2   = decodePlayer(chunks[3]); // turnID 2
            dealer = decodePlayer(chunks[4]); // turnID 3 (AI with isDealer=1)

            // basic safety: if any decode failed, fall back to new game
            if (user == null || bot1 == null || bot2 == null || dealer == null) {
                startGame(scene, root);
                return;
            }

            deck = new Deck();
            deck.shuffle(); // you could extend save format later to include deck too

            setupGameUIAfterPlayers(scene, root);

        } catch (Exception ex) {
            ex.printStackTrace();
            startGame(scene, root);
        }
    }

    private void setupGameUIAfterPlayers(Scene scene, Group root) {
        stats = new Text();
        stats.setWrappingWidth(200);
        stats.setY(100);

        dealerView = new PlayerView(dealer, scene, this);
        userView   = new PlayerView(user, scene, this);
        bot1View   = new PlayerView(bot1, scene, this);
        bot2View   = new PlayerView(bot2, scene, this);

        save.setOnAction(e -> {
            String saveString = buildSaveString();
            showSaveDialog(saveString);
            menu.start();
        });

        initializeGroupPositions(
                dealerView.getHandGroup(),
                userView.getHandGroup(),
                bot1View.getHandGroup(),
                bot2View.getHandGroup(),
                scene
        );
        initializeButtons(save, next, hit, stand, scene, userView.getHandGroup());

        betField = new TextField();
        betField.setPromptText("Enter your bet (current total: " + user.getMoney() + ")");
        betButton = new Button("Bet");
        betText = new Text("You have $" + user.getMoney());
        betText.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        root.getChildren().addAll(
                dealerView.getHandGroup(),
                userView.getHandGroup(),
                bot1View.getHandGroup(),
                bot2View.getHandGroup()
        );
        root.getChildren().addAll(save, next, stats, hit, stand, betField, betButton, betText);

        // center betText
        betText.layoutXProperty().bind(
            Bindings.createDoubleBinding(
                () -> (scene.getWidth() - betText.getBoundsInLocal().getWidth()) / 2,
                scene.widthProperty(),
                betText.boundsInLocalProperty()
            )
        );
        betText.layoutYProperty().bind(
                scene.heightProperty().divide(2).subtract(60)
        );

        betField.layoutXProperty().bind(
                scene.widthProperty().divide(2).subtract(betField.widthProperty().divide(2))
        );
        betField.layoutYProperty().bind(
                scene.heightProperty().divide(2).subtract(40)
        );

        betButton.layoutXProperty().bind(
                scene.widthProperty().divide(2).subtract(betButton.widthProperty().divide(2))
        );
        betButton.layoutYProperty().bind(
                scene.heightProperty().divide(2).add(10)
        );

        // --- Decide if we're in betting phase or mid-round ---

        boolean roundAlreadyStarted =
                !user.getHand().isEmpty() ||
                !bot1.getHand().isEmpty() ||
                !bot2.getHand().isEmpty() ||
                !dealer.getHand().isEmpty() ||
                user.getBet()  > 0 ||
                bot1.getBet()  > 0 ||
                bot2.getBet()  > 0;

        if (roundAlreadyStarted) {
            // ✅ LOADED MID-ROUND (or saved in middle of a round):
            // hide betting UI, show info, enable next

            betField.setVisible(false);
            betField.setManaged(false);
            betButton.setVisible(false);
            betButton.setManaged(false);
            betText.setVisible(false);
            betText.setManaged(false);

            userView.showInfo();
            bot1View.showInfo();
            bot2View.showInfo();
            dealerView.showInfo();

            userView.updateNameAndMoney();
            bot1View.updateNameAndMoney();
            bot2View.updateNameAndMoney();
            dealerView.updateNameAndMoney();

            updateStats(stats, user, bot1, bot2, dealer);
            userView.updateBustOverlay();
            bot1View.updateBustOverlay();
            bot2View.updateBustOverlay();
            dealerView.updateBustOverlay();

            next.setDisable(false);   // you can continue the round
        } else {
            // ✅ BETWEEN ROUNDS (new game or saved outside a round):
            // show betting UI, wait for player to bet, then deal cards

            userView.hideInfo();
            bot1View.hideInfo();
            bot2View.hideInfo();
            dealerView.hideInfo();

            // betting handler: same as before
            betButton.setOnAction(e -> {
                String text = betField.getText();
                int bet;
                try {
                    bet = Integer.parseInt(text);
                    if (bet < 1 || bet > user.getMoney())
                        return;
                } catch (NumberFormatException ex) {
                    return;
                }

                user.bet(bet);
                bot1.bet((int)(Math.random() * 301));
                bot2.bet((int)(Math.random() * 301));

                betField.setVisible(false);
                betField.setManaged(false);
                betButton.setVisible(false);
                betButton.setManaged(false);
                betText.setVisible(false);
                betText.setManaged(false);

                dealInitialHands(user, bot1, bot2, dealer, deck);
                updateStats(stats, user, bot1, bot2, dealer);

                userView.showInfo();
                bot1View.showInfo();
                bot2View.showInfo();
                dealerView.showInfo();

                userView.updateBustOverlay();
                bot1View.updateBustOverlay();
                bot2View.updateBustOverlay();
                dealerView.updateBustOverlay();

                next.setDisable(false);
            });
        }

        // next button handler stays the same as you already have (using turn, gameIsOver, etc.)
        next.setOnAction(e -> {
            if (gameIsOver(user, bot1, bot2, dealer) || dealer.getGameState() == 2 || dealer.getGameState() == 3) {
                for (Player winner : getWinners(user, bot1, bot2, dealer))
                    winner.claimBet();
                for (Player loser : getLosers(user, bot1, bot2, dealer))
                    loser.claimBet();
                userView.updateNameAndMoney();
                bot1View.updateNameAndMoney();
                bot2View.updateNameAndMoney();
                dealerView.updateNameAndMoney();

                System.out.println("Round over");

                startNewRound();
                return;
            }

            userView.updateNameAndMoney();
            bot1View.updateNameAndMoney();
            bot2View.updateNameAndMoney();
            dealerView.updateNameAndMoney();

            if (turn == 0)
                userTurn(user, deck, hit, stand, stats, bot1, bot2, dealer, userView);
            else if (turn == 1)
                bot1Turn(bot1, deck);
            else if (turn == 2)
                bot2Turn(bot2, deck);
            else if (turn == 3)
                dealerTurn(dealer, deck);

            updateStats(stats, user, bot1, bot2, dealer);
            userView.updateBustOverlay();
            bot1View.updateBustOverlay();
            bot2View.updateBustOverlay();
            dealerView.updateBustOverlay();
        });
    }


    private void initButtons() {
        save  = new Button("Save Game");
        next  = new Button("Next Turn");
        hit   = new Button("Hit");
        stand = new Button("Stand");
        hit.setVisible(false);
        stand.setVisible(false);
        hit.setManaged(false);
        stand.setManaged(false);
        next.setDisable(true);
    }

    private String encodePlayer(Player p) {
        StringBuilder sb = new StringBuilder();

        boolean isAI = p instanceof PlayerAI;
        String type = isAI ? "AI" : "USER";

        sb.append(type).append(",")
        .append(p.getTurnID()).append(",")
        .append(p.getName()).append(",")
        .append(p.getMoney()).append(",")
        .append(p.getBet()).append(",")
        .append(p.getGameState()).append(",");

        int limit = -1;
        int dealerFlag = 0;

        if (isAI) {
            PlayerAI ai = (PlayerAI)p;
            limit = ai.getLimit();                
            dealerFlag = ai.isDealer() ? 1 : 0;
        }

        sb.append(limit).append(",")
        .append(dealerFlag);

        for (Card c : p.getHand()) {
            sb.append(",").append(encodeCard(c));  // rank-suit
        }

        return sb.toString();
    }


    private Player decodePlayer(String encoded) {
        String[] parts = encoded.split(",");
        if (parts.length < 8) return null;

        int idx = 0;

        String type = parts[idx++];
        int id = Integer.parseInt(parts[idx++]);
        String name = parts[idx++];
        int money = Integer.parseInt(parts[idx++]);
        int bet = Integer.parseInt(parts[idx++]);
        int gameState = Integer.parseInt(parts[idx++]);
        int limit = Integer.parseInt(parts[idx++]);
        int dealerFlag = Integer.parseInt(parts[idx++]);

        Player p;

        if (type.equals("AI")) {
            PlayerAI ai = new PlayerAI(limit, dealerFlag == 1, id);
            p = ai;
        } else {
            p = new User(id);
        }

        p.setName(name);
        p.setMoney(money);
        p.bet(bet);
        p.setGameState(gameState);

        p.getHand().clear();

        while (idx < parts.length) {
            Card c = decodeCard(parts[idx++]);
            if (c != null) p.getHand().add(c);
        }

        return p;
    }

}
