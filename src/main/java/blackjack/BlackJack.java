package blackjack;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class BlackJack {
    // brainstorm
    // no timer, turn based, maybe add animations if feeling ambitious, single player
    // icons for cards
    // everyone starts with maybe $500?
    // cases:
    // case 1 - user has money -> keep playing
    // case 2 - user has no money -> game over
    // case 3 - user quits -> save state or fully quit?

    private Stage primaryStage;
    private String saveState;
    // int var round can probably be stored in methods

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

    // starts a round of Blackjack
    private void startGame() {

    }

    private void exit() {

    } 

    private void save() {

    }

    private void loadSave(String save) {
        
    }
}
