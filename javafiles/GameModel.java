
import java.awt.Image;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import javax.swing.ImageIcon;

public class GameModel {

    // Game screen states
    public static final int WELCOME = 0;
    public static final int MENU = 1;
    public static final int PLAYING = 2;
    public static final int GAME_OVER = 3;

    // Private game state
    private int screen = WELCOME;

    // Board dimensions
    private int boardWidth;
    private int boardHeight;
    private double scale;

    // Separate image for the welcome/main screen
    private Image welcomeBackground;

    // Bird dimensions and position
    private int birdX;
    private int birdY;
    private int birdWidth;
    private int birdHeight;

    // Pipe dimensions
    private int pipeWidth;
    private int pipeHeight;

    // Bird class
    private class Bird {

        private int x;
        private int y;
        private int width;
        private int height;
        private Image img;

        Bird(Image img) {
            this.x = birdX;
            this.y = birdY;
            this.width = birdWidth;
            this.height = birdHeight;
            this.img = img;
        }
    }

    // Pipe class
    public static class Pipe {

        private int x;
        private int y;
        private int width;
        private int height;
        private Image img;
        private boolean passed = false;

        Pipe(Image img, int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.img = img;
        }

        // Pipe getters
        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }

        public int getWidth() {
            return width;
        }

        public int getHeight() {
            return height;
        }

