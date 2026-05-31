package com.example.lab2;

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

public class GameController {
    @FXML private Pane gamePane;
    @FXML private Circle ball;
    @FXML private Label scoreLabel;
    @FXML private Label levelLabel;
    @FXML private Label pauseLabel;
    @FXML private Button colorRedBtn;
    @FXML private Button colorBlueBtn;
    @FXML private Button colorGreenBtn;

    private GameModel model;
    private AnimationTimer timer;
    private long lastClickTime = 0;

    public void initialize() {
        model = new GameModel();

        model.setFieldSize(gamePane.getWidth(), gamePane.getHeight());

        ball.centerXProperty().bind(model.ballXProperty());
        ball.centerYProperty().bind(model.ballYProperty());

        model.ballColorProperty().addListener((obs, oldColor, newColor) -> {
            updateBallColor(newColor);
        });

        scoreLabel.textProperty().bind(
                javafx.beans.binding.Bindings.concat("Счет: ", model.scoreProperty())
        );

        levelLabel.textProperty().bind(
                javafx.beans.binding.Bindings.concat("Уровень: ", model.levelProperty())
        );

        pauseLabel.visibleProperty().bind(model.pausedProperty());

        gamePane.widthProperty().addListener((obs, oldVal, newVal) -> {
            model.setFieldSize(newVal.doubleValue(), gamePane.getHeight());
        });

        gamePane.heightProperty().addListener((obs, oldVal, newVal) -> {
            model.setFieldSize(gamePane.getWidth(), newVal.doubleValue());
        });

        startAnimation();
    }

    private void startAnimation() {
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                model.updatePosition();
            }
        };
        timer.start();
    }

    @FXML
    private void handleMouseMoved(MouseEvent event) {
        model.handleMouseMoved(event.getX(), event.getY());
    }

    @FXML
    private void handleMousePressed(MouseEvent event) {
        if (event.isPrimaryButtonDown()) {
            model.setMousePressed(true);
        }
    }

    @FXML
    private void handleMouseReleased(MouseEvent event) {
        model.setMousePressed(false);
        model.handleMouseReleased();
    }

    @FXML
    private void handleMouseDragged(MouseEvent event) {
        model.handleMouseDragged(event.getX(), event.getY());
    }

    @FXML
    private void handleMouseClick(MouseEvent event) {
        double dx = event.getX() - model.ballXProperty().get();
        double dy = event.getY() - model.ballYProperty().get();
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance <= model.getBallRadius()) {
            model.handleBallHit();
        }
    }

    @FXML
    private void handleDoubleClick(MouseEvent event) {
        if (event.getClickCount() == 2) {
            double dx = event.getX() - model.ballXProperty().get();
            double dy = event.getY() - model.ballYProperty().get();
            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance > model.getBallRadius()) {
                model.togglePause();
            }
        }
    }

    @FXML
    private void setRedColor() {
        model.setBallColor(Color.RED);
    }

    @FXML
    private void setBlueColor() {
        model.setBallColor(Color.BLUE);
    }

    @FXML
    private void setGreenColor() {
        model.setBallColor(Color.GREEN);
    }

    private void updateBallColor(Color color) {
        RadialGradient gradient = new RadialGradient(
                0, 0, 0.3, 0.3, 0.7, true, null,
                new Stop(0, Color.WHITE),
                new Stop(1, color)
        );
        ball.setFill(gradient);
    }
}