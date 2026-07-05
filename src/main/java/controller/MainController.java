package controller;

import java.util.List;

import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import model.StopwatchModel;
import util.TimeFormatter;

public class MainController {

    @FXML private VBox rootContainer;
    @FXML private HBox titleBar;
    @FXML private Button closeButton;

    @FXML private Label timeLabel;
    @FXML private Label statusLabel;

    @FXML private Button startButton;
    @FXML private Button pauseButton;
    @FXML private Button resetButton;
    @FXML private Button lapButton;

    @FXML private ScrollPane lapScrollPane;
    @FXML private VBox lapListContainer;

    private static final String STYLE_GLOW_RUNNING = "time-label-glow-running";
    private static final String STYLE_GLOW_PAUSED = "time-label-glow-paused";

    private static final String STATUS_READY = "Ready";
    private static final String STATUS_RUNNING = "Running";
    private static final String STATUS_PAUSED = "Paused";
    private static final String STATUS_RESET = "Reset";

    private static final String LAP_ROW_EVEN = "lap-row-even";
    private static final String LAP_ROW_ODD = "lap-row-odd";
    private static final String EMPTY_LAP_TEXT = "No laps recorded yet";

    private final StopwatchModel stopwatchModel = new StopwatchModel();
    private AnimationTimer displayUpdater;
    private Label emptyLapPlaceholder;

    private double dragOffsetX;
    private double dragOffsetY;

    @FXML
    public void initialize() {
        setupDisplayUpdater();
        setupWindowDragging();
        setupEmptyLapPlaceholder();
        setupKeyboardShortcuts();
        refreshStatus(STATUS_READY);
    }

    @FXML
    private void handleStart() {
        stopwatchModel.start();
        displayUpdater.start();

        startButton.setDisable(true);
        pauseButton.setDisable(false);
        lapButton.setDisable(false);

        applyGlow(STYLE_GLOW_RUNNING);
        refreshStatus(STATUS_RUNNING);
    }

    @FXML
    private void handlePause() {
        if (startButton.isDisabled()) {
            stopwatchModel.pause();
            displayUpdater.stop();
            updateTimeLabel();

            startButton.setDisable(false);
            pauseButton.setDisable(true);
            lapButton.setDisable(true);

            applyGlow(STYLE_GLOW_PAUSED);
            refreshStatus(STATUS_PAUSED);
        }
    }

    @FXML
    private void handleReset() {
        stopwatchModel.reset();
        displayUpdater.stop();

        startButton.setDisable(false);
        pauseButton.setDisable(true);
        lapButton.setDisable(true);

        updateTimeLabel();
        clearLaps();
        removeGlow();
        playResetFadeAnimation();
        refreshStatus(STATUS_RESET);
    }

    @FXML
    private void handleLap() {
        if (!stopwatchModel.isRunning()) {
            return;
        }
        long lapMillis = stopwatchModel.recordLap();
        int lapNumber = stopwatchModel.getLapTimes().size();
        addLapRow(lapNumber, lapMillis);
    }

    @FXML
    private void handleExit() {
        Platform.exit();
    }

    private void setupDisplayUpdater() {
        displayUpdater = new AnimationTimer() {
            @Override
            public void handle(long now) {
                updateTimeLabel();
            }
        };
    }

    private void updateTimeLabel() {
        timeLabel.setText(TimeFormatter.format(stopwatchModel.getElapsedMillis()));
    }

    private void setupEmptyLapPlaceholder() {
        emptyLapPlaceholder = new Label(EMPTY_LAP_TEXT);
        emptyLapPlaceholder.getStyleClass().add("lap-empty-label");
        lapListContainer.getChildren().add(emptyLapPlaceholder);
    }

    private void addLapRow(int lapNumber, long lapMillis) {
        lapListContainer.getChildren().remove(emptyLapPlaceholder);

        Label indexLabel = new Label("Lap " + lapNumber);
        indexLabel.getStyleClass().add("lap-index-label");

        Label timeLabelNode = new Label(TimeFormatter.format(lapMillis));
        timeLabelNode.getStyleClass().add("lap-time-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(indexLabel, spacer, timeLabelNode);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("lap-row");
        row.getStyleClass().add((lapNumber % 2 == 0) ? LAP_ROW_EVEN : LAP_ROW_ODD);

        // newest lap on top
        lapListContainer.getChildren().add(0, row);

        playLapSlideInAnimation(row);
        Platform.runLater(() -> lapScrollPane.setVvalue(0.0));
    }

    private void clearLaps() {
        lapListContainer.getChildren().clear();
        lapListContainer.getChildren().add(emptyLapPlaceholder);
    }

    private void playLapSlideInAnimation(HBox row) {
        row.setOpacity(0);
        row.setTranslateY(-16);

        FadeTransition fade = new FadeTransition(Duration.millis(260), row);
        fade.setFromValue(0);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.millis(260), row);
        slide.setFromY(-16);
        slide.setToY(0);
        slide.setInterpolator(Interpolator.EASE_OUT);

        fade.play();
        slide.play();
    }

    private void playResetFadeAnimation() {
        FadeTransition fade = new FadeTransition(Duration.millis(180), timeLabel);
        fade.setFromValue(1.0);
        fade.setToValue(0.35);
        fade.setCycleCount(2);
        fade.setAutoReverse(true);
        fade.play();
    }

    private void applyGlow(String styleClass) {
        removeGlow();
        timeLabel.getStyleClass().add(styleClass);
    }

    private void removeGlow() {
        timeLabel.getStyleClass().removeAll(STYLE_GLOW_RUNNING, STYLE_GLOW_PAUSED);
    }

    private void refreshStatus(String status) {
        statusLabel.setText(status);
        statusLabel.getStyleClass().removeAll(
                "status-ready", "status-running", "status-paused", "status-reset");

        switch (status) {
            case STATUS_RUNNING -> statusLabel.getStyleClass().add("status-running");
            case STATUS_PAUSED -> statusLabel.getStyleClass().add("status-paused");
            case STATUS_RESET -> statusLabel.getStyleClass().add("status-reset");
            default -> statusLabel.getStyleClass().add("status-ready");
        }
    }

    private void setupWindowDragging() {
        titleBar.addEventHandler(MouseEvent.MOUSE_PRESSED, this::recordDragOffset);
        titleBar.addEventHandler(MouseEvent.MOUSE_DRAGGED, this::performWindowDrag);
    }

    private void recordDragOffset(MouseEvent event) {
        dragOffsetX = event.getSceneX();
        dragOffsetY = event.getSceneY();
    }

    private void performWindowDrag(MouseEvent event) {
        Stage stage = (Stage) rootContainer.getScene().getWindow();
        stage.setX(event.getScreenX() - dragOffsetX);
        stage.setY(event.getScreenY() - dragOffsetY);
    }

    private void setupKeyboardShortcuts() {
        rootContainer.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.setOnKeyPressed(this::handleKeyPress);
            }
        });
    }

    private void handleKeyPress(javafx.scene.input.KeyEvent event) {
        KeyCode code = event.getCode();

        if (code == KeyCode.SPACE) {
            toggleStartPause();
        } else if (code == KeyCode.R) {
            handleReset();
        } else if (code == KeyCode.L) {
            handleLap();
        } else if (code == KeyCode.ESCAPE) {
            handleExit();
        }
    }

    private void toggleStartPause() {
        if (stopwatchModel.isRunning()) {
            handlePause();
        } else if (!startButton.isDisabled()) {
            handleStart();
        }
    }

    List<Long> getRecordedLaps() {
        return stopwatchModel.getLapTimes();
    }
}
