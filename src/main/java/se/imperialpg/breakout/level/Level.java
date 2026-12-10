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
        super(0, 0,
                validateWindowDimensions(windowProperties.width()),
                validateWindowDimensions(windowProperties.height()));
    }

    /**
     * Validates that windows dimension are valid
     * 
     * @param value the width or height from {@link GameProperties.WindowProperties}
     * @throws IllegalArgumentException if value is 0 or negative
     * @return the window dimension
     */
    private static int validateWindowDimensions(int value) {
        int dimension = value;
        if (dimension <= 0) {
            throw new IllegalArgumentException("Window dimension cannot be 0 or negative");
        }
        return dimension;
    }

    /**
     * Initializes the level by adding or resetting blocks according to the
     * difficulty settings.
     *
     * @param game                 the game in which the blocks are created
     * @param difficultyProperties the properties that define the block grid size
     * 
     * @throws IllegalArgumentException if {@link GameProperties.WindowProperties}
     *                                  rows or columns are 0 or negative
     */
    public void initialize(Game game, GameProperties.DifficultyProperties difficultyProperties) {
        // remove from gamelist so that we can reinitialize the level without creating
        // new blocks
        blocks.forEach(game::removeGameObject);

        // spawn blocks that dont exist yet
        int blockIndex = 0;
        int blockRow = difficultyProperties.blockRows();
        int blockColumn = difficultyProperties.blockColumns();

        if (blockRow <= 0 || blockColumn <= 0) {
            throw new IllegalArgumentException(String
                    .format("Level Grid cannot be 0 or negative. Got Rows: %d, Colums: %d", blockRow, blockColumn));
        }

        for (int row = 0; row < blockRow; row++) {
            for (int column = 0; column < blockColumn; column++) {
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

                // either reset existing block or create a new one
                Block block;
                if (blockIndex < blocks.size()) {
                    block = blocks.get(blockIndex);
                    block.resetHealthPoints(blockHP);
                } else {
                    block = new Block(40 + column * 90, 90 + row * 30, blockHP);
                    blocks.add(block);
                }

                // add the block to the game and increment the index
                game.addGameObject(block);
                blockIndex++;
            }
        }

        // remove any remaining blocks that are no longer needed
        if (blockIndex < blocks.size()) {
            blocks.subList(blockIndex, blocks.size()).clear();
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
     * Returns the blocks contained by this level.
     *
     * @return a copy of the levels List of Blocks
     */
    public List<Block> getBlocks() {
        return List.copyOf(blocks);
    }

    /**
     * Checks whether every block in the level has been destroyed.
     *
     * @return {@code true} when the level contains blocks and all are destroyed
     */
    public boolean isComplete() {
        return !blocks.isEmpty() && blocks.stream().allMatch(Block::isDestroyed);
    }
}
