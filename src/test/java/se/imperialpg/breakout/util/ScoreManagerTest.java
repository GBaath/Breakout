package se.imperialpg.breakout.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ScoreManagerTest {
    @TempDir
    Path tempDir;

    @Test
    void defaultScoreFileIsStoredInPerUserAppDataDirectory() {
        String appData = System.getenv("APPDATA");
        Path appDataDirectory = appData == null || appData.isBlank()
                ? Path.of(System.getProperty("user.home"), ".breakout")
                : Path.of(appData, "Breakout");

        assertEquals(appDataDirectory.resolve("scores.txt"), ScoreManager.defaultScoreFilePath());
    }

    @Test
    void constructorWithNullScoreFilePathThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new ScoreManager(null));
    }

    @Test
    void submitScoreAndSaveScoresWriteSubmittedEntries() throws IOException {
        Path scoreFile = tempDir.resolve("scores.txt");
        ScoreManager scoreManager = new ScoreManager(scoreFile);

        scoreManager.submitScore("GurraB", 120);
        scoreManager.submitScore("Steffe M.", 95);
        scoreManager.SaveScores();

        assertEquals(List.of("GurraB,120", "Steffe M.,95"), Files.readAllLines(scoreFile));
    }

    @Test
    void loadScoresKeepsValidEntriesAndSkipsRowsWithWrongFieldCount() throws IOException {
        Path scoreFile = tempDir.resolve("scores.txt");
        Files.write(scoreFile, List.of("GurraB,120", "invalid", "Steffe M.,95,extra", "Broken,not-a-number"));
        ScoreManager scoreManager = new ScoreManager(scoreFile);

        scoreManager.loadScores();
        scoreManager.SaveScores();

        assertEquals(List.of("GurraB,120"), Files.readAllLines(scoreFile));
    }

    @Test
    void resetScoresClearsLoadedEntries() throws IOException {
        Path scoreFile = tempDir.resolve("scores.txt");
        Files.write(scoreFile, List.of("GurraB,120"));
        ScoreManager scoreManager = new ScoreManager(scoreFile);

        scoreManager.loadScores();
        scoreManager.resetScores();
        scoreManager.SaveScores();

        assertEquals(List.of(), Files.readAllLines(scoreFile));
    }

    @Test
    void getTopScoresSortsDescendingAndLimitsToTenEntries() {
        Path scoreFile = tempDir.resolve("scores.txt");
        ScoreManager scoreManager = new ScoreManager(scoreFile);
        for (int score = 0; score < 12; score++) {
            scoreManager.submitScore("Player" + score, score);
        }

        List<ScoreEntry> topScores = new ScoreManager(scoreFile).getTopScores();

        assertEquals(10, topScores.size());
        assertEquals(new ScoreEntry("Player11", 11), topScores.get(0));
        assertEquals(new ScoreEntry("Player2", 2), topScores.get(9));
    }

    @Test
    void getTopScoresReturnsAnUnmodifiableList() {
        ScoreManager scoreManager = new ScoreManager(tempDir.resolve("scores.txt"));

        assertThrows(UnsupportedOperationException.class,
                () -> scoreManager.getTopScores().add(new ScoreEntry("GurraB", 120)));
    }
}
