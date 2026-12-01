package se.imperialpg.breakout.entity;

import se.imperialpg.breakout.game.Game;
import se.imperialpg.breakout.game.GameObject;
import se.imperialpg.breakout.game.GameProperties;
import se.imperialpg.breakout.game.InputReceiver;
import se.imperialpg.breakout.game.BallCollider;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

/**
 * Represents the player-controlled paddle in the game.
 * 
 * @author Stefan Markan
 */
public class Paddle extends GameObject implements InputReceiver, BallCollider {
    private static final int moveLeftKey = KeyEvent.VK_LEFT;
    private static final int moveLeftAltKey = KeyEvent.VK_A;

    private static final int moveRightKey = KeyEvent.VK_RIGHT;
    private static final int moveRightAltKey = KeyEvent.VK_D;

    private static final int boostKey = KeyEvent.VK_SHIFT;

    private static final double SPEED = 300;
    private static final double SPEEDBOOST = 1.85;

    private boolean movingLeft;
    private boolean movingRight;
    private boolean isBoosting;

    /**
     * Constructs a new paddle at the specified position.
     *
     * @param x the initial horizontal position of the paddle
     * @param y the initial vertical position of the paddle
     */
    public Paddle(double x, double y) {
        super(x, y, 100, 16);
    }

    /**
     * Constructs a new paddle at the specified position.
     * With dimensions specified in {@link GameProperties.DifficultyProperties}
     *
     * @param x                    the initial horizontal position of the paddle
     * @param y                    the initial vertical position of the paddle
     * @param difficultyProperties the width of the paddle
     */
    public Paddle(double x, double y, GameProperties.DifficultyProperties difficultyProperties) {
        super(x, y, difficultyProperties.paddleSize(), 16);
    }

    /**
     * Initializes the paddle with the supplied game instance.
     *
     * @param game the game that owns this paddle
     */
    @Override
    public void initialize(Game game) {

    }

    /**
     * Updates the paddle's position based on the current movement input.
     * <p>
     * The paddle moves at its normal speed or boosted speed depending on
     * whether the speed boost is active. Its movement is restricted to
     * the horizontal boundaries of the game window.
     *
     * @param deltaTimeMillis the time elapsed since the previous update, in
     *                        milliseconds
     */
    @Override
    public void update(double deltaTimeMillis) {
        double speed = isBoosting ? SPEED * SPEEDBOOST : SPEED;

        if (movingLeft && x > 0) {
            x -= speed * deltaTimeMillis / 1000;
        }
        if (movingRight && x < 800 - width) {
            x += speed * deltaTimeMillis / 1000;
        }
    }

    /**
     * Renders the paddle on the screen as a white rectangle.
     *
     * @param graphics the graphics context used for rendering the paddle
     */
    @Override
    public void render(Graphics2D graphics) {
        graphics.setColor(Color.WHITE);
        graphics.fillRect((int) x, (int) y, width, height);
    }

    /**
     * Processes keyboard input to control the paddle's movement and speed.
     *
     * @param event the keyboard event containing the key code and event type
     */
    @Override
    public void receiveInput(KeyEvent event) {
        boolean keyIsPressed = event.getID() == KeyEvent.KEY_PRESSED;

        switch (event.getKeyCode()) {
            case moveLeftKey, moveLeftAltKey -> {
                movingLeft = keyIsPressed;
            }
            case moveRightKey, moveRightAltKey -> {
                movingRight = keyIsPressed;
            }
            case boostKey -> {
                isBoosting = keyIsPressed;
            }
        }
    }

    /**
     * Handles a ball collision with the paddle.
     */
    @Override
    public void onHit() {
        BallCollider.super.onHit();
    }

    /**
     * Returns the paddle's horizontal position.
     *
     * @return the current x-coordinate of the paddle
     */
    public double getXPosition() {
        return this.x;
    }

    /**
     * Resets the x position of the Paddle
     */
    public void resetXPosition() {
        this.x = 350;
    }
}
