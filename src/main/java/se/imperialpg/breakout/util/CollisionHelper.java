package se.imperialpg.breakout.util;

import java.util.List;

import se.imperialpg.breakout.entity.Ball;
import se.imperialpg.breakout.game.Game;
import se.imperialpg.breakout.game.GameObject;
import se.imperialpg.breakout.game.GameProperties;

/**
 * Helper class for handling collision detection and response between the ball
 * and other game objects in the Breakout game.
 * CollisionHelper
 * 
 * @author Gustav Bååth
 */
public class CollisionHelper {
    private static final int TOP_UI_CLEARANCE = 70;

    private final Game game;

    public CollisionHelper(Game game) {
        this.game = game;
    }

    public Game getGame() {
        return game;
    }

    /**
     * Checks collision against ball, firing onintersect and onhit per hit
     * 
     * @param objects        objects to check collision against
     * @param gameProperties game properties for colliding with edge screen
     */
    public void checkBallIntersections(List<GameObject> objects, GameProperties gameProperties) {
        Ball ball = game.getBall();
        if (ball == null) {
            return;
        }

        // call hit for objects with collider
        for (GameObject object : objects) {
            if (object instanceof BallCollider collider) {
                if (!collider.IsActive()) {
                    continue;
                }

                if (checkIntersection(ball, object)) {
                    collider.onHit(this);
                    game.addScore(collider.getScore());
                }

            }
        }

        // check game edge cords
        int screenWidth = gameProperties.windowProperties().width();
        int screenHeight = gameProperties.windowProperties().height();
        checkIntersection(ball, 0, TOP_UI_CLEARANCE, screenWidth, 1);
        checkIntersection(ball, 0, TOP_UI_CLEARANCE, 1, screenHeight - TOP_UI_CLEARANCE);
        checkIntersection(ball, screenWidth - 1, TOP_UI_CLEARANCE, 1,
                screenHeight - TOP_UI_CLEARANCE);

        if (ball.getY() + ball.getHeight() >= screenHeight) {
            game.endGame();
        }
    }

    /**
     * check ball collision against other object, internal helper
     * 
     * @param ball  reference to ball
     * @param other other gameobject to intersect check
     * @return ball is intersecting
     */
    private boolean checkIntersection(Ball ball, GameObject other) {
        return checkIntersection(ball, other.getX(), other.getY(), other.getWidth(), other.getHeight());
    }

    /**
     * check ball intersection against coordinates
     * 
     * @param ball   ball reference
     * @param x      xcord
     * @param y      ycord
     * @param width  width of check intersecting object
     * @param height height of check intersecting object
     * @return ball is intersecting
     */
    private boolean checkIntersection(Ball ball, double x, double y, int width, int height) {

        // is ball within any bounds of coords?
        if (ball.getX() >= x + width
                || ball.getX() + ball.getWidth() <= x
                || ball.getY() >= y + height
                || ball.getY() + ball.getHeight() <= y) {
            return false;
        }

        // calculate intersection points
        double intersectionLeft = Math.max(ball.getX(), x);
        double intersectionRight = Math.min(ball.getX() + ball.getWidth(), x + width);
        double intersectionTop = Math.max(ball.getY(), y);
        double intersectionBottom = Math.min(ball.getY() + ball.getHeight(), y + height);

        // call ball function for bounce etc.
        ball.onIntersection(
                (intersectionLeft + intersectionRight) / 2.0,
                (intersectionTop + intersectionBottom) / 2.0);
        return true;
    }
}
