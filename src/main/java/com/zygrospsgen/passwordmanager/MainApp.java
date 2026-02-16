package com.zygrospsgen.passwordmanager;


import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) {
        // Initialize database
        DBConnection.connect();
        DBSetup.createTables();

        //  SceneManager primary stage Call
        SceneManager.setStage(stage);

      // SceneManager loads the first scene
        SceneManager.switchScene("/com/zygrospsgen/passwordmanager/views/welcome-view.fxml");

        stage.setTitle("Zygros Password Manager");
        stage.show();
    }
//Main lauch method call
    public static void main(String[] args) {
        launch();
    }
}
