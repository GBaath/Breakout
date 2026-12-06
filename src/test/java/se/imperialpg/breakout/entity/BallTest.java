package se.imperialpg.breakout.entity;

import org.junit.jupiter.api.Test;
import se.imperialpg.breakout.game.GameProperties;

import static org.junit.jupiter.api.Assertions.*;

class BallTest {

    private final GameProperties.DifficultyProperties difficulty =
            new GameProperties.DifficultyProperties(100, 300, 3, 8);

    @Test
    void initialSpeedIsCorrect() {
        Ball ball = new Ball(100, 100, difficulty);

        double speed = Math.hypot(
                ball.getVelocityX(), ball.getVelocityY());

        assertEquals(300.0, speed, 0.001);
    }

    @Test
    void bounceXReversesHorizontalVelocity() {
        Ball ball = new Ball(100, 100, difficulty);

        double beforeX = ball.getVelocityX();
        double beforeY = ball.getVelocityY();

        ball.bounceX();

        assertEquals(-beforeX, ball.getVelocityX());
        assertEquals(beforeY, ball.getVelocityY());
    }

    @Test
    void bounceYReversesVerticalVelocity() {
        Ball ball = new Ball(100, 100, difficulty);

        double beforeX = ball.getVelocityX();
        double beforeY = ball.getVelocityY();

        ball.bounceY();

        assertEquals(beforeX, ball.getVelocityX());
        assertEquals(-beforeY, ball.getVelocityY());
    }

    @Test
    void updateMovesBall() {
        Ball ball = new Ball(100, 100, difficulty);

        ball.update(500);

        assertEquals(100 + ball.getVelocityX() * 0.5,
                ball.getX(), 0.001);

        assertEquals(100 + ball.getVelocityY() * 0.5,
                ball.getY(), 0.001);
    }

    @Test
    void zeroDeltaTimeDoesNotMoveBall() {
        Ball ball = new Ball(100, 100, difficulty);

        ball.update(0);

        assertEquals(100.0, ball.getX());
        assertEquals(100.0, ball.getY());
    }
    @Test
    void negativeSpeedThrowsException() {
        var invalidDifficulty =
                new GameProperties.DifficultyProperties(100, -300, 3, 8);

        assertThrows(IllegalArgumentException.class,
                () -> new Ball(100, 100, invalidDifficulty));
    }

    @Test
    void zeroSpeedThrowsException() {
        var invalidDifficulty =
                new GameProperties.DifficultyProperties(100, 0, 3, 8);

        assertThrows(IllegalArgumentException.class,
                () -> new Ball(100, 100, invalidDifficulty));
    }

    @Test
    void collisionPreservesTotalSpeed() {
        Ball ball = new Ball(100, 100, difficulty);

        double beforeSpeed = Math.hypot(
                ball.getVelocityX(), ball.getVelocityY());

        ball.onIntersection(115, 108);

        double afterSpeed = Math.hypot(
                ball.getVelocityX(), ball.getVelocityY());

        assertEquals(beforeSpeed, afterSpeed, 0.001);
    }

    @Test
    void collisionReversesHorizontalDirection() {
        Ball ball = new Ball(100, 100, difficulty);

        ball.onIntersection(115, 108);

        assertTrue(ball.getVelocityX() < 0);
        assertTrue(ball.getVelocityY() < 0);
    }

    @Test
    void collisionReversesVerticalDirection() {
        Ball ball = new Ball(100, 100, difficulty);

        ball.onIntersection(108, 101);

        assertTrue(ball.getVelocityX() > 0);
        assertTrue(ball.getVelocityY() > 0);
    }

    @Test
    void reflectionVariationDoesNotExceedTenDegrees() {
        for (int i = 0; i < 100; i++) {
            Ball ball = new Ball(100, 100, difficulty);

            double expectedAngle = Math.atan2(
                    ball.getVelocityY(), -ball.getVelocityX());

            ball.onIntersection(115, 108);

            double actualAngle = Math.atan2(
                    ball.getVelocityY(), ball.getVelocityX());

            double difference = Math.abs(
                    Math.toDegrees(actualAngle - expectedAngle));

            assertTrue(difference <= 10.001);
        }
    }

    @Test
    void repeatedCollisionsMaintainMinimumVelocityComponents() {
        Ball ball = new Ball(100, 100, difficulty);

        for (int i = 0; i < 1000; i++) {
            if (ball.getVelocityX() > 0) {
                ball.onIntersection(115, 108);
            } else {
                ball.onIntersection(101, 108);
            }

            double speed = Math.hypot(
                    ball.getVelocityX(), ball.getVelocityY());

            double minComponent = speed * 0.25;

            assertTrue(Math.abs(ball.getVelocityX())
                    >= minComponent - 0.001);

            assertTrue(Math.abs(ball.getVelocityY())
                    >= minComponent - 0.001);
        }
    }
}