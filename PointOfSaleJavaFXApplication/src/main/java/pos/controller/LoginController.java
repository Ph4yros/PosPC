package pos.controller;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.StageStyle;
import pos.dao.UserDAO;
import pos.model.User;
import pos.session.Session;
import pos.util.TokenStorage;

import java.util.UUID;
import java.time.LocalDateTime;
import java.sql.Timestamp;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    private UserDAO userDAO = new UserDAO();


    @FXML
    private void initialize(){
        usernameField.setOnKeyPressed(event ->{
            switch (event.getCode()){
                case ENTER:
                    handleLogin();
                    break;
            }
        });

        passwordField.setOnKeyPressed(event ->{
            switch (event.getCode()){
                case ENTER:
                    handleLogin();
                    break;
            }
        });

    }

    @FXML
    private void handleLogin(){
        handleLogin(null);
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Uyarı", "Kullanıcı adı ve şifre boş olamaz!");
            return;
        }

        User user = userDAO.authenticate(username, password);

        if (user != null) {
            Session.getInstance().setCurrentUser(user);

            Stage currentStage;
            if (event != null) {
                currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            } else {
                currentStage = (Stage) usernameField.getScene().getWindow();
            }

            currentStage.hide();

            String token = UUID.randomUUID().toString();
            LocalDateTime expiry = LocalDateTime.now().plusMonths(1);
            userDAO.saveToken(user.getId(), token, Timestamp.valueOf(expiry));
            TokenStorage.saveToken(token);
            try {
                FXMLLoader loadingLoader = new FXMLLoader(getClass().getResource("/loading_screen.fxml"));
                Parent loadingRoot = loadingLoader.load();

                Stage loadingStage = new Stage();
                loadingStage.initStyle(StageStyle.UNDECORATED);
                loadingStage.setScene(new Scene(loadingRoot));
                loadingStage.setTitle("Yükleniyor...");
                loadingStage.setResizable(false);

                Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
                loadingStage.setOnShown(e -> {
                    loadingStage.setX((screenBounds.getWidth() - loadingStage.getWidth()) / 2);
                    loadingStage.setY((screenBounds.getHeight() - loadingStage.getHeight()) / 2);
                });
                loadingStage.show();

                new Thread(() -> {
                    try {
                        Thread.sleep(1000);

                        FXMLLoader dashboardLoader = new FXMLLoader(getClass().getResource("/dashboard.fxml"));
                        Parent dashboardRoot = dashboardLoader.load();

                        Platform.runLater(() -> {
                            loadingStage.close();
                            currentStage.setScene(new Scene(dashboardRoot));
                            currentStage.setTitle("Eren POS - Satış");
                            currentStage.show();
                        });

                    } catch (IOException | InterruptedException e) {
                        e.printStackTrace();
                        Platform.runLater(() -> {
                            loadingStage.close();
                            showAlert(Alert.AlertType.ERROR, "Hata", "Dashboard yüklenirken hata oluştu!");
                        });
                    }
                }).start();

            } catch (IOException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Hata", "Yükleniyor ekranı açılırken hata oluştu!");
            }

        } else {
            showAlert(Alert.AlertType.ERROR, "Hata", "Kullanıcı adı veya şifre hatalı ya da kullanıcı aktif değil.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
