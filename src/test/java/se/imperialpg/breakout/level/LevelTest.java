package se.imperialpg.breakout.level;

import se.imperialpg.breakout.entity.Block;
import se.imperialpg.breakout.game.Game;
import se.imperialpg.breakout.game.GameProperties;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.BeforeEach;

public class LevelTest {
    private int windowWidth = 800;
    private int windowHeight = 600;
    private int fps = 60;

    private int paddleSize = 100;
    private int ballSpeed = 300;
    private int blockRows = 3;
    private int blockColumns = 8;

    private GameProperties gp;
    private Level level;
    private Game game;

    @BeforeEach
    void initEach() {
        gp = new GameProperties(
                new GameProperties.WindowProperties(windowWidth, windowHeight, fps),
                new GameProperties.DifficultyProperties(paddleSize, ballSpeed, blockRows, blockColumns));

        level = new Level();
        game = new Game();

        level.initialize(game, gp.difficultyProperties());
    }

    @Test
    void levelShouldCreateListOfBlocks() {
        assertNotNull(level.getBlocks());
    }

    @Test
    void levelShouldSpawnTheCorrectAmountOfBlocks() {
        int totalSpawnedBlocks = level.getBlocks().size();
        int rows = gp.difficultyProperties().blockRows();
        int columns = gp.difficultyProperties().blockColumns();

        assertEquals(totalSpawnedBlocks, rows * columns);
    }

    @Test
    void blocksShouldBeCorrectlyPlaced() {
        int counter = 0;

        for (int row = 0; row < gp.difficultyProperties().blockRows(); row++) {
            for (int column = 0; column < gp.difficultyProperties().blockColumns(); column++) {
                int expectedX = 40 + column * 90;
                int expectedY = 90 + row * 30;

                assertEquals(expectedX, level.getBlocks().get(counter).getX());
                assertEquals(expectedY, level.getBlocks().get(counter).getY());

                counter++;
            }
        }
    }

    @ParameterizedTest
    @CsvSource({
            "0, 4",
            "1, 2",
            "2, 1"
    })
    void blocksShouldHaveCorrectHealthPointsDependingOnRow(int row, int expectedHP) {
        for (int column = 0; column < blockColumns; column++) {
            int i = row * blockColumns + column;

            assertEquals(expectedHP, level.getBlocks().get(i).gethealthPoints());
        }
    }

    @ParameterizedTest
    @CsvSource({
            "1, 0",
            "0, 1",
            "1, -1",
            "-1, 1"
    })
    void levelShouldThrowExceptionIfWindowDimensionsAreZeroOrNegative(int width, int height) {
        GameProperties.WindowProperties windowProperties = new GameProperties.WindowProperties(width, height, 60);

        assertThrows(IllegalArgumentException.class,
                () -> new Level(windowProperties));
    }

    @ParameterizedTest
    @CsvSource({
            "1, 0",
            "0, 1",
            "1, -1",
            "-1, 1"
    })
    void levelShouldThrowExceptionIfRowsOrColumnsAreZeroOrNegative(int row, int column) {
        GameProperties.DifficultyProperties difficultyProperties = new GameProperties.DifficultyProperties(paddleSize,
                ballSpeed, row, column);

        assertThrows(IllegalArgumentException.class,
                () -> level.initialize(game, difficultyProperties));
    }

    @Test
    void reinitializingResetsExistingBlocksWithoutDuplicatingThem() {
        Block firstBlock = level.getBlocks().get(0);
        Block secondRowBlock = level.getBlocks().get(blockColumns);
        Block thirdRowBlock = level.getBlocks().get(blockColumns * 2);
        firstBlock.onHit(null);
        secondRowBlock.onHit(null);
        thirdRowBlock.onHit(null);

        level.initialize(new Game(), gp.difficultyProperties());

        assertEquals(blockRows * blockColumns, level.getBlocks().size());
        assertSame(firstBlock, level.getBlocks().get(0));
        assertEquals(2, secondRowBlock.gethealthPoints());
        assertEquals(1, thirdRowBlock.gethealthPoints());
        assertEquals(4, firstBlock.gethealthPoints());
    }

    @Test
    void levelIsCompleteOnlyAfterEveryBlockIsDestroyed() {
        assertFalse(level.isComplete());

        for (Block block : level.getBlocks()) {
            while (!block.isDestroyed()) {
                block.onHit(null);
            }
        }

        assertTrue(level.isComplete());
    }
}
