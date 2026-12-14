module org.example.examenproyectojava {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens org.example.examenproyectojava to javafx.fxml;
    exports org.example.examenproyectojava;
}