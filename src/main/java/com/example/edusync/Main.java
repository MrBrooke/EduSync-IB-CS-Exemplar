package com.example.edusync;


import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // 1. Load the FXML file we created in Step 4
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("Dashboard.fxml"));

        // 2. Create a Scene (the container for all content) with a specific width and height
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);

        // 3. Configure the Stage (the actual window)
        stage.setTitle("EduSync - Extracurricular Management");
        stage.setScene(scene);
        stage.show(); // Display the window
    }

    public static void main(String[] args) {
        // Launch the JavaFX application lifecycle
        launch();
    }
}