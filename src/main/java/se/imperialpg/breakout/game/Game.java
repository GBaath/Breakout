package se.imperialpg.breakout.game;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import se.imperialpg.breakout.entity.Ball;
import se.imperialpg.breakout.entity.Paddle;
import se.imperialpg.breakout.level.Level;

public class Game extends JPanel implements Runnable, KeyListener {

    private final List<GameObject> objects = new ArrayList<>();
    private final CollisionHelper collisionHelper = new CollisionHelper(this);
    private final GameProperties gameProperties = new GameProperties(
            new GameProperties.WindowProperties(800, 600, 60),
            new GameProperties.DifficultyProperties(100, 300, 3, 8));
    private final ScoreManager scoreManager = new ScoreManager();
    private List<ScoreEntry> highScores = List.of();

    private final Level level = new Level(gameProperties.windowProperties());
    private final Menu menu = new Menu();
    protected Ball ball;
    private volatile boolean running;
    private volatile GameState gameState = GameState.Menu; // start in menu

    // score things to extract later
    private int score;
    private int highScore;
    private String playerName = "";
    private int roundNumber = 1;

    private enum GameState {
        Menu,
        Game,
        GameOver,
        ScoreList
    }

    public Game() {
        // window settings

        setPreferredSize(new Dimension(
                gameProperties.windowProperties().width(),
                gameProperties.windowProperties().height()));
        setBackground(Color.BLACK);
        setFocusable(true);
        // setup keyevent listener
        addKeyListener(this);
    }

    public Ball getBall() {
        return ball;
    }

    /**
     * call to start the gameloothread
     */
    public void start() {
        running = true;
        // thread to manage framerate
        new Thread(this, "gameloop").start();
    }

    /**
     * runs all init functions and spawn game objects
     */
    private void initializeGame() {
        objects.clear();
        gameState = GameState.Game;
        score = 0;
        addGameObject(new Paddle(350, 550, gameProperties.difficultyProperties()));
        ball = (Ball) addGameObject(new Ball(390, 530));
        level.initialize(this, gameProperties.difficultyProperties());
    }

    /**
     * set state to game over
     */
    public void endGame() {
        gameState = GameState.GameOver;
        playerName = "";
        objects.clear();
    }

    /**
     * add a new gameobject and add to subscription list, calls initialize
     *
     * @param object the new gameobject to add
     */
    public GameObject addGameObject(GameObject object) {
        objects.add(object);
        object.initialize(this);
        return object;
    }

    /**
     * manages the game thread and update loops
     */
    @Override
    public void run() {
        long frameTime = gameProperties.deltaTime();

        while (running) {
            long start = System.currentTimeMillis();

            update();
            repaint();

            long elapsed = (System.currentTimeMillis() - start);
            long sleepTime = frameTime - elapsed;

            if (sleepTime > 0) {
                try {
                    Thread.sleep(sleepTime);
                } catch (InterruptedException ignored) {
                    running = false;
                }
            }
        }
    }

    /**
     * runs the update function for the current state
     */
    private void update() {
        switch (gameState) {
            case Menu -> updateMenu();
            case Game -> updateGame();
            case GameOver -> updateGameOver();
            case ScoreList -> updateScoreList();
        }
    }

    /**
     * check menu selection
     * we use this method to avoid references to Game from the Menu class
     */
    private void updateMenu() {
        // did we get a new selection last frame?
        Menu.Selection selection = menu.consumeSelection();

        if (selection != null) {
            switch (selection) {
                case PLAY -> initializeGame();
                case HIGHSCORE -> {
                    highScores = scoreManager.getTopScores();
                    gameState = GameState.ScoreList;
                }
                case QUIT -> {
                    running = false;
                    Window window = SwingUtilities.getWindowAncestor(this);
                    if (window != null) {
                        SwingUtilities.invokeLater(window::dispose);
                    }
                }
            }
        }
    }

    /**
     * updates all gameobjects from list
     */
    private void updateGame() {
        for (GameObject object : objects) {
            object.update(gameProperties.deltaTime());
        }
        collisionHelper.checkBallIntersections(objects, gameProperties);
    }

    private void updateGameOver() {
    }

    private void updateScoreList() {
    }

