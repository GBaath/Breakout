package se.imperialpg.breakout.entity;

import java.awt.Color;
import java.awt.Graphics2D;

import se.imperialpg.breakout.game.Game;
import se.imperialpg.breakout.game.GameObject;
import se.imperialpg.breakout.util.BallCollider;
import se.imperialpg.breakout.util.CollisionHelper;

/**
 * Represents a breakable block in the game.
 * <p>
 * A block has a fixed size of 80 by 20 pixels and a configurable number of
 * health points. It is rendered as a colored rectangle until it is destroyed.
 * </p>
 *
 * @author Stefan Markan
 */
public class Block extends GameObject implements BallCollider {
    private int healthPoints = 1;
    private int maxHealthPoints = 1;
    private Color color;

    /**
     * Creates a block with one health point at the specified position.
     * The block is 80 pixels wide and 20 pixels high.
     *
     * @param x the x-coordinate of the block
     * @param y the y-coordinate of the block
     */
    public Block(double x, double y) {
        super(x, y, 80, 20);
    }

    /**
     * Creates a block with the specified position and health points.
     * The block is 80 pixels wide and 20 pixels high.
     * 
     * @param x            the x-coordinate of the block
     * @param y            the y-coordinate of the block
     * @param healthPoints the number of health points for the block
     * 
     * @throws IllegalArgumentException if {@code healthPoints} is less than 1
     */
    public Block(double x, double y, int healthPoints) {
        super(x, y, 80, 20);
        if (healthPoints < 1) {
            throw new IllegalArgumentException("Health points must be at least 1");
        }
        this.healthPoints = healthPoints;
        this.maxHealthPoints = healthPoints;
        defineColor(healthPoints);
    }

    /**
     * Sets the block's color according to the supplied health points.
     * One health point uses green, two use orange, four use red, and unsupported
     * health values use blue.
     *
     * @param healthPoints the health points used to determine the color
     */
    private void defineColor(int healthPoints) {
        switch (healthPoints) {
            case 1 -> {
                this.color = Color.GREEN;
            }
            case 2 -> {
                this.color = Color.ORANGE;
            }
            case 4 -> {
                this.color = Color.RED;
            }
            default -> {
                this.color = Color.BLUE;
            }
        }
    }

    /**
     * Returns the block's assigned rendering color.
     *
     * @return the color used to render the block
     */
    public Color getColor() {
        return this.color;
    }

    /**
     * Checks whether the block has been destroyed.
     *
     * @return {@code true} if the block has no remaining health points;
     *         {@code false} otherwise
     */
    public boolean isDestroyed() {
        if (healthPoints <= 0) {
            return true;
        } else
            return false;
    }

    /**
     * Returns the block's remaining health points.
     *
     * @return the number of remaining health points
     */
    public int gethealthPoints() {
        return healthPoints;
    }

    /**
     * Restores the block to the supplied number of health points.
     *
     * @param healthPoints the health points to restore
     * 
     * @throws IllegalArgumentException if {@code healthPoints} is less than 1
     */
    public void resetHealthPoints(int healthPoints) {
        if (healthPoints < 1) {
            throw new IllegalArgumentException("Health points must be at least 1");
        }
        this.healthPoints = healthPoints;
        defineColor(healthPoints);
    }

    /**
     * Initializes the block for the specified game.
     *
     * @param game the game that owns this block
     */
    @Override
    public void initialize(Game game) {

    }

    /**
     * Returns the score value of the block, which is equal to its maximum health
     * points.
     *
     * @return the score value of the block
     */
    @Override
    public int getScore() {
        return maxHealthPoints;
    }

    /**
     * Updates the block.
     *
     * @param deltaTime the elapsed time in seconds since the previous update
     */
    @Override
    public void update(double deltaTime) {
    }

    /**
     * Reduces the block's health by one when it is hit by a ball.
     */
    @Override
    public void onHit(CollisionHelper collisionHelper) {
        healthPoints--;
        if (healthPoints <= 0) {
            healthPoints = 0;
        }
    }

    /**
     * Renders the block with a color based on its remaining health.
     *
     * @param graphics the graphics context used for rendering
     */
    @Override
    public void render(Graphics2D graphics) {
        if (!isDestroyed()) {
            graphics.setColor(getColor());
            graphics.fillRect((int) x, (int) y, width, height);
        }
    }

    @Override
    public boolean IsActive() {
        return !isDestroyed();
    }
}
