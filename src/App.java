import resources.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.stage.Stage;
import javafx.scene.*;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import javafx.scene.control.Control;
import javafx.scene.control.PasswordField;


/*General Design Structure. 
 * Have The interface begin with the log in menu.
 * From there, users can either log in or click the button to create an account.
 * Log in verfication method to make sure its file wreader from file
 * If they sign up, they will be taken to a sign up menu where they can create their accounts
*/
public class App extends Application {
        @Override
        public void start(Stage primaryStage){
                //Label label = new Label("Hello, JavaFX!");
                GridPane root = new GridPane();
                root.setHgap(5);
                root.setVgap(5);

                root.setPadding(new Insets(100));

                // Get screen dimensions for any device
                Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
                double length = screenBounds.getWidth();
                double width = screenBounds.getHeight();


                Text user =  new Text("Username");                
                Text pass =  new Text("Password");

                TextField usernameField = new TextField();
                PasswordField passwordField = new PasswordField();

                Button signUpButton = new Button("Sign Up");
                        signUpButton.setPrefHeight(75);
                        signUpButton.setPrefWidth(200);

                Button logInButton = new Button("Log In");
                        logInButton.setPrefHeight(75);
                        logInButton.setPrefWidth(500);

                // Set up and display the stage
                Scene scene = new Scene(root, length, width);

                root.addColumn(0, user, usernameField, pass, passwordField, logInButton);
                root.addRow(4,signUpButton);

                logInButton.addEventHandler(MouseEvent.MOUSE_CLICKED, e -> {
                        System.out.println("Log In Button Clicked");
                        File file = new File(System.getProperty("user.dir"), "src/resources/user_accounts.txt");
                        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                                String line;
                                boolean loginSuccess = false;
                                while ((line = br.readLine()) != null) {
                                        String[] credentials = line.split(",");
                                        if (credentials.length == 2) {
                                                String storedUsername = credentials[0].trim();
                                                String storedPassword = credentials[1].trim();
                                                if (storedUsername.equals(usernameField.getText()) && storedPassword.equals(passwordField.getText())) {
                                                        loginSuccess = true;
                                                        break;
                                                }
                                        }
                                }
                                if (loginSuccess) {
                                        //temporary success message
                                        System.out.println("Login Successful!");
                                } else {
                                        //temporary failure message
                                        System.out.println("Invalid Username or Password.");
                                }
                        } catch (Exception ex) {
                                ex.printStackTrace();
                        }
                });
                signUpButton.addEventHandler(MouseEvent.MOUSE_CLICKED, e -> {
                        System.out.println("Sign Up Button Clicked");
                        // Call sign up class here
                });

                primaryStage.setTitle("CS 151 Project");
                primaryStage.setScene(scene);
                primaryStage.show();
        }
        public static void main(String[] args) {
                launch(args);
        }
}
