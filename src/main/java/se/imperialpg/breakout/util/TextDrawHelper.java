package se.imperialpg.breakout.util;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

/**
 * Helper class for drawing text on the screen in the Breakout game.
 * 
 * @author Gustav Bååth
 */
public final class TextDrawHelper {
    private static final String DEFAULT_FONT_FAMILY = "MonoSpaced";
    private static final Color DEFAULT_COLOR = Color.WHITE;

    private TextDrawHelper() {
    }

    /**
     * Draws text on the given graphics context at the specified coordinates with
     * the specified size.
     * 
     * @param graphics renderer to use
     * @param text     text to draw
     * @param x        x-coordinate
     * @param y        y-coordinate
     * @param size     font size
     */
    public static void drawText(Graphics2D graphics, String text, int x, int y, int size) {
        drawText(graphics, text, x, y, Font.PLAIN, size, DEFAULT_COLOR);
    }

    /**
     * Draws text on the given graphics context at the specified coordinates with
     * the specified style and size.
     * 
     * @param graphics renderer to use
     * @param text     text to draw
     * @param x        x-coordinate
     * @param y        y-coordinate
     * @param style    font style (e.g., Font.PLAIN, Font.BOLD)
     * @param size     font size
     */
    public static void drawText(Graphics2D graphics, String text, int x, int y, int style, int size) {
        drawText(graphics, text, x, y, style, size, DEFAULT_COLOR);
    }

    /**
     * Draws centered text on the given graphics context within the specified area
     * width at the specified y-coordinate with the specified style and size.
     * 
     * Default color.
     * 
     * @param graphics  renderer to use
     * @param text      text to draw
     * @param areaWidth width of the area within which to center the text
     * @param y         y-coordinate
     * @param style     font style (e.g., Font.PLAIN, Font.BOLD)
     * @param size      font size
     */
    public static void drawCenteredText(Graphics2D graphics, String text, int areaWidth, int y, int style, int size) {
        drawCenteredText(graphics, text, areaWidth, y, style, size, DEFAULT_COLOR);
    }

    /**
     * Draws centered text on the given graphics context within the specified area
     * width at the specified y-coordinate with the specified style, size, and
     * color.
     * 
     * @param graphics  renderer to use
     * @param text      text to draw
     * @param areaWidth width of the area within which to center the text
     * @param y         y-coordinate
     * @param style     font style (e.g., Font.PLAIN, Font.BOLD)
     * @param size      font size
     * @param color     color of the text
     */
    public static void drawCenteredText(Graphics2D graphics, String text, int areaWidth, int y, int style, int size,
            Color color) {
        graphics.setColor(color);
        graphics.setFont(new Font(DEFAULT_FONT_FAMILY, style, size));
        FontMetrics metrics = graphics.getFontMetrics();
        graphics.drawString(text, (areaWidth - metrics.stringWidth(text)) / 2, y);
    }

    /**
     * Draws text on the given graphics context at the specified coordinates with
     * the specified style, size, and color.
     * 
     * Internal use only. Use drawText or drawCenteredText for public usage.
     * 
     * @param graphics renderer to use
     * @param text     text to draw
     * @param x        x-coordinate
     * @param y        y-coordinate
     * @param style    font style (e.g., Font.PLAIN, Font.BOLD)
     * @param size     font size
     * @param color    color of the text
     */
    private static void drawText(Graphics2D graphics, String text, int x, int y, int style, int size, Color color) {
        graphics.setColor(color);
        graphics.setFont(new Font(DEFAULT_FONT_FAMILY, style, size));
        graphics.drawString(text, x, y);
    }
}