        public Image getImage() {
            return img;
        }
    }

    // Game objects
    private Bird bird;
    private ArrayList<Pipe> pipes;
    private Random random = new Random();

    // Movement variables
    private int velocityX;

    // Decimal velocity allows smoother falling-speed differences
    private double velocityY;

    // Gravity controls how quickly the bird falls
    private double gravity;

    // Score
    private double score = 0;

    // Game settings
    private LevelSettings easyLevel;
    private LevelSettings mediumLevel;
    private LevelSettings hardLevel;
    private LevelSettings currentLevel;

    // Waiting for player to start
    private boolean waitingForStart = false;

    // Constructor
    public GameModel(int width, int height) {

        boardWidth = width;
        boardHeight = height;

        scale = boardHeight / 640.0;

        // CHANGE MAIN SCREEN IMAGE HERE:
        // Place your downloaded image at images/main-screen.png
        // If the image has another name, change the filename below.
        welcomeBackground = new ImageIcon(
            "images/Main.jpg"
        ).getImage();

        // Initial bird position and size
        birdX = boardWidth / 8;
        birdY = boardHeight / 2;

        birdWidth = (int)(34 * scale);
        birdHeight = (int)(30 * scale);

        // Initial pipe dimensions
        pipeWidth = (int)(64 * scale);
        pipeHeight = (int)(512 * scale);

        // Load all three level settings
        easyLevel = LevelSettings.easy();
        mediumLevel = LevelSettings.medium();
        hardLevel = LevelSettings.hard();

        pipes = new ArrayList<Pipe>();
    }

    // Start selected level
    public void startGame(LevelSettings level) {

        currentLevel = level;

        bird = new Bird(currentLevel.bird);

        // Increase bird height only in hard mode
        if (currentLevel == hardLevel) {
            bird.height = (int)(40 * scale);
        }

        bird.x = birdX;
        bird.y = birdY;

        // Set horizontal pipe movement speed
        velocityX = -(int)(currentLevel.pipeSpeed * scale);

        // Reset vertical movement
        velocityY = 0;

        // Set falling speed according to selected level
        // Easy = 0.35, Medium = 0.50, Hard = 0.65
        gravity = currentLevel.gravity * scale;

        // Set pipe width according to selected level
        // Easy = 64, Medium = 74, Hard = 84
        pipeWidth = (int)(currentLevel.pipeWidth * scale);

        pipeHeight = (int)(512 * scale);

        // Reset pipes and score
        pipes.clear();
        score = 0;

        // Wait for player to press Space or click
        waitingForStart = true;
        screen = PLAYING;
    }

    // Begin actual gameplay
    public void beginGameplay() {

        if (waitingForStart && screen == PLAYING) {

            waitingForStart = false;

            // Initial upward movement
            velocityY = -9 * scale;
        }
    }

    // Make the bird flap
    public void flap() {

        if (screen == PLAYING && !waitingForStart) {

            // Move bird upward when Space or mouse is pressed
            velocityY = -9 * scale;
        }
    }

    // Create pipes
    public void placePipes() {

        // Do not create pipes before gameplay starts
        if (currentLevel == null ||
            screen != PLAYING ||
            waitingForStart) {

            return;
        }

        int randomPipeY = (int)(
            -pipeHeight / 4 -
            random.nextDouble() * (pipeHeight / 2)
        );

        // Set gap according to selected level
        int openingSpace = (int)(
            currentLevel.pipeGap * scale
        );

        // Create top pipe
        Pipe topPipe = new Pipe(
            currentLevel.topPipe,
            boardWidth,
            randomPipeY,
            pipeWidth,
            pipeHeight
        );

        pipes.add(topPipe);

        // Create bottom pipe
        Pipe bottomPipe = new Pipe(
            currentLevel.bottomPipe,
            boardWidth,
            randomPipeY + pipeHeight + openingSpace,
            pipeWidth,
            pipeHeight
        );

        pipes.add(bottomPipe);
    }

    // Update bird and pipe movement
    public void move() {

        if (screen != PLAYING || waitingForStart) {
            return;
        }

        // Bird gravity
        velocityY += gravity;

        // Update bird position using decimal velocity
        bird.y += (int)Math.round(velocityY);

        // Prevent bird from going above the screen
        bird.y = Math.max(bird.y, 0);

        // Move pipes
        for (Pipe pipe : pipes) {

            pipe.x += velocityX;

            // Update score after passing pipes
            if (!pipe.passed &&
                bird.x > pipe.x + pipe.width) {

                score += 0.5;
                pipe.passed = true;
            }

            // Check collision with pipes
            if (collision(bird, pipe)) {

                screen = GAME_OVER;
                waitingForStart = false;
                return;
            }
        }

        // Check bottom boundary
        if (bird.y + bird.height > boardHeight) {

            screen = GAME_OVER;
            waitingForStart = false;
        }
    }

    // Collision detection
    private boolean collision(Bird a, Pipe b) {

        return a.x < b.x + b.width &&
               a.x + a.width > b.x &&
               a.y < b.y + b.height &&
               a.y + a.height > b.y;
    }

    // Show main menu
    public void showMenu() {

        screen = MENU;
    }

    // Return to main menu
    public void returnToMenu() {

        waitingForStart = false;
        pipes.clear();
        screen = MENU;
    }

    // GETTERS FOR VIEW AND CONTROLLER

    public int getScreen() {
        return screen;
    }

    public int getBoardWidth() {
        return boardWidth;
    }

    public int getBoardHeight() {
        return boardHeight;
    }

    public double getScale() {
        return scale;
    }

    public double getScore() {
        return score;
    }

    public boolean isWaitingForStart() {
        return waitingForStart;
    }

    public LevelSettings getEasyLevel() {
        return easyLevel;
    }

    public LevelSettings getMediumLevel() {
        return mediumLevel;
    }

    public LevelSettings getHardLevel() {
        return hardLevel;
    }

    public LevelSettings getCurrentLevel() {
        return currentLevel;
    }

    // Get original easy-level background
    public Image getEasyBackground() {
        return easyLevel.background;
    }

    // Get separate welcome-screen background
    public Image getWelcomeBackground() {
        return welcomeBackground;
    }

    // Get current level background
    public Image getCurrentBackground() {
        return currentLevel.background;
    }

    public String getCurrentLevelName() {
        return currentLevel.levelName;
    }

    public int getBirdX() {
        return bird.x;
    }

    public int getBirdY() {
        return bird.y;
    }

    public int getBirdWidth() {
        return bird.width;
    }

    public int getBirdHeight() {
        return bird.height;
    }

    public Image getBirdImage() {
        return bird.img;
    }

    // Return pipes as an unmodifiable list
    public List<Pipe> getPipes() {
        return Collections.unmodifiableList(pipes);
    }
}
