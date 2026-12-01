package se.imperialpg.breakout.game;

import se.imperialpg.breakout.entity.Ball;

import java.util.List;

public class CollisionHelper {
    private Ball ball;
    private Game game;

    public CollisionHelper(Game game) {
        this.game = game;
        ball = game.getBall();
    }

    /**
     * Checks collision against ball, firing onintersect and onhit per hit
     * 
     * @param objects        objects to check collision against
     * @param gameProperties game properties for colliding with edge screen
     */
    public void checkBallIntersections(List<GameObject> objects, GameProperties gameProperties) {
        if (ball == null) {
            return;
        }

        // call hit for objects with collider
        for (GameObject object : objects) {
            if (object instanceof BallCollider collider && checkIntersection(ball, object)) {
                collider.onHit();
            }
        }

        // check game edge cords
        int screenWidth = gameProperties.windowProperties().width();
        int screenHeight = gameProperties.windowProperties().height();
        checkIntersection(ball, 0, 0, screenWidth, 1);
        checkIntersection(ball, 0, 0, 1, screenHeight);
        checkIntersection(ball, screenWidth - 1, 0, 1, screenHeight);

        // bottom edge calls gameover
        if (checkIntersection(ball, 0, screenHeight - 1, screenWidth, 1)) {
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
        return checkIntersection(ball, other.x, other.y, other.width, other.height);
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
        if (ball.x >= x + width
                || ball.x + ball.width <= x
                || ball.y >= y + height
                || ball.y + ball.height <= y) {
            return false;
        }

        // calculate intersection points
        double intersectionLeft = Math.max(ball.x, x);
        double intersectionRight = Math.min(ball.x + ball.width, x + width);
        double intersectionTop = Math.max(ball.y, y);
        double intersectionBottom = Math.min(ball.y + ball.height, y + height);

        // call ball function for bounce etc.
        ball.onIntersection(
                (intersectionLeft + intersectionRight) / 2.0,
                (intersectionTop + intersectionBottom) / 2.0);
        return true;
    }
}
