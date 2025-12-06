package snake;

import javafx.geometry.Point2D;
import menu.HighScoreManager;

import java.util.Random;

public class Game {

    private static final double initialSpeed = 3;
    private final int cols;
    private final int rows;

    private Snake snake;
    //private Direction Direction;
    private Directions direction;
    private Point2D food;
    private final Random random = new Random();
    private Directions wait;

    private boolean gameEnd = false;
    private boolean gamePause = false;

    private double speed = initialSpeed;
    private int score = 1000;
    private int finalScore = 1000;

    public Game(int cols, int rows) {
        this.cols = cols;
        this.rows = rows;
        this.snake = new Snake();
        newGame();
    }

    private void newGame() {
        gamePause = false;
        gameEnd = false;
        score = 1000;
        speed = initialSpeed;
        
        // create rectangle start area and randomize spawn
        int left = cols / 3;
        int right = (cols * 2) / 3;
        int top = rows / 3;
        int bottom = rows * 2 / 3;
        int startX = random.nextInt((right - left) + 1) + left;
        int startY = random.nextInt((bottom - top) + 1) + top;
        
        // randomize direction of spawn
        Directions[] directions = Directions.values();
        direction = directions[random.nextInt(directions.length)];
        wait = null;

        snake.resetSnake(new Point2D(startX, startY), direction);
        foodSpawn();
    }

    public void restart() {
        newGame();
    }

    public void updateGame() {
        if (gamePause || gameEnd) {
            return;
        }

        if (wait != null) {
            direction = wait;
            wait = null;
        }

        Point2D head = snake.getHead();
        Point2D newHead;

        switch (direction) {
            case up:
                newHead = head.add(0, -1);
                break;
            case down:
                newHead = head.add(0, 1);
                break;
            case left:
                newHead = head.add(-1, 0);
                break;
            case right:
                newHead = head.add(1, 0);
                break;
            default:
                newHead = head;
                break;
        }

        if (newHead.getX() < 0 || newHead.getX() >= cols || newHead.getY() < 0 || newHead.getY() >= rows) {
            gameOver();
            return;
        }

        if (snake.selfCollision(newHead)) {
            gameOver();
            return;
        }

        if (newHead.equals(food)) {
            snake.moveSnake(newHead, true);
            score += 1000;
            speed += 0.33;
            foodSpawn();

            if (score > finalScore) {
                finalScore = score;
            }
        } else {
            snake.moveSnake(newHead, false);
        }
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
    public int getScore() {
        return score;
    }

    public int getFinalScore() {
        return finalScore;
    }

    public double getSpeed() {
        return speed;
    }

    public boolean isPaused() {
        return gamePause;
    }

    public boolean isGameOver () {
        return gameEnd;
    }

    public void changeDirection (Directions dir) {
        if (gameEnd || gamePause) {
            return;
        }

        if(wait != null) {
            return;
        }

        if (direction == Directions.up && dir == Directions.down) {
            return;
        } else if (direction == Directions.down && dir == Directions.up) {
            return;
        } else if (direction == Directions.left && dir == Directions.right) {
            return;
        } else if (direction == Directions.right && dir == Directions.left) {
            return ;
        }

        wait = dir;
    }

    private void foodSpawn() {
        while (true) { 
            int x = random.nextInt(cols);
            int y = random.nextInt(rows);
            Point2D point = new Point2D(x, y);
            if (!snake.contains(point)) {
                food = point;
                return;
            }
        }
    }

    private void gameOver() {
        gameEnd = true;
        if (score > finalScore) {
            finalScore = score;
        }
    }


}
