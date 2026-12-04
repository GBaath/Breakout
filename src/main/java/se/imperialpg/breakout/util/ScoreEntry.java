package se.imperialpg.breakout.util;

/**
 * Record representing a score entry in the high score list.
 * ScoreEntry
 * 
 * @param playerName the name of the player who achieved the score
 * @param score      the score achieved by the player
 */
public record ScoreEntry(String playerName, int score) {

}
