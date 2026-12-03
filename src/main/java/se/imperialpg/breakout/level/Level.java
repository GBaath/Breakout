package se.imperialpg.breakout.level;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import se.imperialpg.breakout.entity.Block;
import se.imperialpg.breakout.game.Game;
import se.imperialpg.breakout.game.GameObject;
import se.imperialpg.breakout.game.GameProperties;

/**
 * Represents the level and creates the blocks for the current game difficulty.
 * 
 * @author Stefan Markan
 */
public class Level extends GameObject {

    private List<Block> blocks = new ArrayList<>();

    /**
     * Creates a level with the default game dimensions.
     */
    public Level() {
        super(0, 0, 800, 600);
    }

    /**
     * Creates a level using the window dimensions from the game properties.
     *
     * @param windowProperties the properties containing the window dimensions
     */
    public Level(GameProperties.WindowProperties windowProperties) {
        super(0, 0, windowProperties.width(), windowProperties.height());
    }

    /**
     * Initializes the level by adding blocks according to the difficulty settings.
     *
     * @param game                 the game in which the blocks are created
     * @param difficultyProperties the properties that define the block grid size
     */
    public void initialize(Game game, GameProperties.DifficultyProperties difficultyProperties) {
        for (int row = 0; row < difficultyProperties.blockRows(); row++) {
            for (int column = 0; column < difficultyProperties.blockColumns(); column++) {
                int blockHP;

                switch (row) {
                    case 0 -> {
                        blockHP = 4;
                    }
                    case 1 -> {
                        blockHP = 2;
                    }
                    default -> {
                        blockHP = 1;
                    }
                }
                Block block = new Block(40 + column * 90, 90 + row * 30, blockHP);
                blocks.add(block);
                game.addGameObject(block);
            }
        }
    }

    /**
     * Initializes the level with the supplied game instance.
     *
     * @param game the game that owns this level
     */
    @Override
    public void initialize(Game game) {
    }

    /**
     * Checks whether this level intersects another game object.
     *
     * @param other the game object to check for intersection
     * @return {@code true} if the game objects intersect, otherwise {@code false}
     */
    @Override
    public boolean intersects(GameObject other) {
        return super.intersects(other);
    }

    /**
     * Renders the level using the supplied graphics context.
     *
     * @param graphics the graphics context used for rendering
     */
    @Override
    public void render(Graphics2D graphics) {

    }

    /**
     * Updates the level state by the supplied time delta.
     *
     * @param deltaTime the time elapsed since the previous update, in seconds
     */
    @Override
    public void update(double deltaTime) {
    }

    /**
     * Returns the blocks currently contained by this level.
     *
     * @return a copy of the levels List of Blocks
     */
    public List<Block> getBlocks() {
        return List.copyOf(blocks);
    }
}
