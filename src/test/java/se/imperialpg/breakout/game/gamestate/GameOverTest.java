package se.imperialpg.breakout.game.gamestate;

import java.awt.Canvas;
import java.awt.event.KeyEvent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

class GameOverTest {

    @Test
    void acceptsNameAndSubmitsOnlyNonBlankNames() {
        GameOver gameOver = new GameOver();
        gameOver.receiveInput(keyPressed(KeyEvent.VK_ENTER));
        assertNull(gameOver.consumeAction());

        gameOver.receiveInput(keyTyped('A'));
        gameOver.receiveInput(keyTyped('B'));
        gameOver.receiveInput(keyPressed(KeyEvent.VK_BACK_SPACE));
        gameOver.receiveInput(keyPressed(KeyEvent.VK_ENTER));

        assertEquals("A", gameOver.playerName());
        assertEquals(GameOver.ActionCallback.SUBMIT_SCORE, gameOver.consumeAction());
        assertNull(gameOver.consumeAction());
    }

    @Test
    void escapeRequestsMenuAndResetClearsNameAndAction() {
        GameOver gameOver = new GameOver();
        gameOver.receiveInput(keyTyped('A'));
        gameOver.receiveInput(keyPressed(KeyEvent.VK_ESCAPE));

        assertEquals(GameOver.ActionCallback.RETURN_TO_MENU, gameOver.consumeAction());
        gameOver.reset();
        assertEquals("", gameOver.playerName());
        assertNull(gameOver.consumeAction());
    }

    private static KeyEvent keyPressed(int keyCode) {
        return new KeyEvent(
                new Canvas(), KeyEvent.KEY_PRESSED, 0, 0, keyCode, KeyEvent.CHAR_UNDEFINED);
    }

    private static KeyEvent keyTyped(char character) {
        return new KeyEvent(
                new Canvas(), KeyEvent.KEY_TYPED, 0, 0, KeyEvent.VK_UNDEFINED, character);
    }
}
