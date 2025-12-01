package blackjack;

import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Screen;
import javafx.stage.Stage;
import menu.MainMenu;
import snake.SnakeGame;

public class BlackJack {

    private final Stage primaryStage;
    private MainMenu menu;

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

        // Create rectangles (card shapes)
        Rectangle dealer = new Rectangle();
        Rectangle user = new Rectangle();
        Rectangle bot1 = new Rectangle();
        Rectangle bot2 = new Rectangle();
        Button save = new Button("Save Game");
        Button next = new Button("Next Turn");

        save.addEventHandler(MouseEvent.MOUSE_CLICKED, e ->  {  
            menu.saveBJ("");
            menu.start();
        });

        next.addEventHandler(MouseEvent.MOUSE_CLICKED, e ->  {
            
        });

        initializeButtons(save, next, scene);
        initializeRects(dealer, user, bot1, bot2, scene);

        // Add all elements
        root.getChildren().addAll(dealer, user, bot1, bot2, save, next);
       
    }

    private void styleAsCard(Rectangle card) {
        card.setFill(Color.WHITE);
        card.setStroke(Color.BLACK);
        card.setStrokeWidth(2);
        card.setArcWidth(20);
        card.setArcHeight(20);
    }

    private void initializeRects(Rectangle dealer, Rectangle user, Rectangle bot1, Rectangle bot2, Scene scene) {

        double cardWidthPercent = 0.08; // card width relative to screen
        double cardAspectRatio = 3.5 / 2.5; // height/width ratio for playing cards

        // format them into card-like shapes, including color and rounded corners
        styleAsCard(dealer);
        styleAsCard(user);
        styleAsCard(bot1);
        styleAsCard(bot2);

        // use bind to make sizings and position relative to screen size
        dealer.widthProperty().bind(scene.widthProperty().multiply(cardWidthPercent));
        user.widthProperty().bind(scene.widthProperty().multiply(cardWidthPercent));
        bot1.widthProperty().bind(scene.widthProperty().multiply(cardWidthPercent));
        bot2.widthProperty().bind(scene.widthProperty().multiply(cardWidthPercent));

        dealer.heightProperty().bind(dealer.widthProperty().multiply(cardAspectRatio));
        user.heightProperty().bind(user.widthProperty().multiply(cardAspectRatio));
        bot1.heightProperty().bind(bot1.widthProperty().multiply(cardAspectRatio));
        bot2.heightProperty().bind(bot2.widthProperty().multiply(cardAspectRatio));

        dealer.xProperty().bind(scene.widthProperty().divide(2).subtract(dealer.widthProperty().divide(2)));
        dealer.yProperty().bind(scene.heightProperty().multiply(0.05));

        user.xProperty().bind(scene.widthProperty().multiply(0.2).subtract(user.widthProperty().divide(2)));
        user.yProperty().bind(scene.heightProperty().multiply(0.75));

        bot1.xProperty().bind(scene.widthProperty().divide(2).subtract(bot1.widthProperty().divide(2)));
        bot1.yProperty().bind(scene.heightProperty().multiply(0.75));

        bot2.xProperty().bind(scene.widthProperty().multiply(0.8).subtract(bot2.widthProperty().divide(2)));
        bot2.yProperty().bind(scene.heightProperty().multiply(0.75));
    }



    private void initializeButtons(Button save, Button next, Scene scene) {
        // Save button → middle-left
        save.layoutXProperty().bind(scene.widthProperty().multiply(0.15));
        save.layoutYProperty().bind(scene.heightProperty().divide(2).subtract(save.heightProperty().divide(2)));

        // Next button → middle-right
        next.layoutXProperty().bind(scene.widthProperty().multiply(0.85).subtract(next.widthProperty().divide(2)));
        next.layoutYProperty().bind(scene.heightProperty().divide(2).subtract(next.heightProperty().divide(2)));

    }
}
