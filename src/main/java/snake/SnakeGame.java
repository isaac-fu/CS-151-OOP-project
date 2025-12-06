package snake;

import menu.GameType;
import menu.HighScoreManager;
import menu.MainMenu;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.stage.Stage;

import javafx.geometry.Point2D;
import java.util.ArrayList;
import java.util.List;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.net.URL;



public class SnakeGame {

    private Stage primaryStage;
    private static final int tile_size = 25;
    private static final int g_cols = 20;
    private static final int g_rows = 20;
    private static final int width = tile_size * g_cols;
    private static final int height = tile_size * g_rows;
    private Label score;
    private Label highScore;
    private Game game;
    private GraphicsContext graphics;
    private Label gameStatus;
    private MediaPlayer backgroundMusic;
    private String username;
    private GameType gameType;

    public void start(Stage primaryStage, String username, GameType gameType) {
        this.primaryStage = primaryStage;
        this.username = username;
        this.gameType = gameType;
        game = new Game(g_cols, g_rows);
        startMusic();
        Canvas canvas = new Canvas(width, height);
        graphics = canvas.getGraphicsContext2D();

        score = new Label();
        highScore = new Label();
        gameStatus = new Label();
        score.setTextFill(Color.WHITE);
        highScore.setTextFill(Color.WHITE);
        gameStatus.setTextFill(Color.WHITE);

        Button mainMenuButton = new Button("Main Menu");
        mainMenuButton.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        mainMenuButton.setFocusTraversable(false); 

        mainMenuButton.setOnAction(e -> {
            MainMenu menu = new MainMenu(primaryStage, username);
            menu.start();
        });


        HBox gamelog = new HBox(30, score, highScore, gameStatus, mainMenuButton);
        gamelog.setPadding(new Insets(15));
        gamelog.setStyle("-fx-background-color:rgb(7, 86, 14);");
        
        StackPane centerPane = new StackPane(canvas);
        BorderPane borderPane = new BorderPane();
        borderPane.setTop(gamelog);
        borderPane.setCenter(centerPane);

        Scene scene = new Scene(borderPane, width, height + 50);

        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case UP:
                    game.changeDirection(Directions.up);
                    break;
                case DOWN:
                    game.changeDirection(Directions.down);
                    break;
                case LEFT:
                    game.changeDirection(Directions.left);
                    break;
                case RIGHT:
                    game.changeDirection(Directions.right);
                    break;
                case ESCAPE:
                    if (!game.isGameOver()) {
                        game.pause();
                        updateStatus();
                        draw();
                    }
                    break;
                case ENTER:
                case SPACE:
                    if (game.isGameOver()) {
                        game.restart();
                        newLabels();
                        draw();
                    }
                    break;
                
                default:
                    break;
            }
        });

        primaryStage.setScene(scene);
        primaryStage.setTitle("Snake");
        primaryStage.show();
        newLabels();
        draw();

        AnimationTimer timer = new AnimationTimer() {
            public long lastTick = 0;

            @Override
            public void handle(long currentTick) {
                if (lastTick == 0) {
                    lastTick = currentTick;
                    return;
                }

                double speed = game.getSpeed();
                double timeInterval = 1200000000L / speed;

                if (!game.isPaused() && !game.isGameOver() && currentTick - lastTick >= timeInterval) {
                    game.updateGame();
                    newLabels();
                    draw();
                    lastTick = currentTick;
                }
            }
        };

        timer.start();
    }

    public void newLabels() {
        score.setText("Score: " + game.getScore());
        highScore.setText("High Score: " + game.getFinalScore());
        updateStatus();
    }

    public void updateStatus() {
        if (game.isGameOver()) {
            gameStatus.setText("Game Over - Press ENTER to restart");
        } else if (game.isPaused()) {
            gameStatus.setText("Paused");
        } else {
            gameStatus.setText("");
        }
    }

        public void draw() {
            graphics.setFill(Color.GREENYELLOW);
            graphics.fillRect(0, 0, width, height);
            graphics.setStroke(Color.YELLOWGREEN);
            graphics.setLineWidth(5);
            graphics.strokeRect(1, 1, width - 1, height - 1);
            graphics.setLineWidth(0.2);
            graphics.setStroke(Color.GREEN);
            for (int x = 1; x < g_cols; x++) {
                graphics.strokeLine(x * tile_size, 0, x * tile_size, height);
            }
            for (int y = 1; y < g_rows; y++) {
                graphics.strokeLine(0, y * tile_size, width, y * tile_size);
            }

            Point2D food = game.getFood();
            graphics.setFill(Color.RED);
            graphics.fillOval(
                (food.getX() * tile_size) + 2,
                (food.getY() * tile_size) + 2,
                tile_size - 5,
                tile_size - 5
            );

            List<Point2D> parts = game.getSnake().getSnakeParts();
            for (int i = 0; i < parts.size(); i++) {
                Point2D point = parts.get(i);
                if (i == 0) {
                    graphics.setFill(Color.color(0, 0, 1));
                } else {
                    graphics.setFill(Color.BLUE);
                }
                graphics.fillRect(
                    (point.getX() * tile_size) + 1,
                    (point.getY() * tile_size) + 1,
                    tile_size - 2,
                    tile_size - 2
                );
            }

        if (game.isPaused() && !game.isGameOver()) {
            graphics.setFill(Color.color(1, 1, 1, 0.9));
            graphics.setFont(new Font("", 50));
            graphics.fillText("Paused", (width / 2) - 75, height / 2);
        }

        if (game.isGameOver()) {
            graphics.setFill(Color.color(0, 0, 0, 0.5));
            graphics.fillRect(0, 0, width, height);
            graphics.setFill(Color.RED);
            graphics.setFont(new Font("", 50));
            graphics.fillText("GAME OVER", (width / 2) - 130, (height / 2) - 25);
            graphics.setFill(Color.WHITE);
            graphics.setFont(new Font("", 25));
            graphics.fillText("Final Score: " + game.getScore(), (width / 2) - 60, (height / 2) + 25);
            graphics.fillText("ENTER to restart", (width / 2) - 80, (height / 2) + 50);
            int finalScore = game.getFinalScore();
            HighScoreManager.updateHighScores(username, finalScore, GameType.SNAKE);
        }

    }

    private void startMusic() {
        URL resource = getClass().getResource("/audio/randombackgroundmusic.mp3");
        Media media = new Media(resource.toExternalForm());
        backgroundMusic = new MediaPlayer(media);
        backgroundMusic.setCycleCount(MediaPlayer.INDEFINITE);
        backgroundMusic.setVolume(0.1);
        backgroundMusic.play();
    }

    // public static void main(String[] args) {
    //     launch(args);
    // }

    // @Override
    // public void start(Stage primaryStage) throws Exception {
    //     // TODO Auto-generated method stub
    //     throw new UnsupportedOperationException("Unimplemented method 'start'");
    // }
}

