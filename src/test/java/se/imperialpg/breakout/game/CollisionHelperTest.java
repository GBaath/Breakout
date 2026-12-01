package se.imperialpg.breakout.game;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import se.imperialpg.breakout.entity.Ball;
import se.imperialpg.breakout.entity.Block;
import se.imperialpg.breakout.entity.Paddle;

class CollisionHelperTest {
    private final TrackingGame game = new TrackingGame();
    private final GameProperties gameProperties = new GameProperties(
            new GameProperties.WindowProperties(800, 600, 60),
            new GameProperties.DifficultyProperties(100, 300, 3, 8));

    @Test
    void reportsCentersOfPaddleAndBlockOverlaps() {
        TrackingBall ball = game.spawnBall(100, 100);
        TrackingBlock block = new TrackingBlock(108, 108);
        CollisionHelper collisionHelper = new CollisionHelper(game);

        collisionHelper.checkBallIntersections(
                List.of(ball, new Paddle(110, 105), block),
                gameProperties);

        assertEquals(List.of(new Point2D.Double(113, 110.5), new Point2D.Double(112, 112)),
                ball.intersections);
        assertEquals(1, block.hitCount);
    }

    @Test
    void doesNotCallBlockOnHitWithoutIntersection() {
        TrackingBall ball = game.spawnBall(100, 100);
        TrackingBlock block = new TrackingBlock(200, 200);
        CollisionHelper collisionHelper = new CollisionHelper(game);

        collisionHelper.checkBallIntersections(List.of(ball, block), gameProperties);

        assertEquals(0, block.hitCount);
    }

    @Test
    void reportsScreenEdgeOverlapCenters() {
        TrackingBall ball = game.spawnBall(0, 0);
        CollisionHelper collisionHelper = new CollisionHelper(game);

        collisionHelper.checkBallIntersections(List.of(ball), gameProperties);

        assertEquals(List.of(new Point2D.Double(8, 0.5), new Point2D.Double(0.5, 8)),
                ball.intersections);
    }

    @Test
    void endsGameWhenBallIntersectsBottomEdge() {
        TrackingBall ball = game.spawnBall(100, 584);
        CollisionHelper collisionHelper = new CollisionHelper(game);

        collisionHelper.checkBallIntersections(List.of(ball), gameProperties);

        assertTrue(game.endGameCalled);
        assertEquals(List.of(new Point2D.Double(108, 599.5)), ball.intersections);
    }

    private static final class TrackingBall extends Ball {
        private final List<Point2D.Double> intersections = new ArrayList<>();

        private TrackingBall(double x, double y) {
            super(x, y);
        }

        @Override
        public void onIntersection(double x, double y) {
            intersections.add(new Point2D.Double(x, y));
        }
    }

    private static final class TrackingBlock extends Block {
        private int hitCount;

        private TrackingBlock(double x, double y) {
            super(x, y);
        }

        @Override
        public void onHit() {
            hitCount++;
        }
    }

    private static final class TrackingGame extends Game {
        private boolean endGameCalled;

        private TrackingBall spawnBall(double x, double y) {
            TrackingBall spawnedBall = new TrackingBall(x, y);
            ball = (Ball) addGameObject(spawnedBall);
            return spawnedBall;
        }

        @Override
        public void endGame() {
            endGameCalled = true;
        }
    }
}
