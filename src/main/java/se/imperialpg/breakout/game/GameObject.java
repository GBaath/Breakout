package se.imperialpg.breakout.game;

import java.awt.Graphics2D;

/**
 * Base class for objects that participate in the game.
 * <p>
 * A game object has a position and fixed dimensions. Subclasses define how the
 * object is initialized, updated, and rendered.
 * </p>
 * 
 * @author Gustav Bååth
 */
public abstract class GameObject {
    protected double x;
    protected double y;
    protected final int width;
    protected final int height;

    /**
     * Creates a game object with the specified position and dimensions.
     *
     * @param x      the initial x-coordinate
     * @param y      the initial y-coordinate
     * @param width  the width of the object
     * @param height the height of the object
     */
    protected GameObject(double x, double y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /**
     * Initializes this object with the supplied game instance.
     *
     * @param game the game that owns this object
     */
    public abstract void initialize(Game game);

    /**
     * Checks whether this object's rectangular bounds overlap those of another
     * game object.
     *
     * @param other the game object to check for overlap
     * @return {@code true} if the bounds overlap; {@code false} if they touch
     *         only at an edge or are separated
     */
    public boolean intersects(GameObject other) {
        return x < other.x + other.width
                && x + width > other.x
                && y < other.y + other.height
                && y + height > other.y;
    }

    /**
     * Updates this object by the supplied time delta.
     *
     * @param deltaTime the elapsed time since the previous update
     */
    public abstract void update(double deltaTime);

    /**
     * Renders this object using the supplied graphics context.
     *
     * @param graphics the graphics context used for rendering
     */
    public abstract void render(Graphics2D graphics);

    /**
     * Returns this object's x-coordinate.
     *
     * @return the x-coordinate
     */
    public double getX() {
        return x;
    }

    /**
     * Returns this object's y-coordinate.
     *
     * @return the y-coordinate
     */
    public double getY() {
        return y;
    }

    /**
     * Returns the object's width in pixels
     * 
     * @return width in px
     */
    public int getWidth() {
        return width;
    }

    /**
     * Returns the object's height in pixels
     * 
     * @return height in px
     */
    public int getHeight() {
        return height;
    }
}
