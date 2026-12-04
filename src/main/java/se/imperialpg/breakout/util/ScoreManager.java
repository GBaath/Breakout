package se.imperialpg.breakout.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Manages the high score list for the Breakout game, including loading, saving,
 * and submitting scores.
 * 
 * @author Gustav Bååth
 */
public class ScoreManager {
    private static final int TOP_SCORE_LIMIT = 10;
    private static final System.Logger LOGGER = System.getLogger(ScoreManager.class.getName());

    private final Path scoreFilePath;
    private ArrayList<ScoreEntry> scores = new ArrayList<>();

    /**
     * Creates a new score manager with the default score file path.
     */
    public ScoreManager() {
        this(defaultScoreFilePath());
    }

    // add a static method to get the default score file path based on the operating
    // system
    static Path defaultScoreFilePath() {
        String appData = System.getenv("APPDATA");
        Path appDataDirectory = appData == null || appData.isBlank()
                ? Path.of(System.getProperty("user.home"), ".breakout")
                : Path.of(appData, "Breakout");
        return appDataDirectory.resolve("scores.txt");
    }

    /**
     * Creates a new score manager with the specified score file path.
     *
     * @param scoreFilePath the path to the score file
     */
    ScoreManager(Path scoreFilePath) {
        this.scoreFilePath = scoreFilePath;
        loadScores();
    }

    /**
     * Submits a new score entry with the given player name and score, and saves the
     * scores to the file.
     * 
     * @param playerName the name of the player
     * @param score      the score achieved
     */
    public void submitScore(String playerName, int score) {
        scores.add(new ScoreEntry(playerName, score));
        SaveScores();
    }

    /**
     * Returns a list of the top scores, sorted in descending order and limited to
     * the top 10 entries.
     * 
     * @return a list of the top score entries
     */
    public List<ScoreEntry> getTopScores() {
        return scores.stream()
                .sorted(Comparator.comparingInt(ScoreEntry::score).reversed())
                .limit(TOP_SCORE_LIMIT)
                .toList();
    }

    /**
     * Ensures that the score file exists, creating it if necessary.
     * 
     * @throws IOException if an I/O error occurs
     */
    private void ensureScoreFileExists() throws IOException {
        Path parent = scoreFilePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        if (!Files.exists(scoreFilePath)) {
            try (InputStream initialScores = ScoreManager.class.getResourceAsStream("/scores.txt")) {
                if (initialScores == null) {
                    Files.createFile(scoreFilePath);
                } else {
                    Files.copy(initialScores, scoreFilePath);
                }
            }
        }
    }

    /**
     * Saves the current scores to the score file.
     */
    public void SaveScores() {
        try {
            ensureScoreFileExists();
            try (BufferedWriter writer = Files.newBufferedWriter(scoreFilePath)) {
                for (ScoreEntry entry : scores) {
                    writer.write(entry.playerName() + "," + entry.score());
                    writer.newLine();
                }
                writer.flush();
            }
        } catch (IOException e) {
            LOGGER.log(System.Logger.Level.ERROR, "Unable to save scores to " + scoreFilePath, e);
        }
    }

    /**
     * Resets the scores list.
     */
    public void resetScores() {
        scores.clear();
    }

    /**
     * Loads the scores from the score file.
     */
    public void loadScores() {
        ArrayList<ScoreEntry> loadedScores = new ArrayList<>();
        try {
            ensureScoreFileExists();
            try (BufferedReader reader = Files.newBufferedReader(scoreFilePath)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length == 2) {
                        try {
                            loadedScores.add(new ScoreEntry(parts[0], Integer.parseInt(parts[1])));
                        } catch (NumberFormatException e) {
                            LOGGER.log(System.Logger.Level.WARNING,
                                    "Skipping malformed score entry in " + scoreFilePath + ": " + line, e);
                        }
                    }
                }
            }
            scores = loadedScores;
        } catch (IOException e) {
            LOGGER.log(System.Logger.Level.ERROR, "Unable to load scores from " + scoreFilePath, e);
        }
    }
}
