package se.imperialpg.breakout.game.gamestate;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

import se.imperialpg.breakout.util.InputReceiver;
import se.imperialpg.breakout.util.TextDrawHelper;

/**
 * Class for rendering the game over screen and handling player input for name
 * entry and actions.
 * 
 * @author Gustav Bååth
 */
public final class GameOver implements InputReceiver {
    public enum ActionCallback {
        RETURN_TO_MENU,
        SUBMIT_SCORE
    }

    private String playerName = "";
    private ActionCallback pendingAction;

    /**
     * Receives input events and updates the game state accordingly.
     * If precessing pressed input, call consumeAction to return the action to be
     * taken.
     *
     * @param event the key event to process
     */
    @Override
    public void receiveInput(KeyEvent event) {

        // handle typed input for player name
        if (event.getID() == KeyEvent.KEY_TYPED) {
            if (!Character.isISOControl(event.getKeyChar())) {
                playerName += event.getKeyChar();
            }
            return;
        }

        if (event.getID() != KeyEvent.KEY_PRESSED) {
            return;
        }

        // handle key presses for menu return and score submit
        switch (event.getKeyCode()) {
            case KeyEvent.VK_ESCAPE -> pendingAction = ActionCallback.RETURN_TO_MENU;
            case KeyEvent.VK_BACK_SPACE -> {
                if (!playerName.isEmpty()) {
                    playerName = playerName.substring(0, playerName.length() - 1);
                }
            }
            case KeyEvent.VK_ENTER -> {
                if (!playerName.isBlank()) {
                    pendingAction = ActionCallback.SUBMIT_SCORE;
                }
            }

        }
    }

    /**
     * Consumes the last action and returns it.
     * 
     * @return the last action callback, or null if none
     */
    public ActionCallback consumeAction() {
        ActionCallback action = pendingAction;
        pendingAction = null;
        return action;
    }

    /**
     * Returns the current player name.
     * 
     * @return
     */
    public String playerName() {
        return playerName;
    }

    /**
     * Resets the game over state, clearing the player name and pending action.
     */
    public void reset() {
        playerName = "";
        pendingAction = null;
    }

    /**
     * Renders the game over screen with the current score and player name.
     * 
     * @param graphics the graphics context to draw on
     * @param width    the width of the screen
     * @param height   the height of the screen
     * @param score    the score to display
     */
    public void render(Graphics2D graphics, int width, int height, int score) {
        int halfHeight = height / 2;

        TextDrawHelper.drawCenteredText(graphics, "GAME OVER", width,
                halfHeight, Font.BOLD, 48, Color.RED);
        TextDrawHelper.drawCenteredText(graphics, "Score: " + score, width,
                halfHeight + 40, Font.PLAIN, 24);
        TextDrawHelper.drawCenteredText(graphics, "Your name: " + playerName, width,
                halfHeight + 75, Font.PLAIN, 24);
        TextDrawHelper.drawCenteredText(graphics, "Press Enter to submit, Esc for menu", width,
                halfHeight + 110, Font.PLAIN, 18);
    }
}
