module org.example.examenproyectojava {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens org.example.examenproyectojava to javafx.fxml;
    exports org.example.examenproyectojava;


    opens org.example.examenproyectojava.controlled to javafx.fxml;
    opens org.example.examenproyectojava.model to javafx.base;

    exports org.example.examenproyectojava.controlled;
    exports org.example.examenproyectojava.model;
}