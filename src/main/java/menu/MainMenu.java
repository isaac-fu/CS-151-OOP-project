package menu;
import main.App;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

import blackjack.BlackJack;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Screen;
import javafx.stage.Stage;
import snake.SnakeGame;

public class MainMenu {
    private Stage primaryStage;
    private String blackjack;
    private String username;

    private String snake1 = "0";
    private String snake2 = "0";
    private String snake3 = "0";
    private String snake4 = "0";
    private String snake5 = "0";

    private String bj1 = "0";
    private String bj2 = "0";
    private String bj3 = "0";
    private String bj4 = "0";
    private String bj5 = "0";

    public MainMenu(Stage primaryStage, String username) {
        this.primaryStage = primaryStage;
        this.username = username;
    }

    public void start() {
        // Main menu logic here
        double length = Screen.getPrimary().getVisualBounds().getWidth();
        double width = Screen.getPrimary().getVisualBounds().getHeight();

        Rectangle background = new Rectangle(length, width);
        background.setFill(javafx.scene.paint.Color.LIGHTBLUE);
            
        Text title = new Text("Main Menu");
        title.setStyle("-fx-font-size: 128px; -fx-text-alignment:center; -fx-font-weight: bold;");
        title.setTranslateX(length / 2 - 325);
        title.setTranslateY(125);

        Group group = new Group();

        Button mainMenuButton = new Button("Main Menu");
                        mainMenuButton.setPrefHeight(40);
                        mainMenuButton.setPrefWidth(100);
    
                        mainMenuButton.setTranslateX(length/2 - 100);
                        mainMenuButton.setTranslateY(-200);

        Scene scene = new Scene(group, length, width);


        Button snakeGameButton = new Button("Play Snake");
        snakeGameButton.setPrefHeight(100);
        snakeGameButton.setPrefWidth(300);
        snakeGameButton.setLayoutX(length/2 - 125);
        snakeGameButton.setStyle("-fx-font-size: 24px; -fx-text-alignment:center; -fx-font-weight: bold;");
        snakeGameButton.setLayoutY(750);

        Button blackJackGameButton = new Button("Play BlackJack");
        blackJackGameButton.setPrefHeight(100);
        blackJackGameButton.setPrefWidth(300);
        blackJackGameButton.setLayoutX(length/2 - 125);
        blackJackGameButton.setLayoutY(400);
        blackJackGameButton.setStyle("-fx-font-size: 24px; -fx-text-alignment:center; -fx-font-weight: bold;");

        Button startMenuButton = new Button("Log Out");
                        startMenuButton.setPrefHeight(80);
                        startMenuButton.setPrefWidth(200);
                        startMenuButton.setTranslateX(0);
                        startMenuButton.setTranslateY(width-100);
                        startMenuButton.setStyle("-fx-font-size: 24px; -fx-text-alignment:center; -fx-font-weight: bold;");

        startMenuButton.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_CLICKED, e ->{
                        App app = new App(primaryStage);
                        app.start(primaryStage);
                });


        File file = new File(System.getProperty("user.dir"), "src/main/resources/high_scores.txt");

        try (BufferedReader br = new BufferedReader(new FileReader(file))){
            String line;
            while((line = br.readLine()) != null){
                String[] credentials = line.split(",");
                if (credentials[0].equals(username)) {
                    // SNAKE scores
                    String snake1 = credentials[1].trim();
                    String snake2 = credentials[2].trim();
                    String snake3 = credentials[3].trim();
                    String snake4 = credentials[4].trim();
                    String snake5 = credentials[5].trim();

                    // BLACKJACK scores
                    String bj1 = credentials[6].trim();
                    String bj2 = credentials[7].trim();
                    String bj3 = credentials[8].trim();
                    String bj4 = credentials[9].trim();
                    String bj5 = credentials[10].trim();

                    this.snake1 = snake1;
                    this.snake2 = snake2;   
                    this.snake3 = snake3;
                    this.snake4 = snake4;
                    this.snake5 = snake5;

                    this.bj1 = bj1;
                    this.bj2 = bj2;
                    this.bj3 = bj3;
                    this.bj4 = bj4;
                    this.bj5 = bj5;


                    break;
                }
            }

        }catch(Exception ex){
            ex.printStackTrace();

        }

        Text blackjackScore = new Text("Blackjack High Scores:\n1. " + bj1 + "\n2. " + bj2 + "\n3. " + bj3 + "\n4. " + bj4 + "\n5. " + bj5);
                    blackjackScore.setStyle("-fx-font-size: 24px; -fx-text-alignment:center; -fx-font-weight: bold;");
                    blackjackScore.setTranslateX(length/2 -100);
                    blackjackScore.setTranslateY(200);
                    
        Text snakeScore = new Text("Snake High Scores:\n1. " + snake1 + "\n2. " + snake2 + "\n3. " + snake3 + "\n4. " + snake4 + "\n5. " + snake5);
                    snakeScore.setStyle("-fx-font-size: 24px; -fx-text-alignment:center; -fx-font-weight: bold;");
                    snakeScore.setTranslateX(length/2 - 100);
                    snakeScore.setTranslateY(550);

        group.getChildren().addAll(background, title, snakeScore, blackjackScore, snakeGameButton, blackJackGameButton, startMenuButton);

        snakeGameButton.addEventHandler(MouseEvent.MOUSE_CLICKED, e ->  {
            System.out.println("Snake Game Button Clicked");
            // Call Snake class hzere
            SnakeGame snake = new SnakeGame();
            snake.start(primaryStage,username,GameType.SNAKE);

        });

        blackJackGameButton.addEventHandler(MouseEvent.MOUSE_CLICKED, e ->  {
            System.out.println("Black Jack Button Clicked");
            // Call Black Jack class here
            BlackJack blackJack = new BlackJack(primaryStage, this, username, GameType.BLACKJACK);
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
