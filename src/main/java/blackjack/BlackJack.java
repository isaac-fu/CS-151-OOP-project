package blackjack;

import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Screen;
import javafx.stage.Stage;
import menu.MainMenu;
import snake.SnakeGame;

public class BlackJack {

    private final Stage primaryStage;
    private MainMenu menu;
    private int turn; // 0, 1, 2, 3 for each player

    public BlackJack(Stage primaryStage, MainMenu main, String saveState) { // from MainMenu, add saveState string to menu
        this.primaryStage = primaryStage;
        menu = main;
    }

    public void start() {
        // Get screen bounds
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        double screenWidth = screenBounds.getWidth();
        double screenHeight = screenBounds.getHeight();

        System.out.println("Black Jack Game started.");

        // Root group for the scene
        Group root = new Group();
        Scene scene = new Scene(root, screenWidth, screenHeight);

        primaryStage.setScene(scene);
        primaryStage.setTitle("Black Jack");
        primaryStage.show();

        startGame(scene, root);
    }

    private void startGame(Scene scene, Group root) {

        Button save = new Button("Save Game");
        Button next = new Button("Next Turn");
        Button hit = new Button("Hit");
        Button stand = new Button("Stand");
        hit.setVisible(false);
        stand.setVisible(false);
        hit.setManaged(false);
        stand.setManaged(false);

        save.addEventHandler(MouseEvent.MOUSE_CLICKED, e ->  {  
            menu.saveBJ("");
            menu.start();
        });

        // create players (logic)
        Player dealer = new PlayerAI(17, true);
        Player user = new User();
        Player bot1 = new PlayerAI(16, false);
        Player bot2 = new PlayerAI(16, false);

        Deck deck = new Deck();
        deck.shuffle();

        Text stats = new Text();
        stats.setWrappingWidth(200);
        stats.setY(100);
        
        // create views (UI)
        PlayerView dealerView = new PlayerView(dealer, scene);
        PlayerView userView = new PlayerView(user, scene);
        PlayerView bot1View = new PlayerView(bot1, scene);
        PlayerView bot2View = new PlayerView(bot2, scene);

        user.getHand().add(deck.drawCard());
        user.getHand().add(deck.drawCard());
        bot1.getHand().add(deck.drawCard());
        bot1.getHand().add(deck.drawCard());
        bot2.getHand().add(deck.drawCard());
        bot2.getHand().add(deck.drawCard());
        dealer.getHand().add(deck.drawCard());
        dealer.getHand().add(deck.drawCard());

        initializeGroupPositions(dealerView.getHandGroup(), userView.getHandGroup(), bot1View.getHandGroup(), bot2View.getHandGroup(), scene);
        initializeButtons(save, next, hit, stand, scene, userView.getHandGroup());

        next.setOnAction(e -> {
            if (turn == 0 && user.getGameState() == 0)
                userTurn(user, deck, hit, stand, stats, bot1, bot2, dealer);
            else if (turn == 1 && bot1.getGameState() == 0)
                bot1Turn(bot1, deck);
            else if (turn == 2 && bot2.getGameState() == 0)
                bot2Turn(bot2, deck);
            else if (turn == 3 && dealer.getGameState() == 0)
                dealerTurn(dealer, deck);

            updateStats(stats, user, bot1, bot2, dealer);
        });

        // Add all elements
        root.getChildren().addAll(dealerView.getHandGroup(), userView.getHandGroup(), bot1View.getHandGroup(), bot2View.getHandGroup());
        root.getChildren().addAll(save, next, stats, hit, stand);
       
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

    private void userTurn(Player user, Deck deck, Button hit, Button stand, Text stats, Player bot1, Player bot2, Player dealer) {
        hit.setVisible(true);
        stand.setVisible(true);
        hit.setManaged(true);
        stand.setManaged(true);
        User p = (User)user;

        hit.setOnAction(e -> {
            p.hit(deck);
            updateStats(stats, user, bot1, bot2, dealer);
            hideButtons(hit, stand);
            turn++;
        });

        stand.setOnAction(e -> {
            p.stand();
            updateStats(stats, user, bot1, bot2, dealer);
            hideButtons(hit, stand);
            turn++;
        });
    }


    private void bot1Turn(Player bot1, Deck deck) {
        System.out.println("bot 1 turn");
        PlayerAI p = (PlayerAI)bot1;
        p.playTurn(deck);
        ++turn;
    }

    private void bot2Turn(Player bot2, Deck deck) {
        System.out.println("bot 2 turn");
        PlayerAI p = (PlayerAI)bot2;
        p.playTurn(deck);
        ++turn;
    }

    private void dealerTurn(Player dealer, Deck deck) {
        System.out.println("dealer turn");
        PlayerAI p = (PlayerAI)dealer;
        p.playTurn(deck);
        turn = 0;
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
}