    /**
     * called from jpanel repaint
     *
     * @param graphics the <code>Graphics</code> object to protect
     */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        renderState((Graphics2D) graphics);
    }

    /**
     * switch for all render states
     *
     * @param graphics renderer to use
     */
    private void renderState(Graphics2D graphics) {
        switch (gameState) {
            case Menu -> renderMenu(graphics);
            case Game -> renderGame(graphics);
            case GameOver -> renderGameOver(graphics);
            case ScoreList -> renderScoreList(graphics);
        }
    }

    /**
     * bridge to menu.renderMenu
     *
     * @param graphics renderer to use
     */
    private void renderMenu(Graphics2D graphics) {
        menu.render(graphics, getWidth(), getHeight());
    }

    /**
     * bridge to game.renderGame
     *
     * @param graphics renderer to use
     */
    private void renderGame(Graphics2D graphics) {
        renderObjectsAndHud(graphics);
    }

    /**
     * renderObjectsAndHud + Gameovertexts
     * TODO clean
     * 
     * @param graphics renderer to use
     */
    private void renderGameOver(Graphics2D graphics) {
        // TODO remove this and place in highscore list somewher
        renderObjectsAndHud(graphics);

        // GO text
        graphics.setColor(Color.RED);
        graphics.setFont(new Font("Arial", Font.BOLD, 48));
        String text = "GAME OVER";
        FontMetrics metrics = graphics.getFontMetrics();
        // screen middle
        graphics.drawString(text,
                (gameProperties.windowProperties().width() - metrics.stringWidth(text)) / 2,
                gameProperties.windowProperties().height() / 2);

        graphics.setColor(Color.WHITE);
        graphics.setFont(new Font("Arial", Font.PLAIN, 24));
        String scoreText = "Score: " + score;
        metrics = graphics.getFontMetrics();
        graphics.drawString(scoreText,
                (gameProperties.windowProperties().width() - metrics.stringWidth(scoreText)) / 2,
                gameProperties.windowProperties().height() / 2 + 40);

        String nameText = "Your name: " + playerName;
        metrics = graphics.getFontMetrics();
        graphics.drawString(nameText,
                (gameProperties.windowProperties().width() - metrics.stringWidth(nameText)) / 2,
                gameProperties.windowProperties().height() / 2 + 75);

        graphics.setFont(new Font("Arial", Font.PLAIN, 18));
        String inputPrompt = "Press Enter to submit, Esc for menu";
        metrics = graphics.getFontMetrics();
        graphics.drawString(inputPrompt,
                (gameProperties.windowProperties().width() - metrics.stringWidth(inputPrompt)) / 2,
                gameProperties.windowProperties().height() / 2 + 110);
    }

    /**
     * bridge to game.RenderScorelist
     * TODO clean
     * 
     * @param graphics renderer to use
     */
    private void renderScoreList(Graphics2D graphics) {
        int width = getWidth();
        int height = getHeight();

        graphics.setColor(Color.WHITE);
        graphics.setFont(new Font("Arial", Font.BOLD, 40));
        String title = "HIGH SCORES";
        FontMetrics metrics = graphics.getFontMetrics();
        graphics.drawString(title, (width - metrics.stringWidth(title)) / 2, height / 5);

        graphics.setFont(new Font("Arial", Font.PLAIN, 20));
        metrics = graphics.getFontMetrics();
        if (highScores.isEmpty()) {
            String emptyMessage = "No scores yet";
            graphics.drawString(emptyMessage, (width - metrics.stringWidth(emptyMessage)) / 2, height / 2);
        } else {
            int firstEntryY = height / 3;
            int entrySpacing = 30;
            for (int i = 0; i < highScores.size(); i++) {
                ScoreEntry entry = highScores.get(i);
                String scoreText = (i + 1) + ".  " + entry.playerName() + "  -  " + entry.score();
                graphics.drawString(scoreText, (width - metrics.stringWidth(scoreText)) / 2,
                        firstEntryY + i * entrySpacing);
            }
        }

        graphics.setFont(new Font("Arial", Font.PLAIN, 18));
        String prompt = "Press Esc to return to menu";
        metrics = graphics.getFontMetrics();
        graphics.drawString(prompt, (width - metrics.stringWidth(prompt)) / 2, height - 25);
    }

    /**
     * calls the render function for each gameobject in list as well as render hud
     *
     * @param graphics renderer to use
     */
    private void renderObjectsAndHud(Graphics2D graphics) {
        for (GameObject object : objects) {
            object.render(graphics);
        }

        renderHud(graphics);
    }

    /**
     * renders hud elements
     *
     * @param graphics renderer to use
     */
    private void renderHud(Graphics2D graphics) {
        graphics.setColor(Color.WHITE);
        graphics.setFont(new Font("Arial", Font.BOLD, 18));
        graphics.drawString("Score: " + score, 20, 30);
        graphics.drawString("High Score: " + highScore, 20, 55);
        graphics.drawString("Round: " + roundNumber, gameProperties.windowProperties().width() - 180, 55);
    }

    /**
     * send Keyevents to all gameobjects
     * 
     * @param event
     */
    private void dispatchInput(KeyEvent event) {
        // debug endgame
        if (event.getKeyCode() == KeyEvent.VK_K)
            endGame();

        synchronized (this) {
            for (GameObject object : objects) {
                if (object instanceof InputReceiver receiver) {
                    receiver.receiveInput(event);
                }
            }
        }
    }

    /**
     * Restart the game, submit the score, or return to the menu.
     */
    private void handleGameOverInput(KeyEvent event) {
        /*
         * if (event.getKeyCode() == KeyEvent.VK_R) {
         * // initializeGame();
         * } else
         */
        if (event.getKeyCode() == KeyEvent.VK_ESCAPE) {
            gameState = GameState.Menu;
        } else if (event.getKeyCode() == KeyEvent.VK_BACK_SPACE && !playerName.isEmpty()) {
            playerName = playerName.substring(0, playerName.length() - 1);
        } else if (event.getKeyCode() == KeyEvent.VK_ENTER && !playerName.isBlank()) {
            scoreManager.submitScore(playerName, score);
            gameState = GameState.Menu;
        }
    }

    /**
     * bridge to handle pressedinput to gamestates
     *
     * @param event the event to be processed
     */
    @Override
    public void keyPressed(KeyEvent event) {
        switch (gameState) {
            case Menu -> handleMenuInput(event);
            case Game -> dispatchInput(event);
            case GameOver -> handleGameOverInput(event);
            case ScoreList -> handleScoreListInput(event);
        }
    }

    /**
     * send input to menu class
     * 
     * @param event event to send
     */
    private void handleMenuInput(KeyEvent event) {
        menu.receiveInput(event);
    }

    private void handleScoreListInput(KeyEvent event) {
        if (event.getKeyCode() == KeyEvent.VK_ESCAPE) {
            gameState = GameState.Menu;
        }
    }

    @Override
    public void keyReleased(KeyEvent event) {
        if (gameState == GameState.Game) {
            dispatchInput(event);
        }
    }

    @Override
    public void keyTyped(KeyEvent event) {
        if (gameState == GameState.GameOver && !Character.isISOControl(event.getKeyChar())) {
            playerName += event.getKeyChar();
        }
    }
}
