
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;
import menu.MainMenu;
import menu.SignUp;
import javafx.scene.*;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import javafx.scene.control.Control;
import javafx.scene.control.PasswordField;
import javafx.scene.shape.*;


/*General Design Structure. 
 * Have The interface begin with the log in menu.
 * From there, users can either log in or click the button to create an account.
 * Log in verfication method to make sure its file wreader from file
 * If they sign up, they will be taken to a sign up menu where they can create their accounts
 * Decrypt and encrypt passwords for security purposes. From an algorithm that uses a cipher and a key. Using that key to both encrypt and decrypt the password. RSA encryption
 * After logging in, they will be taken to the main menu where they can choose to play the game and view high scores, or log out.
 * When playing the game, their score will be recorded and if it is a high score, it will be added to the high score list.
*/
public class App extends Application {
        @Override
        public void start(Stage primaryStage){
                //Label label = new Label("Hello, JavaFX!");
                GridPane root = new GridPane();
                root.setHgap(5);
                root.setVgap(10);

                root.setPadding(new Insets(100));

                // Get screen dimensions for any device
                double length = Screen.getPrimary().getVisualBounds().getWidth();
                double width = Screen.getPrimary().getVisualBounds().getHeight();

                Rectangle background = new Rectangle(length, width);
                background.setFill(javafx.scene.paint.Color.LIGHTBLUE);
                background.setTranslateX(-400);
                background.setTranslateY(-300);

                Rectangle smallerBackground = new Rectangle(length - 800, width - 250);
                smallerBackground.setFill(javafx.scene.paint.Color.WHITE);
                smallerBackground.setTranslateX(0);
                smallerBackground.setTranslateY(-175);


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

                Button logInButton = new Button("Log In");
                        logInButton.setPrefHeight(75);
                        logInButton.setPrefWidth(300);

                Group avatar = new Group();

                Circle avatarCircle = new Circle();
                avatarCircle.setRadius(125);
                avatarCircle.setFill(javafx.scene.paint.Color.LIGHTGRAY);

                Circle avatarHead = new Circle();
                avatarHead.setRadius(50);
                avatarHead.setFill(javafx.scene.paint.Color.GRAY);
                avatarHead.setTranslateY(-50);

                Circle avatarBody = new Circle();
                avatarBody.setRadius(100);
                avatarBody.setFill(javafx.scene.paint.Color.GRAY);
                avatarBody.setTranslateY(125);

                avatar.getChildren().addAll(avatarCircle, avatarHead, avatarBody);

                Circle clip = new Circle();
                clip.setRadius(125);
                avatar.setClip(clip);

                
                avatar.setTranslateX(375);
                avatar.setTranslateY(0);
                avatar.getChildren().add(root);

                Button toolbar = new Button("Toolbar");
                        toolbar.setPrefHeight(40);
                        toolbar.setPrefWidth(100);
                        toolbar.setTranslateX(-200);
                        toolbar.setTranslateY(-200);
                

                Group group = new Group();
                group.getChildren().addAll(background, smallerBackground, root, avatar, toolbar);

                group.setTranslateX(400);
                group.setTranslateY(300);

                toolbar.setTranslateX(-400);
                toolbar.setTranslateY(-300);

                // Set up and display the stage
                Scene scene = new Scene(group, length, width);

                root.addColumn(0, user, usernameField, pass, passwordField, logInButton);
                root.addRow(4,signUpButton);
                root.setTranslateX(20);
                root.setTranslateY(50);
                signUpButton.setTranslateX(-200);

                Text loginFail = new Text();
                loginFail.setFill(javafx.scene.paint.Color.RED);
                root.addRow(6, loginFail);

                logInButton.addEventHandler(MouseEvent.MOUSE_CLICKED, e -> {
                        System.out.println("Log In Button Clicked");
                        File file = new File(System.getProperty("user.dir"), "src/main/resources/user_accounts.txt");
                        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                                String line;
                                boolean loginSuccess = false;
                                while ((line = br.readLine()) != null) {
                                        String[] credentials = line.split(",");
                                        // Make sure that checks everythin within user_accounts.txt
                                        for (int i = 0; i < credentials.length; i+=2) {
                                                String storedUsername = credentials[i].trim();
                                                String storedPassword = credentials[i+1].trim();
                                                if (storedUsername.equals(usernameField.getText()) && storedPassword.equals(passwordField.getText())) {
                                                        loginSuccess = true;
                                                        break;
                                                }
                                        }
                                }
                                if (loginSuccess) {
                                        //temporary success message
                                        System.out.println("Login Successful!");
                                        MainMenu mainMenu = new MainMenu(primaryStage);
                                        mainMenu.start();
                                } else {
                                        //temporary failure message
                                        loginFail.setText("Invalid Username or Password.");
                                }
                        } catch (Exception ex) {
                                ex.printStackTrace();
                        }
                });
                signUpButton.addEventHandler(MouseEvent.MOUSE_CLICKED, e -> {
                        System.out.println("Sign Up Button Clicked");
                        // Call sign up class here
                        SignUp signUp = new SignUp(primaryStage);
                        signUp.start();
                });

                primaryStage.setTitle("CS 151 Project");
                primaryStage.setScene(scene);
                primaryStage.show();
        }
        public static void main(String[] args) {
                launch(args);
        }
}
