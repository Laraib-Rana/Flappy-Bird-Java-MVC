import java.awt.event.*;
import javax.swing.Timer;
public class GameController implements ActionListener, KeyListener, MouseListener {
    // MVC components
    private GameModel model;
    private GameView view;

    // Sound manager
    private SoundManager soundManager;

    // Game timers
    private Timer gameLoop;
    private Timer placePipeTimer;

    // Constructor
    public GameController(
        GameModel model,
        GameView view,
        SoundManager soundManager
    ) {

        this.model = model;
        this.view = view;
        this.soundManager = soundManager;

        // Connect keyboard and mouse controls to View
        view.addKeyListener(this);
        view.addMouseListener(this);

        // Game loop timer
        gameLoop = new Timer(1000 / 60, this);

        // Pipe generation timer
        placePipeTimer = new Timer(1500, this);
    }

    // Start selected level
    public void startGame(LevelSettings level) {

        model.startGame(level);

        // Set pipe timer according to selected level
        placePipeTimer.setDelay(level.pipeInterval);
        placePipeTimer.setInitialDelay(level.pipeInterval);

        // Wait for player to start
        placePipeTimer.stop();
        gameLoop.start();

        // Play background music
        soundManager.playBackgroundMusic();

        view.requestFocusInWindow();
        view.repaint();
    }

    // Begin actual gameplay
    public void beginGameplay() {

        if (model.isWaitingForStart() &&
            model.getScreen() == GameModel.PLAYING) {

            model.beginGameplay();

            // Start pipe generation
            placePipeTimer.start();

            // Play flap sound
            soundManager.playEffect("flap");

            view.repaint();
        }
    }

    // Finish game
    public void finishGame() {

        if (model.getScreen() == GameModel.GAME_OVER) {

            gameLoop.stop();
            placePipeTimer.stop();

            soundManager.stopBackgroundMusic();
            soundManager.playEffect("hit");
        }
    }

    // Return to main menu
    public void returnToMenu() {

        gameLoop.stop();
        placePipeTimer.stop();

        model.returnToMenu();

        soundManager.stopBackgroundMusic();

        view.requestFocusInWindow();
        view.repaint();
    }

    // Close game resources
    public void closeGameResources() {

        gameLoop.stop();
        placePipeTimer.stop();

        soundManager.close();
    }

    // Timer events
    @Override
    public void actionPerformed(ActionEvent e) {

        // Generate pipes
        if (e.getSource() == placePipeTimer) {

            if (model.getScreen() == GameModel.PLAYING &&
                !model.isWaitingForStart()) {

                model.placePipes();
            }
        }

        // Update game
        else if (e.getSource() == gameLoop) {

            if (model.getScreen() == GameModel.PLAYING &&
                !model.isWaitingForStart()) {

                double previousScore = model.getScore();

                model.move();

                // Play point sound when score increases
                if ((int)model.getScore() > (int)previousScore) {
                    soundManager.playEffect("point");
                }

                // Check whether game has ended
                if (model.getScreen() == GameModel.GAME_OVER) {
                    finishGame();
                }
            }
        }

        // Refresh View
        view.repaint();
    }

    // Keyboard controls
    @Override
    public void keyPressed(KeyEvent e) {

        // Space key
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {

            // Start gameplay
            if (model.getScreen() == GameModel.PLAYING &&
                model.isWaitingForStart()) {

                beginGameplay();
            }

            // Bird jump
            else if (model.getScreen() == GameModel.PLAYING &&
                     !model.isWaitingForStart()) {

                model.flap();

                soundManager.playEffect("flap");
            }
        }

        // Enter key
        if (e.getKeyCode() == KeyEvent.VK_ENTER) {

            // Welcome screen
            if (model.getScreen() == GameModel.WELCOME) {

                model.showMenu();
            }

            // Restart game
            else if (model.getScreen() == GameModel.GAME_OVER) {

                startGame(model.getCurrentLevel());
            }
        }

        view.repaint();
    }

    // Mouse controls
    @Override
    public void mousePressed(MouseEvent e) {

        // Level selection
        if (model.getScreen() == GameModel.MENU) {

            if (view.easyButton.contains(e.getPoint())) {
                startGame(model.getEasyLevel());
            }

            else if (view.mediumButton.contains(e.getPoint())) {
                startGame(model.getMediumLevel());
            }

            else if (view.hardButton.contains(e.getPoint())) {
                startGame(model.getHardLevel());
            }
        }

        // Start gameplay with a click
        else if (model.getScreen() == GameModel.PLAYING &&
                 model.isWaitingForStart()) {

            beginGameplay();
        }

        // Return to menu
        else if (model.getScreen() == GameModel.GAME_OVER) {

            if (view.menuReturnButton.contains(e.getPoint())) {
                returnToMenu();
            }
        }

        view.requestFocusInWindow();
        view.repaint();
    }

    // Required interface methods
    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void mouseClicked(MouseEvent e) {}

    @Override
    public void mouseReleased(MouseEvent e) {}

    @Override
    public void mouseEntered(MouseEvent e) {}

    @Override
    public void mouseExited(MouseEvent e) {}
}
