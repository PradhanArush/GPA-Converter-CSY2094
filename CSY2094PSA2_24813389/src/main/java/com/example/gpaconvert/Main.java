package com.example.gpaconvert;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Correct path to FXML
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/gpaconvert/login.fxml"));
        Parent root = loader.load();

        // Set the scene and show the stage
        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.setTitle("GPA Converter Login");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
