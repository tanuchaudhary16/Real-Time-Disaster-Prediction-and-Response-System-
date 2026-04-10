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
public final class LoginUI {
    private LoginUI() {
    }
    public static void show(Stage stage, RestClient restClient) {
        AuthController auth = new AuthController(stage, restClient);
        Label title = new Label("Real-Time Disaster Prediction\nand Response System");
        title.setFont(Font.font("System", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #ecf0f1; -fx-text-alignment: center;");
        title.setWrapText(true);
        Label subtitle = new Label("Sign in to continue");
        subtitle.setStyle("-fx-text-fill: #bdc3c7;");
        TextField username = new TextField();
        username.setPromptText("Username");
        username.setPrefWidth(300);
        username.setStyle("-fx-background-radius: 8; -fx-padding: 10;");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        password.setPrefWidth(300);
        password.setStyle("-fx-background-radius: 8; -fx-padding: 10;");
        Label status = new Label("");
        status.setStyle("-fx-text-fill: #e74c3c; -fx-wrap-text: true; -fx-max-width: 320;");
        Button loginBtn = new Button("Login");
        loginBtn.setPrefWidth(300);
        loginBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px; "
                + "-fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
        loginBtn.setOnAction(e -> auth.handleLogin(username.getText().trim(), password.getText(), status));
        Button goRegister = new Button("Go to Register");
        goRegister.setPrefWidth(300);
        goRegister.setStyle("-fx-background-color: transparent; -fx-text-fill: #3498db; "
                + "-fx-border-color: #3498db; -fx-border-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
        goRegister.setOnAction(e -> auth.goToRegister());
        VBox box = new VBox(16, title, subtitle, username, password, loginBtn, goRegister, status);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(40));
        box.setStyle("-fx-background-color: linear-gradient(to bottom, #2c3e50, #1a252f);");
        BorderPane root = new BorderPane(box);
        Scene scene = new Scene(root, 480, 520);
        stage.setTitle("Disaster System — Login");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }
}


