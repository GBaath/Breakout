package se.imperialpg.breakout.util;

public interface BallCollider {
    void onHit(CollisionHelper collisionHelper);

    boolean IsActive();
}
