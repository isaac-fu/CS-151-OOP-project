package snake;

import javafx.geometry.Point2D;
import java.util.Random;

public class Game {

    private static final double initialSpeed = 3;
    private static final double speedInc = 0.5;
    private final int cols;
    private final int rows;

    private Snake snake;
    //private Direction Direction;
    private Point2D food;
    private final Random random = new Random();

    private boolean gameEnd = false;
    private boolean gamePause = false;

    private double speed = initialSpeed;
    private int score = 0;
    private int finalScore = 0;

    private void newGame() {
        gamePause = false;
        gameEnd = false;
        score = 0;
        speed = initialSpeed;

        
    }

    public Game(int cols, int rows) {
        this.cols = cols;
        this.rows = rows;
        this.snake = new Snake();

    }

    public void restart() {
        newGame();
    }

    public void updateGame() {

    }
    
    public Snake getSnake() {
        return snake;
    }

    public void pause() {
        if (!gameEnd) { 
            gamePause = !gamePause;
        }
    }

    public Point2D getFood() { 
        return food;
    }

    //public boolean 

    private void gameOver() {
        gameEnd = true;
        if (score > finalScore) {
            finalScore = score;
        }
    }
}
