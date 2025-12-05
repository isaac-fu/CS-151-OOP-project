package menu;
import javafx.geometry.Insets;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class SignUp {
    private Stage primaryStage;

    public SignUp(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void start() {
        // Sign up logic here
        GridPane root = new GridPane();
                root.setHgap(5);
                root.setVgap(10);

                root.setPadding(new Insets(100));

                // Get screen dimensions for any device
                Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
                double length = screenBounds.getWidth();
                double width = screenBounds.getHeight();

                Text user =  new Text("Username");
                Text pass =  new Text("Password");

                TextField usernameField = new TextField();
                usernameField.setPrefHeight(40);
                usernameField.setPrefWidth(500);

                PasswordField passwordField = new PasswordField();
                passwordField.setPrefHeight(40);

                Button signUpButton = new Button("Sign Up");
                        signUpButton.setPrefHeight(75);
                        signUpButton.setPrefWidth(195);

                Group group = new Group();
                group.getChildren().add(root);

                group.setTranslateX(400);
                group.setTranslateY(200);

                // Set up and display the stage
                Scene scene = new Scene(group, length, width);

                root.addColumn(0, user, usernameField, pass, passwordField, signUpButton);


        primaryStage.setScene(scene);
        primaryStage.setTitle("Sign Up");
        primaryStage.show();
    }
}
