package app;

import java.io.IOException;
import java.util.Objects;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class App extends Application {

    private static final String FXML_PATH = "/fxml/Main.fxml";
    private static final String ICON_PATH = "/images/icon.png";

    private static final double WINDOW_WIDTH = 450;
    private static final double WINDOW_HEIGHT = 650;
    private static final double CORNER_RADIUS = 22;

    @Override
    public void start(Stage primaryStage) throws IOException {
        Parent root = loadRootView();
        applyRoundedClip(root);
        Scene scene = buildScene(root);

        configureStage(primaryStage, scene);
        primaryStage.show();
    }

    private Parent loadRootView() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                Objects.requireNonNull(getClass().getResource(FXML_PATH),
                        "FXML resource not found: " + FXML_PATH));
        return loader.load();
    }

    // clip all corners
    private void applyRoundedClip(Parent root) {
        Rectangle clip = new Rectangle(WINDOW_WIDTH, WINDOW_HEIGHT);
        clip.setArcWidth(CORNER_RADIUS * 2);
        clip.setArcHeight(CORNER_RADIUS * 2);
        root.layoutBoundsProperty().addListener((obs, oldBounds, newBounds) -> {
            clip.setWidth(newBounds.getWidth());
            clip.setHeight(newBounds.getHeight());
        });
        root.setClip(clip);
    }

    private Scene buildScene(Parent root) {
        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
        scene.setFill(Color.TRANSPARENT);
        return scene;
    }

    private void configureStage(Stage stage, Scene scene) {
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.setScene(scene);
        stage.setTitle("StopWatchPro - Professional Timer");
        stage.setResizable(false);
        stage.centerOnScreen();

        Image icon = new Image(Objects.requireNonNull(
                getClass().getResourceAsStream(ICON_PATH),
                "Icon resource not found: " + ICON_PATH));
        stage.getIcons().add(icon);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
