import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.stage.Stage;
import javafx.scene.*;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;

/*General Design Structure. 
 * Have The interface begin with the log in menu.
 * From there, users can either log in or click the button to create an account.
 * If they sign up, they will be taken to a sign up menu where they can create their accounts
*/
public class App extends Application {
        @Override
        public void start(Stage primaryStage){
                //Label label = new Label("Hello, JavaFX!");
                HBox hbox = new HBox(50);
                hbox.setPadding(new Insets(100));
                hbox.setAlignment(Pos.BOTTOM_CENTER);

                StackPane root = new StackPane();

                // Get screen dimensions for any device
                Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
                double length = screenBounds.getWidth();
                double width = screenBounds.getHeight();

                Scene scene = new Scene(hbox, length, width);

                Button signUpButton = new Button("Sign Up");
                        signUpButton.setPrefHeight(75);
                        signUpButton.setPrefWidth(200);
                        root.getChildren().addAll(signUpButton);

                Button logInButton = new Button("Log In");
                        logInButton.setPrefHeight(75);
                        logInButton.setPrefWidth(500);
                        root.getChildren().add(logInButton);

                hbox.getChildren().addAll(signUpButton, logInButton);

                // Set up and display the stage
                primaryStage.setTitle("CS 151 Project");
                primaryStage.setScene(scene);
                primaryStage.show();
        }
        public static void main(String[] args) {
                launch(args);
        }
}
