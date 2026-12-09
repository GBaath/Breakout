package se.imperialpg.breakout.game;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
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
import se.imperialpg.breakout.game.gamestate.GameOver;
import se.imperialpg.breakout.game.gamestate.Menu;
import se.imperialpg.breakout.game.gamestate.ScoreList;
import se.imperialpg.breakout.level.Level;
import se.imperialpg.breakout.util.CollisionHelper;
import se.imperialpg.breakout.util.InputReceiver;
import se.imperialpg.breakout.util.ScoreEntry;
import se.imperialpg.breakout.util.ScoreManager;
import se.imperialpg.breakout.util.TextDrawHelper;

/**
 * Main game class that manages the game loop, state transitions, and rendering.
 * 
 * @author Gustav Bååth
 */
public class Game extends JPanel implements Runnable, KeyListener {
    private static final System.Logger LOGGER = System.getLogger(Game.class.getName());

    private static final int PADDLE_SIZE_DECREASE_PER_ROUND = 10;
    private static final int MIN_PADDLE_SIZE = 20;
    private final GameProperties gameProperties = new GameProperties(
            new GameProperties.WindowProperties(800, 600, 60),
            new GameProperties.DifficultyProperties(100, 300, 3, 8));

    private final CollisionHelper collisionHelper = new CollisionHelper(this);
    private final ScoreManager scoreManager = new ScoreManager();
    private List<ScoreEntry> highScores = List.of();

    private volatile GameState gameState = GameState.Menu; // start in menu
    private final ScoreList scoreList = new ScoreList();
    private final Menu menu = new Menu();
    private final GameOver gameOver = new GameOver();

    private final List<GameObject> objects = new ArrayList<>();
    private final Level level = new Level(gameProperties.windowProperties());
    protected Ball ball;

    private int score;
    private int highScore;
    private int roundNumber = 1;

    private volatile boolean running;
    private Thread gameThread;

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
    public synchronized void start() {
        if (running || (gameThread != null && gameThread.isAlive())) {
            LOGGER.log(System.Logger.Level.WARNING, "Game loop thread is already running.");
            return;
        }

        running = true;
        try {
            gameThread = new Thread(this, "gameloop");
            gameThread.start();
        } catch (IllegalThreadStateException | SecurityException e) {
            running = false;
            gameThread = null;
            LOGGER.log(System.Logger.Level.ERROR, "Unable to start the game loop thread.", e);
            throw e;
        }
    }

    /**
     * runs all init functions and spawn game objects
     */
    void initializeGame() {
        objects.clear();
        gameState = GameState.Game;
        score = 0;
        roundNumber = 1;
        spawnRound();
    }

    private void spawnRound() {
        GameProperties.DifficultyProperties difficulty = currentDifficultyProperties();
        objects.removeIf(object -> object instanceof Paddle || object instanceof Ball);

        int windowWidth = gameProperties.windowProperties().width();
        int windowHeight = gameProperties.windowProperties().height();
        int paddleY = windowHeight - 50;
        addGameObject(new Paddle((windowWidth - difficulty.paddleSize()) / 2.0, paddleY, difficulty));
        ball = (Ball) addGameObject(new Ball((windowWidth - 16) / 2.0, paddleY - 20, difficulty));
        level.initialize(this, difficulty);
    }

    void advanceRound() {
        roundNumber++;
        spawnRound();
    }

    public void addScore(int points) {
        score += points;
        if (score > highScore) {
            highScore = score;
        }
    }

    GameProperties.DifficultyProperties currentDifficultyProperties() {
        GameProperties.DifficultyProperties baseDifficulty = gameProperties.difficultyProperties();
        int completedRounds = roundNumber - 1;
        int paddleSize = Math.max(Math.min(MIN_PADDLE_SIZE, baseDifficulty.paddleSize()),
                baseDifficulty.paddleSize() - completedRounds * PADDLE_SIZE_DECREASE_PER_ROUND);
        int ballSpeed = baseDifficulty.ballSpeed()
                + completedRounds * Math.max(1, baseDifficulty.ballSpeed() / 10);
        return new GameProperties.DifficultyProperties(
                paddleSize,
                ballSpeed,
                baseDifficulty.blockRows(),
                baseDifficulty.blockColumns());
    }

    /**
     * set state to game over
     */
    public void endGame() {
        gameState = GameState.GameOver;
        gameOver.reset();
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
     * removes a gameobject from the subscription list
     * 
     * @param object the gameobject to remove
     */
    public void removeGameObject(GameObject object) {
        objects.remove(object);
    }

    /**
     * manages the game thread and update loops
     */
    @Override
    public void run() {
        try {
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
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        running = false;
                    }
                }
            }
        } catch (RuntimeException e) {
            LOGGER.log(System.Logger.Level.ERROR, "Unexpected failure in the game loop; stopping it.", e);
        } finally {
            running = false;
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
    void updateGame() {
        for (GameObject object : objects) {
            object.update(gameProperties.deltaTime());
        }
        collisionHelper.checkBallIntersections(objects, gameProperties);
        if (gameState == GameState.Game && level.isComplete()) {
            advanceRound();
        }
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

    private void renderGameOver(Graphics2D graphics) {
        renderObjectsAndHud(graphics);
        gameOver.render(graphics, gameProperties.windowProperties().width(),
                gameProperties.windowProperties().height(), score);
    }

    private void renderScoreList(Graphics2D graphics) {
        scoreList.render(graphics, getWidth(), getHeight(), highScores);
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
        TextDrawHelper.drawText(graphics, "Score: " + score, 20, 30, Font.BOLD, 18);
        TextDrawHelper.drawText(graphics, "High Score: " + highScore, 20, 55, Font.BOLD, 18);
        TextDrawHelper.drawText(graphics, "Round: " + roundNumber,
                gameProperties.windowProperties().width() - 180, 55, Font.BOLD, 18);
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

        // debug level completion
        if (event.getID() == KeyEvent.KEY_PRESSED && event.getKeyCode() == KeyEvent.VK_L) {
            for (var block : level.getBlocks()) {
                while (!block.isDestroyed()) {
                    block.onHit(collisionHelper);
                }
            }
        }

        synchronized (this) {
            for (GameObject object : objects) {
                if (object instanceof InputReceiver receiver) {
                    receiver.receiveInput(event);
                }
            }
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

    /**
     * Restart the game, submit the score, or return to the menu.
     */
    private void handleGameOverInput(KeyEvent event) {
        gameOver.receiveInput(event);
        var action = gameOver.consumeAction();

        if (action == GameOver.ActionCallback.RETURN_TO_MENU) {
            gameState = GameState.Menu;
        } else if (action == GameOver.ActionCallback.SUBMIT_SCORE) {
            scoreManager.submitScore(gameOver.playerName(), score);
            gameState = GameState.Menu;
        }
    }

    private void handleScoreListInput(KeyEvent event) {
        if (event.getKeyCode() == KeyEvent.VK_ESCAPE) {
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

    @Override
    public void keyReleased(KeyEvent event) {
        if (gameState == GameState.Game) {
            dispatchInput(event);
        }
    }

    @Override
    public void keyTyped(KeyEvent event) {
        if (gameState == GameState.GameOver) {
            gameOver.receiveInput(event);
        }
    }
}
