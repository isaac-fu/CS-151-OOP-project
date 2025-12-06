package menu;
import main.App;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import javafx.geometry.Insets;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Screen;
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
                double length = Screen.getPrimary().getVisualBounds().getWidth();
                double width = Screen.getPrimary().getVisualBounds().getHeight();

                Rectangle background = new Rectangle(length, width);
                background.setFill(javafx.scene.paint.Color.LIGHTBLUE);
                background.setTranslateX(-400);
                background.setTranslateY(-200);

                Rectangle smallerBackground = new Rectangle(length - 800, width - 400);
                smallerBackground.setFill(javafx.scene.paint.Color.WHITE);
                smallerBackground.setTranslateX(0);
                smallerBackground.setTranslateY(0);


                Text user =  new Text("Username");
                Text pass =  new Text("Password");

                Text signUp = new Text("Sign Up Menu"); 
                signUp.setStyle("-fx-font-size: 32px; -fx-font-weight: bold;");
                signUp.setTranslateY(0);          

                TextField usernameField = new TextField();
                usernameField.setPrefHeight(40);
                usernameField.setPrefWidth(500);

                PasswordField passwordField = new PasswordField();
                passwordField.setPrefHeight(40);

                Button signUpButton = new Button("Sign Up");
                        signUpButton.setPrefHeight(75);
                        signUpButton.setPrefWidth(500);

                Button startMenuButton = new Button("Start Menu");
                        startMenuButton.setPrefHeight(75);
                        startMenuButton.setPrefWidth(200);
                        startMenuButton.setTranslateX(-400);
                        startMenuButton.setTranslateY(width-300);


                Group group = new Group();
                group.getChildren().addAll(background,smallerBackground, startMenuButton, root);

                group.setTranslateX(400);
                group.setTranslateY(200);

                root.addColumn(0, signUp, user, usernameField, pass, passwordField, signUpButton);

                Text errorMessage = new Text();
                errorMessage.setFill(Color.RED);
                root.addRow(7, errorMessage);

                startMenuButton.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_CLICKED, e ->{
                        App app = new App(primaryStage);
                        app.start(primaryStage);
                });

                signUpButton.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_CLICKED, e ->  {
                    System.out.println("Sign Up Button Clicked");
                    
                    File userFile = new File(System.getProperty("user.dir"), "src/main/resources/user_accounts.txt");

                    try (BufferedReader br = new BufferedReader(new FileReader(userFile))) {
                                String line;
                                boolean signinSuccess = true;
                                while ((line = br.readLine()) != null) {
                                        String[] credentials = line.split(",");
                                        // Make sure that checks everythin within user_accounts.txt
                                        String username = usernameField.getText().trim();
                                        String password = passwordField.getText().trim();
                                        for (int i = 0; i < credentials.length; i+=2) {
                                                String storedUsername = credentials[i].trim();
                                                if(username.length() <= 3) {
                                                        errorMessage.setText("Username must be longer than 3 characters.");
                                                        signinSuccess = false;
                                                }
                                                if(password.length() <= 3) {
                                                        errorMessage.setText("Password must be longer than 3 characters.");
                                                        signinSuccess = false;
                                                }
                                                if (storedUsername.equals(usernameField.getText())) {
                                                        // Username already exists
                                                        signinSuccess = false;
                                                        errorMessage.setText("Username already exists. Please choose a different one.");
                                                }
                                        }
                                }

                                if (signinSuccess == true) {
                                        String username = usernameField.getText().trim();
                                        String password = passwordField.getText().trim();

                                        errorMessage.setText("");
                                        FileWriter writer = new FileWriter(userFile, true);
                                        writer.write("\n" + username + "," + password + ",");
                                        writer.close();

                                        File highScoreFile = new File(System.getProperty("user.dir"), "src/main/resources/high_scores.txt");
                                        FileWriter other = new FileWriter(highScoreFile, true);
                                        other.write("\n" + username + ",1000,1000,1000,1000,1000,1000,1000,1000,1000,1000,");

                                        other.close();
                                        System.out.println("Sign Up Successful!");
                                        MainMenu mainMenu = new MainMenu(primaryStage, username);
                                        mainMenu.start();
                                } else {
                                        //temporary failure message
                                        System.out.println("Invalid Username or Password.");
                                }
                        } catch (Exception ex) {
                                ex.printStackTrace();
                        }

                }); 

                // Set up and display the stage
                Scene scene = new Scene(group, length, width);

        primaryStage.setScene(scene);
        primaryStage.setTitle("Sign Up");
        primaryStage.show();
    }
}
