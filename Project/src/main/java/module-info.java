
module com.example.project {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.logging;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens com.example.project.gui to javafx.fxml;
    opens com.example.project.database;
    opens com.example.project.game;

    exports com.example.project.gui;
    exports com.example.project.database;
    exports com.example.project.game;
}
