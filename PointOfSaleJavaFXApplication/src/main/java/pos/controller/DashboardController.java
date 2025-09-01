package pos.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.stage.FileChooser;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.scene.layout.BorderPane;
import javafx.stage.StageStyle;
import pos.session.Session;
import pos.util.TokenStorage;

import java.io.File;
import java.io.IOException;


public class DashboardController {

    @FXML
    private BorderPane mainPane;

    @FXML
    private void handleSatis(ActionEvent event) {
        Stage dashboardStage = (Stage) mainPane.getScene().getWindow();

        try {
            FXMLLoader loadingLoader = new FXMLLoader(getClass().getResource("/loading_screen.fxml"));
            Parent loadingRoot = loadingLoader.load();

            Scene loadingScene = new Scene(loadingRoot);

            dashboardStage.hide();

            Stage loadingStage = new Stage();
            loadingStage.setScene(loadingScene);
            loadingStage.setTitle("Yükleniyor...");
            loadingStage.initOwner(dashboardStage);
            loadingStage.initStyle(StageStyle.UNDECORATED);
            loadingStage.setResizable(false);
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            loadingStage.setOnShown(e -> {
                loadingStage.setX((screenBounds.getWidth() - loadingStage.getWidth()) / 2);
                loadingStage.setY((screenBounds.getHeight() - loadingStage.getHeight()) / 2);
            });

            loadingStage.show();


            new Thread(() -> {
                try {
                    Thread.sleep(800);

                    FXMLLoader salesLoader = new FXMLLoader(getClass().getResource("/sales.fxml"));
                    Parent salesRoot = salesLoader.load();

                    javafx.application.Platform.runLater(() -> {
                        loadingStage.close();
                        Stage salesStage = new Stage();
                        salesStage.setTitle("Satış Ekranı");
                        salesStage.setScene(new Scene(salesRoot, 1300, 600));

                        salesStage.setOnHiding(e -> dashboardStage.show());

                        salesStage.show();
                    });
                } catch (InterruptedException | IOException e) {
                    e.printStackTrace();
                    javafx.application.Platform.runLater(() -> {
                        loadingStage.close();
                        dashboardStage.show();
                    });
                }
            }).start();

        } catch (IOException e) {
            e.printStackTrace();
            dashboardStage.show();
        }
    }



    @FXML
    private void handleUrunler(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/products.fxml"));
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setTitle("Ürünler");
        stage.setScene(new Scene(root, 910, 600));
        stage.show();
    }

    @FXML
    private void handleFormUrunler(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/product_form.fxml"));
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setTitle("Ürün Ekle / Güncelle");
        stage.setScene(new Scene(root));
        stage.show();
    }

    @FXML
    private void handleSatisListesi(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/saleList.fxml"));
        Parent root = loader.load();


        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        double windowHeight = screenBounds.getHeight();

        Stage stage = new Stage();
        stage.setTitle("Satışlar");

        Scene scene = new Scene(root, 1100, windowHeight - 40);
        stage.setScene(scene);

        stage.setX(screenBounds.getMinX());
        stage.setY(screenBounds.getMinY());

        stage.show();
    }

    @FXML
    private void handleMusteriler(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/customers.fxml"));
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setTitle("Müşteriler");
        stage.setScene(new Scene(root));
        stage.show();
    }

    @FXML
    private Button btnAyarlar;

    public void handleAyarlar(ActionEvent event) {
        ContextMenu contextMenu = new ContextMenu();

        MenuItem logoutItem = new MenuItem("Çıkış Yap");
        logoutItem.setOnAction(e -> handleLogout());

        contextMenu.getItems().addAll(logoutItem);
        contextMenu.show(btnAyarlar, javafx.geometry.Side.BOTTOM, 0, 0);
    }

    private void handleLogout() {
        Session.getInstance().clear();
        TokenStorage.clearToken();

        try {
            Stage stage = (Stage) btnAyarlar.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Scene scene = new Scene(loader.load(), 400, 300);
            stage.setScene(scene);
            stage.setTitle("Eren POS - Giriş");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
