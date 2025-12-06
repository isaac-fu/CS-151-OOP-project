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
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Screen;
import javafx.stage.Stage;
import main.App;
import menu.MainMenu;
import snake.SnakeGame;
import menu.GameType;
import menu.HighScoreManager;

// missing: count score and high score
public class BlackJack {

    private final Stage primaryStage;
    private MainMenu menu;
    private int turn; // 0, 1, 2, 3 for each player
    public static int BLACKJACKHIGHSCORE = 1000; // initial 1000, 1000 for each win -> maybe in the future include money in score
    private int score = 1000;

    private Player dealer, user, bot1, bot2;
    private Deck deck;

    private PlayerView dealerView, userView, bot1View, bot2View;

    private Button save, next, hit, stand;
    private TextField betField;
    private Button betButton;
    private Text betText, scoreText;
    private String username;
    private GameType type;

    private boolean revealDealer = false;
  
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
        scene.setFill(Color.WHITE);

        // --- TITLE ("BlackJack") ---
        Text tBlack = new Text("Black");
        tBlack.setFill(Color.BLACK);
        tBlack.setStyle("-fx-font-size: 64px; -fx-font-weight: bold;");

        Text tJack = new Text("Jack");
        tJack.setFill(Color.RED);
        tJack.setStyle("-fx-font-size: 64px; -fx-font-weight: bold;");

        TextFlow title = new TextFlow(tBlack, tJack);

        // Ensure title width = actual text width
        title.setPrefWidth(Region.USE_COMPUTED_SIZE);
        title.setMinWidth(Region.USE_PREF_SIZE);
        title.setMaxWidth(Region.USE_PREF_SIZE);

        root.getChildren().add(title);

        // Center title horizontally
        title.layoutXProperty().bind(
            Bindings.createDoubleBinding(
                () -> (scene.getWidth() - title.getBoundsInLocal().getWidth()) / 2,
                scene.widthProperty(),
                title.boundsInLocalProperty()
            )
        );
        // Vertical placement
        title.layoutYProperty().bind(
            scene.heightProperty().divide(2).subtract(180)
        );

        // --- NEW GAME BUTTON ---
        Button newGameButton = new Button("New Game");
        newGameButton.setPrefWidth(200);
        newGameButton.setPrefHeight(40);

        root.getChildren().add(newGameButton);

        newGameButton.layoutXProperty().bind(
            scene.widthProperty().divide(2).subtract(newGameButton.prefWidthProperty().divide(2))
        );
        newGameButton.layoutYProperty().bind(
            scene.heightProperty().divide(2).subtract(20)
        );

        // --- LOAD GAME BUTTON (5px gap) ---
        Button loadGameButton = new Button("Load Game");
        loadGameButton.setPrefWidth(200);
        loadGameButton.setPrefHeight(40);
    
        root.getChildren().add(loadGameButton);

        
        // New Y = newGameButtonY + height + 5
        loadGameButton.layoutYProperty().bind(
            newGameButton.layoutYProperty().add(40 + 5)
        );
        loadGameButton.layoutXProperty().bind(
            scene.widthProperty().divide(2).subtract(loadGameButton.prefWidthProperty().divide(2))
        );

        // --- SAVE INPUT FIELD ---
        TextField saveInput = new TextField();
        saveInput.setPromptText("Paste save string here");
        saveInput.setVisible(false);
        saveInput.setManaged(false);
        root.getChildren().add(saveInput);

        saveInput.layoutXProperty().bind(
            scene.widthProperty().divide(2).subtract(saveInput.widthProperty().divide(2))
        );
        saveInput.layoutYProperty().bind(
            loadGameButton.layoutYProperty().add(50)
        );

        // --- LOAD CONFIRM BUTTON ---
        Button loadConfirmButton = new Button("Start Loaded Game");
        loadConfirmButton.setVisible(false);
        loadConfirmButton.setManaged(false);
        root.getChildren().add(loadConfirmButton);

        loadConfirmButton.layoutXProperty().bind(
            scene.widthProperty().divide(2).subtract(loadConfirmButton.widthProperty().divide(2))
        );
        loadConfirmButton.layoutYProperty().bind(
            saveInput.layoutYProperty().add(40)
        );

        // --- BUTTON LOGIC ---
        newGameButton.setOnAction(e -> {
            root.getChildren().clear();
            startGame(scene, root);
        });

