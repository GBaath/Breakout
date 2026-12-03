package se.imperialpg.breakout.entity;

import se.imperialpg.breakout.game.Game;
import se.imperialpg.breakout.game.GameObject;

import java.awt.Color;
import java.awt.Graphics2D;
import se.imperialpg.breakout.game.GameProperties;

public class Ball extends GameObject {

    private double velocityX;
    private double velocityY;

    public double getVelocityX() {
        return velocityX;
    }

    public double getVelocityY() {
        return velocityY;
    }

    public void bounceX() {
        velocityX = velocityX * -1;
    }

    public void bounceY() {
        velocityY = velocityY * -1;
    }

    public Ball(double x, double y) {
        this(x, y, new GameProperties.DifficultyProperties(100, 300, 3, 8));
    }

    public Ball(double x, double y,
                GameProperties.DifficultyProperties difficultyProperties) {
        super(x, y, 16, 16);

        double speed = difficultyProperties.ballSpeed();

        if (speed <= 0) {
            throw new IllegalArgumentException("Ball speed must be positive");
        }

        velocityX = speed / Math.sqrt(2);
        velocityY = -speed / Math.sqrt(2);
    }

    @Override
    public void initialize(Game game) {
    }

    @Override
    public void update(double deltaTime) {
        x = x + velocityX * (deltaTime / 1000.0);
        y = y + velocityY * (deltaTime / 1000.0);
    }
    /**
     * called when ball intersects with other object
     * 
     * @param x xcord of intersection
     * @param y ycord of intersection
     */
    public void onIntersection(double x, double y) {
        // wall bounce
        double centerX = this.x + width / 2.0;
        double centerY = this.y + height / 2.0;

        // calculate offset from center of ball to intersection point
        double offsetX = x - centerX;
        double offsetY = y - centerY;

        // determine if we should bounce x or y based on offset and velocity
        if (Math.abs(offsetX) / width > Math.abs(offsetY) / height) {
            if (offsetX * velocityX > 0) {
                bounceX();
            }
        } else if (offsetY * velocityY > 0) {
            bounceY();
        }
    }

    @Override
    public void render(Graphics2D graphics) {
        graphics.setColor(Color.CYAN);
        graphics.fillOval((int) x, (int) y, width, height);
    }
}
