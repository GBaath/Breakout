package se.imperialpg.breakout.entity;

import se.imperialpg.breakout.game.Game;
import se.imperialpg.breakout.game.GameObject;

import java.awt.Color;
import java.awt.Graphics2D;

public class Ball extends GameObject {

    private double velocityX;
    private double velocityY;
    private Game game;

    public double getVelocityX() {
        return velocityX;
    }

    public double getVelocityY() {
        return velocityY;
    }

    public void bounceX() {
        velocityX = velocityX * -1;
    }

    public void bounceY() {
        velocityY = velocityY * -1;
    }

    public Ball(double x, double y) {
        super(x, y, 16, 16);
        velocityY = -1;
        velocityX = 1;
    }

    @Override
    public void initialize(Game game) {
        this.game = game;
    }

    @Override
    public void update(double deltaTime) {
        x = x + velocityX;
        y = y + velocityY;
        if (x <= 0) {
            bounceX();
        }
        if (x >= 800) {
            bounceX();
        }
        if (y <= 0) {
            y = 0;
            bounceY();
        }
        if (y >= 600) {
            game.endGame();
        }

        for (GameObject object: game.getObjects()) {
            if (object instanceof Block block) {
                checkBlockCollision(block);
            }
        }
    }

    public void checkBlockCollision(Block block) {
        if (block.isDestroyed() == false && intersects(block) ) {
                bounceY();
                block.hit();
        }
    }

    public void onIntersection(double x, double y) {
    }

    @Override
    public void render(Graphics2D graphics) {
        graphics.setColor(Color.CYAN);
        graphics.fillOval((int) x, (int) y, width, height);
    }
}

