module com.example.edusync {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    // Allow JavaFX to access our controllers to load the FXML
    opens com.example.edusync.controllers to javafx.fxml;

    // Allow JavaFX to read our models to populate the TableView
    opens com.example.edusync.models to javafx.base;

    exports com.example.edusync;
}