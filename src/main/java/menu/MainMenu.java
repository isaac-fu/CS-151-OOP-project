package menu;
import blackjack.BlackJack;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import snake.SnakeGame;

public class MainMenu {
    private Stage primaryStage;
    private String blackjack;

    public MainMenu(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void start() {
        // Main menu logic here
        Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
                double length = screenBounds.getWidth();
                double width = screenBounds.getHeight();
            
        System.out.println("Main Menu page");
        Group group = new Group();
        Scene scene = new Scene(group, length, width);

        Button snakeGameButton = new Button("Play Snake");
        snakeGameButton.setLayoutX(400);
        snakeGameButton.setLayoutY(200);

        Button blackJackGameButton = new Button("Play BlackJack");
        blackJackGameButton.setLayoutX(600);
        blackJackGameButton.setLayoutY(200);



        group.getChildren().addAll(snakeGameButton, blackJackGameButton);

        snakeGameButton.addEventHandler(MouseEvent.MOUSE_CLICKED, e ->  {
            System.out.println("Snake Game Button Clicked");
            // Call Snake class hzere
            SnakeGame snake = new SnakeGame(primaryStage);
            snake.start();

        });

        blackJackGameButton.addEventHandler(MouseEvent.MOUSE_CLICKED, e ->  {
            System.out.println("Black Jack Button Clicked");
            // Call Black Jack class here
            BlackJack blackJack = new BlackJack(primaryStage, this, blackjack);
            blackJack.start();
            
        });

        


        primaryStage.setScene(scene);
        primaryStage.setTitle("Main Menu");
        primaryStage.show();
    }

    public void saveBJ(String save) {
        blackjack = save;
    }
}
