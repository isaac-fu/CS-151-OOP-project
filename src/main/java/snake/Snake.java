package snake;

import javafx.geometry.Point2D;
import java.util.List;
import java.util.ArrayList;

public class Snake {
    private final List<Point2D> snakeParts = new ArrayList<>();

    public void resetSnake(Point2D head, Directions direction) {
        snakeParts.clear();
        snakeParts.add(head);
        
        // create snake facing in specific direction
        for (int i = 1; i < 3; i++) {
            Point2D next;
            switch (direction) {
                case right: 
                    next = new Point2D(head.getX() - i, head.getY());
                    break;
                case left:
                    next = new Point2D(head.getX() + i, head.getY());
                    break;
                case down:
                    next = new Point2D(head.getX(), head.getY() - i);
                    break;
                case up:
                    next = new Point2D(head.getX(), head.getY() + i);
                    break;
                default:
                    next = head;
                    break;
            }
            snakeParts.add(next);
        }
    }

    
    public void moveSnake(Point2D newHead, boolean expand) {
        snakeParts.add(0, newHead);
        snakeParts.remove(snakeParts.size() - 1);
    }

    public void growSnake(Point2D newHead) {
        snakeParts.add(0, newHead);
    }

    // check if snake ever collides with itself
    public boolean selfCollision(Point2D newHead) {
        for (int i = 0; i < snakeParts.size() - 1; i++) {
            if (snakeParts.get(i).equals(newHead)) {
                return true;
            }
        }
        return false;
    }

    public boolean contains(Point2D part) {
        for (Point2D p : snakeParts) {
            if (p.equals(part)) {
                return true;
            }
        }
        return false;
    }

    public Point2D getHead() {
        return snakeParts.get(0);
    }

    public List<Point2D> getSnakeParts() {
        return snakeParts;
    }
    
}
