package se.imperialpg.breakout.game.gamestate;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

import se.imperialpg.breakout.util.InputReceiver;
import se.imperialpg.breakout.util.TextDrawHelper;

/**
 * Class for rendering and selection game state options
 * call update and render each frame
 * 
 * @author Gustav Bååth
 */
public final class Menu implements InputReceiver {
    private static final int SELECTION_SPACING = 50;

    public enum Selection {
        PLAY,
        HIGHSCORE,
        QUIT
    }

    private Selection selected = Selection.PLAY;
    private Selection pendingSelection;

    // sent from Game

    /**
     * recieve input from game class, move selection or set new pending selection
     * 
     * @param event keyevent to process
     */
    @Override
    public void receiveInput(KeyEvent event) {
        if (event.getID() != KeyEvent.KEY_PRESSED) {
            return;
        }

        switch (event.getKeyCode()) {
            case KeyEvent.VK_UP, KeyEvent.VK_W -> moveSelection(-1);
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> moveSelection(1);
            case KeyEvent.VK_ENTER, KeyEvent.VK_SPACE -> pendingSelection = selected;
        }
    }

    /**
     * move the current selection up or down the options menu
     * 
     * @param direction the direction to move in
     */
    private void moveSelection(int direction) {
        Selection[] options = Selection.values();
        int selectedIndex = (selected.ordinal() + direction + options.length) % options.length;
        selected = options[selectedIndex];
    }

    /**
     * consumes the last selection and returns
     * 
     * @return last selected
     */
    public Selection consumeSelection() {
        Selection selection = pendingSelection;
        pendingSelection = null;
        return selection;
    }

    /**
     * renders title and option selections
     * all options render in the middle of the screen based on text length and
     * supplied screen width
     * 
     * @param graphics renderer to use
     * @param width    width of window
     * @param height   height of window
     */
    public void render(Graphics2D graphics, int width, int height) {
        // title
        TextDrawHelper.drawCenteredText(graphics, "BREAKOUT", width, height / 3, Font.BOLD, 48);

        // options
        Selection[] options = Selection.values();
        for (int i = 0; i < options.length; i++) {
            renderOption(graphics, options[i].name(), options[i], width,
                    height / 2 + i * SELECTION_SPACING);
        }
    }

    /**
     *
     * @param graphics renderer to use
     * @param metrics  font settings for the option
     * @param text     the text to render
     * @param option   selection enum
     * @param width    how much screen width pixels does the string take up
     * @param y        the y coordinate to render at
     */
    private void renderOption(Graphics2D graphics, String text,
            Selection option, int width, int y) {
        boolean isSelected = selected == option;

        if (isSelected) {
            TextDrawHelper.drawText(graphics, ">", width / 3, y,
                    Font.BOLD, 28);
        }

        TextDrawHelper.drawCenteredText(graphics, text, width, y, Font.BOLD, 28,
                isSelected ? Color.YELLOW : Color.WHITE);
    }
}
