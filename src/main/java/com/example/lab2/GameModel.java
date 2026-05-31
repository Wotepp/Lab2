package com.example.lab2;

import javafx.beans.property.*;
import javafx.scene.paint.Color;

public class GameModel {
    private final DoubleProperty ballX = new SimpleDoubleProperty();
    private final DoubleProperty ballY = new SimpleDoubleProperty();

    private double speedX = 2.0;
    private double speedY = 2.0;
    private double baseSpeed = 2.0;

    private final IntegerProperty score = new SimpleIntegerProperty(0);
    private final IntegerProperty level = new SimpleIntegerProperty(1);
    private final BooleanProperty paused = new SimpleBooleanProperty(false);
    private final BooleanProperty mousePressed = new SimpleBooleanProperty(false);
    private final ObjectProperty<Color> ballColor = new SimpleObjectProperty<>(Color.RED);

    private double mouseX = 0;
    private double mouseY = 0;
    private boolean isNearMouse = false;
    private static final double FEAR_DISTANCE = 100;
    private static final double ATTRACTION_FORCE = 0.5;

    private double fieldWidth = 800;
    private double fieldHeight = 600;
    private final double ballRadius = 30;

    public static final Color[] AVAILABLE_COLORS = {
            Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW,
            Color.PURPLE, Color.ORANGE, Color.PINK, Color.CYAN
    };

    public GameModel() {
        setBallPosition(fieldWidth / 2, fieldHeight / 2);
    }

    public void updatePosition() {
        if (paused.get()) return;

        double newX = ballX.get() + speedX;
        double newY = ballY.get() + speedY;

        if (newX < ballRadius || newX > fieldWidth - ballRadius) {
            speedX = -speedX;
            newX = ballX.get() + speedX;
        }

        if (newY < ballRadius || newY > fieldHeight - ballRadius) {
            speedY = -speedY;
            newY = ballY.get() + speedY;
        }

        setBallPosition(newX, newY);
    }

    public void handleMouseMoved(double mouseX, double mouseY) {
        if (paused.get()) return;

        this.mouseX = mouseX;
        this.mouseY = mouseY;

        double dx = ballX.get() - mouseX;
        double dy = ballY.get() - mouseY;
        double distance = Math.sqrt(dx * dx + dy * dy);

        isNearMouse = distance < FEAR_DISTANCE;

        if (isNearMouse && !mousePressed.get()) {
            if (distance > 0) {
                double fearX = (dx / distance) * baseSpeed * 2;
                double fearY = (dy / distance) * baseSpeed * 2;

                speedX = speedX * 0.8 + fearX * 0.2;
                speedY = speedY * 0.8 + fearY * 0.2;
            }
        }
    }

    public void handleMouseDragged(double mouseX, double mouseY) {
        if (paused.get() || !mousePressed.get()) return;

        double dx = mouseX - ballX.get();
        double dy = mouseY - ballY.get();
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance > ballRadius) {
            speedX = speedX * 0.95 + (dx / distance) * baseSpeed * ATTRACTION_FORCE;
            speedY = speedY * 0.95 + (dy / distance) * baseSpeed * ATTRACTION_FORCE;
        }
    }

    public void handleMouseReleased() {
        if (paused.get()) return;

        double dx = ballX.get() - mouseX;
        double dy = ballY.get() - mouseY;
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance > 0) {
            speedX += (dx / distance) * baseSpeed;
            speedY += (dy / distance) * baseSpeed;
        }
    }

    public void handleBallHit() {
        if (paused.get()) return;

        incrementScore();

        if (score.get() % 10 == 0) {
            level.set(level.get() + 1);
            baseSpeed *= 1.2;
            speedX = speedX > 0 ? baseSpeed : -baseSpeed;
            speedY = speedY > 0 ? baseSpeed : -baseSpeed;
        }

        double radius = ballRadius;
        double newX = radius + Math.random() * (fieldWidth - 2 * radius);
        double newY = radius + Math.random() * (fieldHeight - 2 * radius);
        setBallPosition(newX, newY);
    }

    public void togglePause() {
        paused.set(!paused.get());
    }

    public DoubleProperty ballXProperty() { return ballX; }
    public DoubleProperty ballYProperty() { return ballY; }
    public IntegerProperty scoreProperty() { return score; }
    public IntegerProperty levelProperty() { return level; }
    public BooleanProperty pausedProperty() { return paused; }
    public ObjectProperty<Color> ballColorProperty() { return ballColor; }

    public void setBallPosition(double x, double y) {
        ballX.set(x);
        ballY.set(y);
    }

    public void setMousePressed(boolean pressed) {
        this.mousePressed.set(pressed);
    }

    public void setBallColor(Color color) {
        ballColor.set(color);
    }

    public double getBallRadius() { return ballRadius; }
    public double getFieldWidth() { return fieldWidth; }
    public double getFieldHeight() { return fieldHeight; }

    public void setFieldSize(double width, double height) {
        this.fieldWidth = width;
        this.fieldHeight = height;
    }

    private void incrementScore() {
        score.set(score.get() + 1);
    }
}