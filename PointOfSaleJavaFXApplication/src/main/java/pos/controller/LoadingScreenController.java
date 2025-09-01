package pos.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;

public class LoadingScreenController {

    @FXML
    private Label loadingLabel;

    @FXML
    private ProgressIndicator progressIndicator;

    public void setMessage(String message) {
        loadingLabel.setText(message);
    }
}
