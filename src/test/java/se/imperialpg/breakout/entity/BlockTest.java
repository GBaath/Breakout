package se.imperialpg.breakout.entity;

import se.imperialpg.breakout.game.Game;
import se.imperialpg.breakout.util.CollisionHelper;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Color;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

public class BlockTest {
    private Block block;
    private Game game = new Game();
    private CollisionHelper collisionHelper = new CollisionHelper(game);

    private double x = 100.0;
    private double y = 12.0;
    private int width = 80;
    private int height = 20;
    private int healthPoints;

    @Test
    void createdBlockShouldHaveCorrectPosition() {
        block = new Block(x, y);

        assertEquals(x, block.getX());
        assertEquals(y, block.getY());
    }

    @Test
    void createdBlockShouldHaveCorrectDimensions() {
        block = new Block(x, y);

        assertEquals(width, block.getWidth());
        assertEquals(height, block.getHeight());
    }

    @Test
    void createdBlockShouldHaveCorrectAmountOfHealthPoints() {
        healthPoints = 4;
        block = new Block(x, y, healthPoints);

        assertEquals(healthPoints, block.gethealthPoints());
    }

    @Test
    void blockWithZeroHealthPointsShouldBeDestroyed() {
        healthPoints = 1;
        block = new Block(x, y, healthPoints);

        block.onHit(collisionHelper);
        assertTrue(block.isDestroyed());
    }

    @ParameterizedTest
    @CsvSource({
            "5, 4",
            "4, 3",
            "3, 2",
            "2, 1",
            "1, 0"
    })
    void whenHitBlockShouldLoseOneHealthPoint(int startHP, int expectedHP) {
        block = new Block(x, y, startHP);
        block.onHit(collisionHelper);
        assertEquals(expectedHP, block.gethealthPoints());
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, -1, -2, -4, -5, -10000 })
    void blockShouldThrowExceptionWhenPassedZeroOrLessHealthPoints(int healthPoints) {
        assertThrows(IllegalArgumentException.class, () -> block = new Block(x, y, healthPoints));
    }

    @Test
    void blockShouldSpawnWithCorrectColor() {
        assertAll(
                () -> assertEquals(Color.GREEN, new Block(x, y, 1).getColor()),
                () -> assertEquals(Color.ORANGE, new Block(x, y, 2).getColor()),
                () -> assertEquals(Color.RED, new Block(x, y, 4).getColor()),
                () -> assertEquals(Color.BLUE, new Block(x, y, 3).getColor()),
                () -> assertEquals(Color.BLUE, new Block(x, y, 10).getColor()));
    }
}
