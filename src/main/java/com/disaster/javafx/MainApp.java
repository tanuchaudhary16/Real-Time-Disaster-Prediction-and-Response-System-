package com.disaster.javafx;
import com.disaster.util.RestClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Application;
import javafx.stage.Stage;
public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        stage.setMaximized(true);
        ObjectMapper mapper = new ObjectMapper();
        RestClient restClient = new RestClient(mapper);
        LoginUI.show(stage, restClient);
    }

    public static void main(String[] args) {
        launch(args);
    }
}


