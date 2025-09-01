package pos.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import pos.controller.LoadingScreenController;

public class LoadingScreen {
    private Stage dialog;
    private LoadingScreenController controller;

    public void show(Stage owner, String message) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("loading_screen.fxml"));
            Parent root = loader.load();

            controller = loader.getController();
            controller.setMessage(message);

            dialog = new Stage();
            dialog.initOwner(owner);
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setResizable(false);
            dialog.setTitle("Lütfen Bekleyin");
            dialog.setScene(new Scene(root));
            dialog.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void close() {
        if (dialog != null) {
            dialog.close();
        }
    }
}
