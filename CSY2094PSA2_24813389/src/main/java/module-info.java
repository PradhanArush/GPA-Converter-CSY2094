module com.example.gpaconvert {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.gpaconvert to javafx.fxml;
    exports com.example.gpaconvert;
    exports com.example.gpaconvert.Database;
}