        loadGameButton.setOnAction(e -> {
            saveInput.setVisible(true);
            saveInput.setManaged(true);
            loadConfirmButton.setVisible(true);
            loadConfirmButton.setManaged(true);
        });

        loadConfirmButton.setOnAction(e -> {
            String saveString = saveInput.getText();
            if (saveString == null || saveString.isEmpty()) return;
            root.getChildren().clear();
            loadGameFromSaveString(saveString, scene, root);
        });

        createMainMenuButton(scene, root);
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

        revealDealer = false;

        setupGameUIAfterPlayers(scene, root);
    }

    private void startNewRound() {
        revealDealer = false;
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

        dealerView.resetForNewRound();

        // reset overlays + money text
        updateAllStatuses(userView, bot2View, bot1View, dealerView);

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

    private void userTurn(Button hit, Button stand, Player user, PlayerView userView) {
        hit.setVisible(true);
        stand.setVisible(true);
        hit.setManaged(true);
        stand.setManaged(true);
        User p = (User)user;

        hit.setOnAction(e -> {
            p.hit(deck);
            userView.updateBustOverlay();
            hideButtons(hit, stand);
            ++turn;
        });

        stand.setOnAction(e -> {
            p.stand();
            hideButtons(hit, stand);
            ++turn;
        });
    }


    private void bot1Turn(Player bot1, Deck deck) {
        System.out.println("bot 1 turn");
        PlayerAI p = (PlayerAI)bot1;
        p.playTurn(deck);
    }

    private void bot2Turn(Player bot2, Deck deck) {
        System.out.println("bot 2 turn");
        PlayerAI p = (PlayerAI)bot2;
        p.playTurn(deck);
    }

    private void dealerTurn(Player dealer, Deck deck) {
        System.out.println("dealer turn");
        PlayerAI p = (PlayerAI)dealer;
        p.playTurn(deck);
    }

    public int getTurn() {
        return turn;
    }

    private void hideButtons(Button hit, Button stand) {
        hit.setVisible(false);
        hit.setManaged(false);
        stand.setVisible(false);
        stand.setManaged(false);
    }

    private boolean gameIsOver(Player p1, Player p2, Player p3, Player dealer) {
        return p1.getGameState() != 0 && p2.getGameState() != 0 && p3.getGameState() != 0 && dealer.getGameState() != 0 ? true : false;
    }

    // only includes players
    private List<Player> getWinners(Player p1, Player p2, Player p3, Player dealer) {
        List<Player> winners = new ArrayList<>();

        if (dealer.getGameState() == 3) {
            if (p1.getGameState() != 3) winners.add(p1);
            if (p2.getGameState() != 3) winners.add(p2);
            if (p3.getGameState() != 3) winners.add(p3);
        } else if (dealer.getGameState() == 2) {
            if (p1.getGameState() == 2) winners.add(p1);
            if (p2.getGameState() == 2) winners.add(p2);
            if (p3.getGameState() == 2) winners.add(p3);
        } else { // stand case
            int dealerVal = dealer.getHandTotal();

            if (p1.getGameState() != 3 && p1.getHandTotal() >= dealerVal && p1.getHandTotal() <= 21)
                winners.add(p1);
            if (p2.getGameState() != 3 && p2.getHandTotal() >= dealerVal && p2.getHandTotal() <= 21)
                winners.add(p2);
            if (p3.getGameState() != 3 && p3.getHandTotal() >= dealerVal && p3.getHandTotal() <= 21)
                winners.add(p3);
        }

        for (Player p : winners)
            p.setGameState(2);
        return winners;
    }


    // only includes players
    private List<Player> getLosers(Player p1, Player p2, Player p3, Player dealer) {
        List<Player> losers = new ArrayList<>();

        if (dealer.getGameState() == 3) {
            if (p1.getGameState() == 3) losers.add(p1);
            if (p2.getGameState() == 3) losers.add(p2);
            if (p3.getGameState() == 3) losers.add(p3);
        } else if (dealer.getGameState() == 2) {
            if (p1.getGameState() != 2) losers.add(p1);
            if (p2.getGameState() != 2) losers.add(p2);
            if (p3.getGameState() != 2) losers.add(p3);
        } else { // stand case 
            int dealerVal = dealer.getHandTotal();

            if (p1.getGameState() == 3 || p1.getHandTotal() < dealerVal)
                losers.add(p1);
            if (p2.getGameState() == 3 || p2.getHandTotal() < dealerVal)
                losers.add(p2);
            if (p3.getGameState() == 3 || p3.getHandTotal() < dealerVal)
                losers.add(p3);
        }

        for (Player p : losers)
            p.setGameState(3);
        return losers;
    }

    private String encodeCard(Card c) {
        return c.getRank() + "-" + c.getSuit();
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
        StringBuilder sb = new StringBuilder();
        sb.append(turn).append("|");
        sb.append(score).append("|");
        sb.append(encodePlayer(user)).append("|");
        sb.append(encodePlayer(bot1)).append("|");
        sb.append(encodePlayer(bot2)).append("|");
        sb.append(encodePlayer(dealer));
        return sb.toString();
    }


    private void loadGameFromSaveString(String saveString, Scene scene, Group root) {
        try {
            // turn|score|user|bot1|bot2|dealer
            String[] chunks = saveString.split("\\|");
            if (chunks.length != 6) {
                startGame(scene, root);
                return;
            }

            this.turn = Integer.parseInt(chunks[0]);
            this.score = Integer.parseInt(chunks[1]);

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
            user   = decodePlayer(chunks[2]); // turnID 0
            bot1   = decodePlayer(chunks[3]); // turnID 1
            bot2   = decodePlayer(chunks[4]); // turnID 2
            dealer = decodePlayer(chunks[5]); // turnID 3 (AI with isDealer=1)

            // basic safety: if any decode failed, fall back to new game
            if (user == null || bot1 == null || bot2 == null || dealer == null) {
                startGame(scene, root);
                return;
            }

            deck = new Deck();
            deck.shuffle(); // you could extend save format later to include deck too

            revealDealer = false;
            setupGameUIAfterPlayers(scene, root);

        } catch (Exception ex) {
            ex.printStackTrace();
            startGame(scene, root);
        }
    }

    private void setupGameUIAfterPlayers(Scene scene, Group root) {

        scoreText = new Text();
        scoreText.setText("Score: " + score);
        scoreText.setFill(Color.BLACK);
        scoreText.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        // Position top left with a small margin
        scoreText.setX(20);
        scoreText.setY(40);

        dealerView = new PlayerView(dealer, scene, this);
        userView   = new PlayerView(user, scene, this);
        bot1View   = new PlayerView(bot1, scene, this);
        bot2View   = new PlayerView(bot2, scene, this);

        save.setOnAction(e -> {
            String saveString = buildSaveString();
            showSaveDialog(saveString);
            this.start();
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
        root.getChildren().addAll(scoreText, save, next, hit, stand, betField, betButton, betText);

        createMainMenuButton(scene, root);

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

            updateAllStatuses(userView, bot2View, bot1View, dealerView);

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
                bot1.bet((int)(Math.random() * 201) + 100);
                bot2.bet((int)(Math.random() * 201) + 100);

                updateAllStatuses(userView, bot2View, bot1View, dealerView);;

                betField.setVisible(false);
                betField.setManaged(false);
                betButton.setVisible(false);
                betButton.setManaged(false);
                betText.setVisible(false);
                betText.setManaged(false);

                dealInitialHands(user, bot1, bot2, dealer, deck);

                userView.showInfo();
                bot1View.showInfo();
                bot2View.showInfo();
                dealerView.showInfo();

                next.setDisable(false);
            });
        }

        next.setOnAction(e -> {
            if (gameIsOver(user, bot1, bot2, dealer) || dealer.getGameState() == 2 || dealer.getGameState() == 3) {
                if (!revealDealer) {
                    dealerView.revealHoleCard();
                    updateAllStatuses(userView, bot2View, bot1View, dealerView);
                    revealDealer = true;
                    return;
                } else {
                    for (Player winner : getWinners(user, bot1, bot2, dealer))
                        winner.claimBet();
                    for (Player loser : getLosers(user, bot1, bot2, dealer))
                        loser.claimBet();

                    updateAllStatuses(userView, bot2View, bot1View, dealerView);
                    if (user.getGameState() == 2)
                        score += 1000;
                    int currentMoney = user.getMoney();
                    BLACKJACKHIGHSCORE = Math.max(currentMoney, BLACKJACKHIGHSCORE);
                    scoreText.setText("Score: " + score);

                    HighScoreManager.updateHighScores(username, BLACKJACKHIGHSCORE, GameType.BLACKJACK);

                    System.out.println("Round over");

                    if (user.getMoney() <= 0) {
                        showGameOverScreen(scene, root);
                        return;
                    }

                    startNewRound();
                    return;
                }
            }

            updateAllStatuses(userView, bot2View, bot1View, dealerView);

            for (int i = 0; i < 4; i++) {

                if (turn == 0 && (user.getGameState() == 0 || user.getGameState() == 2)) {
                    userTurn(hit, stand, user, userView);
                    return;
                }

                if (turn == 1 && (bot1.getGameState() == 0 || bot1.getGameState() == 2)) {
                    bot1Turn(bot1, deck);
                    updateAllStatuses(userView, bot2View, bot1View, dealerView);

                    turn = (turn + 1) % 4;
                    return;
                }

                if (turn == 2 && (bot2.getGameState() == 0 || bot2.getGameState() == 2)) {
                    bot2Turn(bot2, deck);
                    updateAllStatuses(userView, bot2View, bot1View, dealerView);

                    turn = (turn + 1) % 4;
                    return;
                }

                if (turn == 3 && (dealer.getGameState() == 0 || dealer.getGameState() == 2)) {
                    dealerTurn(dealer, deck);
                    updateAllStatuses(userView, bot2View, bot1View, dealerView);

                    turn = (turn + 1) % 4;
                    return;
                }

                turn = (turn + 1) % 4;
            }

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

    private void updateAllStatuses(PlayerView p1, PlayerView p2, PlayerView p3, PlayerView dealer) {
        p1.updateStatus();
        p2.updateStatus();
        p3.updateStatus();
        dealer.updateStatus();
    }

    private void showGameOverScreen(Scene scene, Group root) {
        root.getChildren().clear();
        scene.setFill(Color.WHITE);

        Text title = new Text("Game Over");
        title.setFill(Color.BLACK);
        title.setStyle("-fx-font-size: 64px; -fx-font-weight: bold;");

        Text subtitle = new Text("You ran out of money. The casino kicked you out.");
        subtitle.setFill(Color.BLACK);
        subtitle.setStyle("-fx-font-size: 24px;");

        Button backButton = new Button("Back to Blackjack Menu");

        root.getChildren().addAll(title, subtitle, backButton);

        createMainMenuButton(scene, root);

        // --- TRUE HORIZONTAL CENTERING FOR TITLE ---
        title.layoutXProperty().bind(
            Bindings.createDoubleBinding(
                () -> (scene.getWidth() - title.getBoundsInLocal().getWidth()) / 2,
                scene.widthProperty(),
                title.boundsInLocalProperty()
            )
        );
        title.layoutYProperty().bind(
            scene.heightProperty().divide(2).subtract(100)
        );

        // --- TRUE HORIZONTAL CENTERING FOR SUBTITLE ---
        subtitle.layoutXProperty().bind(
            Bindings.createDoubleBinding(
                () -> (scene.getWidth() - subtitle.getBoundsInLocal().getWidth()) / 2,
                scene.widthProperty(),
                subtitle.boundsInLocalProperty()
            )
        );
        subtitle.layoutYProperty().bind(
            scene.heightProperty().divide(2).subtract(40)
        );

        // --- CENTER BUTTON ---
        backButton.layoutXProperty().bind(
            scene.widthProperty().divide(2).subtract(backButton.widthProperty().divide(2))
        );
        backButton.layoutYProperty().bind(
            scene.heightProperty().divide(2).add(20)
        );

        backButton.setOnAction(e -> showTitleScreen(scene, root));
    }

        private Button createMainMenuButton(Scene scene, Group root) {
        Button mainMenuButton = new Button("Main Menu");
        mainMenuButton.setPrefWidth(150);
        mainMenuButton.setPrefHeight(40);
        mainMenuButton.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        mainMenuButton.setLayoutX(10);
        mainMenuButton.setLayoutY(10);

        mainMenuButton.setOnAction(e -> {
            menu.start();
        });

        root.getChildren().add(mainMenuButton);
        return mainMenuButton;
    }

}
