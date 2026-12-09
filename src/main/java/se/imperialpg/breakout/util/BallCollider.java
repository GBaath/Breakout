package se.imperialpg.breakout.util;

/**
 * Interface for objects that can collide with a ball in the Breakout game.
 * BallCollider
 */
public interface BallCollider {
    void onHit(CollisionHelper collisionHelper);

    boolean IsActive();

    default int getScore() {
        return 0;
    }
}
