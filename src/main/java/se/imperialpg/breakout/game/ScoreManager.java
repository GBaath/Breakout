package se.imperialpg.breakout.game;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class ScoreManager {
    private final Path scoreFilePath;
    private ArrayList<ScoreEntry> scores = new ArrayList<>();

    public ScoreManager() {
        this(Path.of("src/main/java/se/imperialpg/breakout/scores.txt"));
    }

    ScoreManager(Path scoreFilePath) {
        this.scoreFilePath = scoreFilePath;
    }

    public void submitScore(String playerName, int score) {
        scores.add(new ScoreEntry(playerName, score));
        SaveScores();
    }

    private void ensureScoreFileExists() throws IOException {
        Path parent = scoreFilePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        if (!Files.exists(scoreFilePath)) {
            Files.createFile(scoreFilePath);
        }
    }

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
            e.printStackTrace();
        }
    }

    public void resetScores() {
        scores.clear();
    }

    public void loadScores() {
        try {
            ensureScoreFileExists();
            try (BufferedReader reader = Files.newBufferedReader(scoreFilePath)) {
                scores = new ArrayList<>();
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length == 2) {
                        String playerName = parts[0];
                        int score = Integer.parseInt(parts[1]);
                        scores.add(new ScoreEntry(playerName, score));
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
