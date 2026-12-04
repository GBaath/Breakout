package se.imperialpg.breakout.game.gamestate;

import java.awt.Font;
import java.awt.Graphics2D;
import java.util.List;

import se.imperialpg.breakout.util.ScoreEntry;
import se.imperialpg.breakout.util.TextDrawHelper;

/**
 * Class for rendering the high score list.
 * 
 * @author Gustav Bååth
 */
public final class ScoreList {

    /**
     * Renders the score list on the given graphics context.
     * 
     * @param graphics   the graphics context to draw on
     * @param width      the width of the area to draw in
     * @param height     the height of the area to draw in
     * @param highScores the list of high scores to display
     */
    public void render(Graphics2D graphics, int width, int height, List<ScoreEntry> highScores) {
        TextDrawHelper.drawCenteredText(graphics, "HIGH SCORES", width, height / 5, Font.BOLD, 40);

        if (highScores.isEmpty()) {
            TextDrawHelper.drawCenteredText(graphics, "No scores yet", width, height / 2, Font.PLAIN, 20);
        } else {
            int firstEntryY = height / 3;
            int entrySpacing = 30;
            for (int i = 0; i < highScores.size(); i++) {
                ScoreEntry entry = highScores.get(i);
                String scoreText = (i + 1) + ".  " + entry.playerName() + "  -  " + entry.score();
                TextDrawHelper.drawCenteredText(graphics, scoreText, width, firstEntryY + i * entrySpacing,
                        Font.PLAIN, 20);
            }
        }

        TextDrawHelper.drawCenteredText(graphics, "Press Esc to return to menu", width, height - 25, Font.PLAIN, 18);
    }
}
