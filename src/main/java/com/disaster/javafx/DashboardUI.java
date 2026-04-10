package com.disaster.javafx;
import com.disaster.controller.AuthController;
import com.disaster.controller.DisasterController;
import com.disaster.dto.DisasterDtos;
import com.disaster.util.ClientSession;
import com.disaster.util.RestClient;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

public final class DashboardUI {

    private DashboardUI() {
    }

    public static void show(Stage stage, RestClient restClient) {
        DisasterController disaster = new DisasterController(restClient);

        // --- Header ---
        Label appTitle = new Label("Real-Time Disaster Prediction & Response");
        appTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
        appTitle.setTextFill(Color.WHITE);

        Label userLabel = new Label("User: " + (ClientSession.getUsername() != null ? ClientSession.getUsername() : ""));
        userLabel.setStyle("-fx-text-fill: #bdc3c7;");

        Button logout = new Button("Logout");
        logout.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 6;");
        logout.setOnAction(e -> AuthController.logout(stage, restClient));

        HBox header = new HBox(20, appTitle, userLabel);
        HBox.setHgrow(userLabel, Priority.ALWAYS);
        userLabel.setAlignment(Pos.CENTER_RIGHT);
        HBox right = new HBox(12, logout);
        right.setAlignment(Pos.CENTER_RIGHT);
        HBox topBar = new HBox(20, header, right);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(14, 20, 14, 20));
        topBar.setStyle("-fx-background-color: #2c3e50;");
        StackPane centerStack = new StackPane();
        centerStack.setStyle("-fx-background-color: #ecf0f1;");

        // Home
        VBox home = new VBox(12);
        home.setPadding(new Insets(24));
        Label welcome = new Label("Welcome to the operations dashboard.");
        welcome.setFont(Font.font(16));
        Label hint = new Label("Use the sidebar to predict disasters, view live alerts, history, and safety guidance.");
        hint.setWrapText(true);
        hint.setStyle("-fx-text-fill: #7f8c8d;");
        home.getChildren().addAll(welcome, hint);

        // Predict
        TextField tfTemp = new TextField("28");
        TextField tfHum = new TextField("75");
        TextField tfRain = new TextField("40");
        TextField tfWind = new TextField("45");
        TextField tfWater = new TextField("6");
        TextField tfSeis = new TextField("5");
        TextField tfSoil = new TextField("60");
        tfTemp.setPromptText("Temperature");
        tfHum.setPromptText("Humidity");
        tfRain.setPromptText("Rainfall");
        tfWind.setPromptText("Wind Speed");
        tfWater.setPromptText("Water Level");
        tfSeis.setPromptText("Seismic Activity");
        tfSoil.setPromptText("Soil Moisture");
        Label predResult = new Label("Enter values and click Predict.");
        predResult.setWrapText(true);
        Button predictBtn = new Button("Run Prediction");
        predictBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-cursor: hand;");
        predictBtn.setOnAction(e -> disaster.predict(tfTemp, tfHum, tfRain, tfWind, tfWater, tfSeis, tfSoil, predResult,
                () -> {
                    Alert alert = new Alert(Alert.AlertType.WARNING);
                    alert.setTitle("Emergency attention");
                    alert.setHeaderText("High severity or critical risk detected");
                    alert.setContentText("Review Live Alerts and Safety Solutions.");
                    alert.initModality(Modality.APPLICATION_MODAL);
                    alert.show();
                }));
        VBox predictBox = new VBox(10,
                new Label("Prediction input (Weka Naive Bayes on CSV dataset)"),
                new HBox(8, new Label("Temp:"), tfTemp, new Label("Humidity:"), tfHum),
                new HBox(8, new Label("Rain:"), tfRain, new Label("Wind:"), tfWind),
                new HBox(8, new Label("Water:"), tfWater, new Label("Seismic:"), tfSeis),
                new HBox(8, new Label("Soil:"), tfSoil),
                predictBtn, predResult);
        predictBox.setPadding(new Insets(20));

        // Alerts table
        TableView<DisasterDtos.AlertItem> tableAlerts = buildAlertTable();
        Button refreshAlerts = new Button("Refresh");
        refreshAlerts.setOnAction(e -> disaster.loadAlerts(tableAlerts));
        VBox alertsBox = new VBox(10, new Label("Live Alerts (High / Critical severity)"), refreshAlerts, tableAlerts);
        tableAlerts.setPrefHeight(400);
        alertsBox.setPadding(new Insets(20));
        VBox.setVgrow(tableAlerts, Priority.ALWAYS);

        // History table
        TableView<DisasterDtos.HistoryItem> tableHistory = buildHistoryTable();
        Button refreshHist = new Button("Refresh");
        refreshHist.setOnAction(e -> disaster.loadHistory(tableHistory));
        VBox histBox = new VBox(10, new Label("Disaster History"), refreshHist, tableHistory);
        tableHistory.setPrefHeight(400);
        histBox.setPadding(new Insets(20));
        VBox.setVgrow(tableHistory, Priority.ALWAYS);

        // Solutions
        TableView<DisasterDtos.SolutionItem> tableSol = buildSolutionTable();
        Button refreshSol = new Button("Refresh");
        refreshSol.setOnAction(e -> disaster.loadSolutions(tableSol));
        VBox solBox = new VBox(10, new Label("Safety Solutions"), refreshSol, tableSol);
        tableSol.setPrefHeight(400);
        solBox.setPadding(new Insets(20));
        VBox.setVgrow(tableSol, Priority.ALWAYS);

