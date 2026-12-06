package se.imperialpg.breakout.util;

import java.awt.event.KeyEvent;

/**
 * Interface for objects that can receive input events in the Breakout game.
 * InputReceiver
 */
public interface InputReceiver {
    void receiveInput(KeyEvent event);
}
