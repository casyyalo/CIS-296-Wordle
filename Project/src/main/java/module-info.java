module com.example.project {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.logging;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;
    requires java.sql;
    requires org.xerial.sqlitejdbc;
    requires static org.junit.jupiter.api; // only for database/DatabaseTest; not needed to play the game

    opens com.example.project.gui to javafx.fxml;
    exports com.example.project.gui;
    opens com.example.project.database;
}