package com.disaster.javafx;
import com.disaster.controller.AuthController;
import com.disaster.util.RestClient;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
public final class RegisterUI {

    private RegisterUI() {
    }

    public static void show(Stage stage, RestClient restClient) {
        AuthController auth = new AuthController(stage, restClient);

        Label title = new Label("Create Account");
        title.setFont(Font.font("System", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #ecf0f1;");

        Label subtitle = new Label("Passwords are stored securely (hashed) in MySQL.");
        subtitle.setStyle("-fx-text-fill: #95a5a6; -fx-wrap-text: true; -fx-max-width: 340;");

        TextField username = new TextField();
        username.setPromptText("Username");
        username.setPrefWidth(300);
        username.setStyle("-fx-background-radius: 8; -fx-padding: 10;");

        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        password.setPrefWidth(300);
        password.setStyle("-fx-background-radius: 8; -fx-padding: 10;");

        PasswordField confirm = new PasswordField();
        confirm.setPromptText("Confirm Password");
        confirm.setPrefWidth(300);
        confirm.setStyle("-fx-background-radius: 8; -fx-padding: 10;");

        Label status = new Label("");
        status.setStyle("-fx-text-fill: #e74c3c; -fx-wrap-text: true; -fx-max-width: 320;");

        Button registerBtn = new Button("Register");
        registerBtn.setPrefWidth(300);
        registerBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14px; "
                + "-fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
        registerBtn.setOnAction(e ->
                auth.handleRegister(username.getText().trim(), password.getText(), confirm.getText(), status));

        Button back = new Button("Back to Login");
        back.setPrefWidth(300);
        back.setStyle("-fx-background-color: transparent; -fx-text-fill: #ecf0f1; -fx-cursor: hand;");
        back.setOnAction(e -> LoginUI.show(stage, restClient));

        VBox box = new VBox(14, title, subtitle, username, password, confirm, registerBtn, back, status);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(40));
        box.setStyle("-fx-background-color: linear-gradient(to bottom, #2c3e50, #1a252f);");

        BorderPane root = new BorderPane(box);
        Scene scene = new Scene(root, 480, 580);
        stage.setTitle("Disaster System — Register");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }
}


