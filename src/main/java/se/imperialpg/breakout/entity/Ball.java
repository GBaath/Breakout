package se.imperialpg.breakout.entity;

import se.imperialpg.breakout.game.Game;
import se.imperialpg.breakout.game.GameObject;

import java.awt.Color;
import java.awt.Graphics2D;
import se.imperialpg.breakout.game.GameProperties;
import java.util.Random;
/**
 * Represents the ball in the Breakout game.
 * Handles movement, velocity and collision responses.
 */

public class Ball extends GameObject {

    /** Horizontal velocity in pixels per second. */
    private double velocityX;

    /** Vertical velocity in pixels per second. */
    private double velocityY;

    /** Random number generator used to vary reflection angles. */
    private final Random random = new Random();

    /**
     * Returns the horizontal velocity of the ball.
     *
     * @return horizontal velocity in pixels per second
     */

    public double getVelocityX() {
        return velocityX;
    }

    /**
     * Returns the vertical velocity of the ball.
     *
     * @return vertical velocity in pixels per second
     */

    public double getVelocityY() {
        return velocityY;
    }

    /**
     * Reverses the horizontal direction of the ball.
     */

    public void bounceX() {
        velocityX = velocityX * -1;
    }

    /**
     * Reverses the vertical direction of the ball.
     */

    public void bounceY() {
        velocityY = velocityY * -1;
    }

    /**
     * Randomizes the reflection angle by up to 10 degrees
     * while preserving the total speed and direction signs.
     * Rejects angle variations that would reduce either
     * velocity component below 25 percent of the total speed.
     */

    private void randomizeDirection() {
        double speed = Math.hypot(velocityX, velocityY);
        double angle = Math.atan2(velocityY, velocityX);

        double variation = Math.toRadians(
                random.nextDouble() * 20 - 10);

        double newAngle = angle + variation;

        double newX = speed * Math.cos(newAngle);
        double newY = speed * Math.sin(newAngle);

        double minComponent = speed * 0.25;

        if (newX * velocityX > 0 && newY * velocityY > 0
                && Math.abs(newX) >= minComponent
                && Math.abs(newY) >= minComponent) {

            velocityX = newX;
            velocityY = newY;
        }
    }

    /**
     * Creates a ball with default difficulty settings.
     *
     * @param x initial horizontal position
     * @param y initial vertical position
     */

    public Ball(double x, double y) {
        this(x, y, new GameProperties.DifficultyProperties(100, 300, 3, 8));
    }

    /**
     * Creates a ball with a configurable speed.
     *
     * @param x initial horizontal position
     * @param y initial vertical position
     * @param difficultyProperties difficulty settings containing the ball speed
     * @throws IllegalArgumentException if the ball speed is zero or negative
     */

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

    /**
     * Initializes the ball.
     * No additional initialization is required.
     *
     * @param game the current game instance
     */

    @Override
    public void initialize(Game game) {
    }

    /**
     * Updates the position of the ball based on its velocity
     * and the target frame duration.
     *
     * @param deltaTime target frame duration in milliseconds
     */

    @Override
    public void update(double deltaTime) {
        x = x + velocityX * (deltaTime / 1000.0);
        y = y + velocityY * (deltaTime / 1000.0);
    }

    /**
     * Determines the bounce direction based on the intersection
     * point and the current velocity of the ball.
     * Applies a random angle variation after a successful bounce
     * while preserving the total speed.
     *
     * @param x horizontal coordinate of the intersection
     * @param y vertical coordinate of the intersection
     */

    public void onIntersection(double x, double y) {
        // wall bounce
        double centerX = this.x + width / 2.0;
        double centerY = this.y + height / 2.0;

        // calculate offset from center of ball to intersection point
        double offsetX = x - centerX;
        double offsetY = y - centerY;

        if (Math.abs(offsetX) / width > Math.abs(offsetY) / height) {
            if (offsetX * velocityX > 0) {
                bounceX();
                randomizeDirection();
            }
        } else if (offsetY * velocityY > 0) {
            bounceY();
            randomizeDirection();
        }
    }

    /**
     * Renders the ball as a cyan circle.
     *
     * @param graphics the graphics context used for rendering
     */

    @Override
    public void render(Graphics2D graphics) {
        graphics.setColor(Color.CYAN);
        graphics.fillOval((int) x, (int) y, width, height);
    }
}
