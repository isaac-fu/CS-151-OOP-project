import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class BlackJack {
    private Stage primaryStage;

    public BlackJack(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void start() {
        // Sign up logic here
        Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
                double length = screenBounds.getWidth();
                double width = screenBounds.getHeight();
            
        System.out.println("Black Jack Game started.");
        Scene scene = new Scene(new Group(), length, width);

        primaryStage.setScene(scene);
        primaryStage.setTitle("Black Jack");
        primaryStage.show();
    }
}
