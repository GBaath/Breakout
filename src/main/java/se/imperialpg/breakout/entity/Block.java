package se.imperialpg.breakout.entity;

import se.imperialpg.breakout.game.Game;
import se.imperialpg.breakout.game.GameObject;
import se.imperialpg.breakout.game.BallCollider;

import java.awt.Color;
import java.awt.Graphics2D;

public class Block extends GameObject implements BallCollider {
    public Block(double x, double y) {
        super(x, y, 80, 20);
    }
    private int life =1;

    public void hit() {
        if (life >= 1) {
            life = life -1;
        }
    }

    public boolean isDestroyed() {
        if (life == 0) {
            return true;
        } else return false;
    }

    public int getLife() {
        return life;
    }

    @Override
    public void initialize(Game game) {

    }

    @Override
    public void update(double deltaTime) {
    }

    @Override
    public void onHit() {
    }

    @Override
    public void render(Graphics2D graphics) {
        if (!isDestroyed()) {
            graphics.setColor(Color.ORANGE);
            graphics.fillRect((int) x, (int) y, width, height);
        }
    }
}
