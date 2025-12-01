package snake;

import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.stage.Stage;

import javafx.geometry.Point2D;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.layout.StackPane;



public class SnakeGame {
    private Stage primaryStage;

    public SnakeGame(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void start() {
        // Sign up logic here
        Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
                double length = screenBounds.getWidth();
                double width = screenBounds.getHeight();
            
        System.out.println("Snake Game started.");
        Scene scene = new Scene(new Group(), length, width);

        primaryStage.setScene(scene);
        primaryStage.setTitle("Snake");
        primaryStage.show();
    }
}
