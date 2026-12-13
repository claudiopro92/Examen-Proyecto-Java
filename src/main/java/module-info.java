module org.example.examenproyectojava {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.examenproyectojava to javafx.fxml;
    exports org.example.examenproyectojava;
}