
package com.retech;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    private static Stage mainStage;

    // LOGIN WINDOW SIZE
    private static final double LOGIN_WIDTH = 1000;
    private static final double LOGIN_HEIGHT = 620;

    // DASHBOARD WINDOW SIZE
    private static final double DASHBOARD_WIDTH = 1280;
    private static final double DASHBOARD_HEIGHT = 750;

    @Override
    public void start(Stage primaryStage) {

        mainStage = primaryStage;

        showLogin();
    }

    // =====================================
    // LOGIN PAGE
    // =====================================

    public static void showLogin() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    Main.class.getResource("/fxml/Login.fxml")
            );

            Parent root = loader.load();

            Scene scene = new Scene(
                    root,
                    LOGIN_WIDTH,
                    LOGIN_HEIGHT
            );

            mainStage.setTitle(
                    "ReTech | Repair Management System"
            );

            mainStage.setScene(scene);

            mainStage.setWidth(LOGIN_WIDTH);
            mainStage.setHeight(LOGIN_HEIGHT);

            mainStage.setResizable(false);
            mainStage.setMaximized(false);
            mainStage.setFullScreen(false);

            mainStage.centerOnScreen();

            mainStage.show();

        } catch (IOException | NullPointerException e) {

            System.out.println(
                    "Login Page Loading Error: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // =====================================
    // DASHBOARD PAGE
    // =====================================

    public static void showDashboard() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    Main.class.getResource("/fxml/Dashboard.fxml")
            );

            Parent root = loader.load();

            Scene scene = new Scene(
                    root,
                    DASHBOARD_WIDTH,
                    DASHBOARD_HEIGHT
            );

            mainStage.setTitle(
                    "ReTech | Dashboard"
            );

            mainStage.setScene(scene);

            mainStage.setWidth(DASHBOARD_WIDTH);
            mainStage.setHeight(DASHBOARD_HEIGHT);

            mainStage.setResizable(true);
            mainStage.setMaximized(false);
            mainStage.setFullScreen(false);

            mainStage.centerOnScreen();

            mainStage.show();

        } catch (IOException | NullPointerException e) {

            System.out.println(
                    "Dashboard Loading Error: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // =====================================
    // LOGOUT
    // =====================================

    public static void logout() {

        showLogin();
    }

    // =====================================
    // MAIN METHOD
    // =====================================

    public static void main(String[] args) {

        launch(args);
    }
}
