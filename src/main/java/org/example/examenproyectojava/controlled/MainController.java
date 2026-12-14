package org.example.examenproyectojava.controlled;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MainController {
    public static class HelloController {
        @FXML
        private Label welcomeText;

        @FXML
        protected void onHelloButtonClick() {
            welcomeText.setText("Welcome to JavaFX Application!");
        }
    }
}