        // Emergency mode
        VBox emergency = new VBox(16);
        emergency.setPadding(new Insets(40));
        emergency.setAlignment(Pos.CENTER);
        emergency.setStyle("-fx-background-color: #c0392b;");
        Label em = new Label("EMERGENCY MODE");
        em.setFont(Font.font("System", FontWeight.BOLD, 28));
        em.setTextFill(Color.WHITE);
        Label emText = new Label("Follow local authority instructions. Use Predict and Live Alerts for latest assessments.");
        emText.setTextFill(Color.WHITE);
        emText.setWrapText(true);
        emergency.getChildren().addAll(em, emText);

        home.setVisible(true);
        predictBox.setVisible(false);
        alertsBox.setVisible(false);
        histBox.setVisible(false);
        solBox.setVisible(false);
        emergency.setVisible(false);

        centerStack.getChildren().addAll(home, predictBox, alertsBox, histBox, solBox, emergency);

        Runnable showView = () -> {
            for (var n : centerStack.getChildren()) {
                n.setVisible(false);
            }
        };

        // Sidebar
        VBox side = new VBox(8);
        side.setPadding(new Insets(16));
        side.setPrefWidth(200);
        side.setStyle("-fx-background-color: #34495e;");

        Button bHome = sidebarButton("Home Dashboard");
        bHome.setOnAction(e -> {
            showView.run();
            home.setVisible(true);
        });
        Button bPred = sidebarButton("Predict Disaster");
        bPred.setOnAction(e -> {
            showView.run();
            predictBox.setVisible(true);
        });
        Button bAlert = sidebarButton("Live Alerts");
        bAlert.setOnAction(e -> {
            showView.run();
            alertsBox.setVisible(true);
            disaster.loadAlerts(tableAlerts);
        });
        Button bHist = sidebarButton("Disaster History");
        bHist.setOnAction(e -> {
            showView.run();
            histBox.setVisible(true);
            disaster.loadHistory(tableHistory);
        });
        Button bSol = sidebarButton("Safety Solutions");
        bSol.setOnAction(e -> {
            showView.run();
            solBox.setVisible(true);
            disaster.loadSolutions(tableSol);
        });
        Button bEm = sidebarButton("Emergency Mode");
        bEm.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-weight: bold;");
        bEm.setOnAction(e -> {
            showView.run();
            emergency.setVisible(true);
        });

        side.getChildren().addAll(bHome, bPred, bAlert, bHist, bSol, bEm);

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setLeft(side);
        root.setCenter(centerStack);

        Scene scene = new Scene(root, 1100, 700);
        stage.setTitle("Disaster System — Dashboard");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }

    private static Button sidebarButton(String text) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setAlignment(Pos.CENTER_LEFT);
        b.setStyle("-fx-background-color: #4a6278; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 6;");
        return b;
    }

    private static TableView<DisasterDtos.HistoryItem> buildHistoryTable() {
        TableView<DisasterDtos.HistoryItem> t = new TableView<>();
        TableColumn<DisasterDtos.HistoryItem, String> c1 = new TableColumn<>("Type");
        c1.setCellValueFactory(new PropertyValueFactory<>("type"));
        TableColumn<DisasterDtos.HistoryItem, Double> c2 = new TableColumn<>("Confidence %");
        c2.setCellValueFactory(new PropertyValueFactory<>("confidence"));
        TableColumn<DisasterDtos.HistoryItem, String> c3 = new TableColumn<>("Severity");
        c3.setCellValueFactory(new PropertyValueFactory<>("severity"));
        TableColumn<DisasterDtos.HistoryItem, String> c4 = new TableColumn<>("Time");
        c4.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        t.getColumns().addAll(c1, c2, c3, c4);
        return t;
    }
    private static TableView<DisasterDtos.AlertItem> buildAlertTable() {
        TableView<DisasterDtos.AlertItem> t = new TableView<>();
        TableColumn<DisasterDtos.AlertItem, String> c1 = new TableColumn<>("Type");
        c1.setCellValueFactory(new PropertyValueFactory<>("type"));
        TableColumn<DisasterDtos.AlertItem, Double> c2 = new TableColumn<>("Confidence");
        c2.setCellValueFactory(new PropertyValueFactory<>("confidence"));
        TableColumn<DisasterDtos.AlertItem, String> c3 = new TableColumn<>("Severity");
        c3.setCellValueFactory(new PropertyValueFactory<>("severity"));
        TableColumn<DisasterDtos.AlertItem, String> c4 = new TableColumn<>("Time");
        c4.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        t.getColumns().addAll(c1, c2, c3, c4);
        return t;
    }
    private static TableView<DisasterDtos.SolutionItem> buildSolutionTable() {
        TableView<DisasterDtos.SolutionItem> t = new TableView<>();
        TableColumn<DisasterDtos.SolutionItem, String> c1 = new TableColumn<>("Disaster Type");
        c1.setCellValueFactory(new PropertyValueFactory<>("disasterType"));
        TableColumn<DisasterDtos.SolutionItem, String> c2 = new TableColumn<>("Solution");
        c2.setCellValueFactory(new PropertyValueFactory<>("solutionText"));
        c2.setPrefWidth(600);
        t.getColumns().addAll(c1, c2);
        return t;
    }
}
