
import javax.swing.*;
import java.awt.*;

public class LevelSettings {

    String levelName;

    Image background;
    Image bird;
    Image topPipe;
    Image bottomPipe;

    int pipeSpeed;
    int pipeGap;
    int pipeInterval;
    int pipeWidth;
    double gravity;

    LevelSettings(
        String levelName,
        String folder,
        int pipeSpeed,
        int pipeGap,
        int pipeInterval,
        int pipeWidth,
        double gravity
    ) {

        this.levelName = levelName;

        // Load images from the selected level folder
        background = new ImageIcon(
            "images/" + folder + "/background.png"
        ).getImage();

        bird = new ImageIcon(
            "images/" + folder + "/bird.png"
        ).getImage();

        topPipe = new ImageIcon(
            "images/" + folder + "/toppipe.png"
        ).getImage();

        bottomPipe = new ImageIcon(
            "images/" + folder + "/bottompipe.png"
        ).getImage();

        // Store difficulty settings
        this.pipeSpeed = pipeSpeed;
        this.pipeGap = pipeGap;
        this.pipeInterval = pipeInterval;
        this.pipeWidth = pipeWidth;
        this.gravity = gravity;
    }

    // EASY MODE
    // Original pipe width and slowest falling speed
    public static LevelSettings easy() {

        return new LevelSettings(
            "EASY",
            "easy",
            4,       // Pipe movement speed
            220,     // Space between pipes
            1900,    // Time between pipe creation
            64,      // Pipe width
            0.35     // Bird falling speed (gravity)
        );
    }

    // MEDIUM MODE
    // Wider pipes and slightly faster falling speed
    public static LevelSettings medium() {

        return new LevelSettings(
            "MEDIUM",
            "medium",
            6,       // Pipe movement speed
            180,     // Space between pipes
            1600,    // Time between pipe creation
            74,      // Pipe width
            0.50     // Bird falling speed (gravity)
        );
    }

    // HARD MODE
    // Widest pipes and fastest falling speed
    public static LevelSettings hard() {

        return new LevelSettings(
            "HARD",
            "hard",
            8,       // Pipe movement speed
            145,     // Space between pipes
            1350,    // Time between pipe creation
            84,      // Pipe width
            0.65     // Bird falling speed (gravity)
        );
    }
}
