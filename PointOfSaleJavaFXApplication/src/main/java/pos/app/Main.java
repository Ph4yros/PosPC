package pos.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import pos.dao.UserDAO;
import pos.model.User;
import pos.util.TokenStorage;
import pos.session.Session;

public class    Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        if (isUserRemembered()) {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/dashboard.fxml"));
            Parent dashboardRoot = fxmlLoader.load();

            stage.setScene(new Scene(dashboardRoot));
            stage.setTitle("Eren POS - Satış");
            stage.setResizable(false);

            javafx.geometry.Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
            stage.setOnShown(e -> {
                stage.setX((screenBounds.getWidth() - stage.getWidth()) / 2);
                stage.setY((screenBounds.getHeight() - stage.getHeight()) / 2);
            });

            stage.show();
        } else {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 400, 300);
            stage.setTitle("Eren POS");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.show();
        }
    }


    private boolean isUserRemembered() {
        String savedToken = TokenStorage.loadToken();
        if (savedToken != null && !savedToken.isEmpty()) {
            UserDAO userDAO = new UserDAO();
            User user = userDAO.findByToken(savedToken);
            if (user != null) {
                Session.getInstance().setCurrentUser(user);
                return true;
            }
        }
        return false;
    }


    public static void main(String[] args) {
        launch();
    }
}
