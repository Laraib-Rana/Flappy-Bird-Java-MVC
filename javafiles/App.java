
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class App {

    public static void main(String[] args) {

        // Start GUI on Swing Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {

            // Get laptop screen dimensions
            Dimension screenSize =
                Toolkit.getDefaultToolkit().getScreenSize();

            int boardWidth = (int)(screenSize.width * 0.90);
            int boardHeight = (int)(screenSize.height * 0.90);

            // Create game window
            JFrame frame = new JFrame("Flappy Bird");

            frame.setSize(boardWidth, boardHeight);
            frame.setLocationRelativeTo(null);
            frame.setResizable(false);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            // Create MVC components
            GameModel model = new GameModel(
                boardWidth,
                boardHeight
            );

            GameView view = new GameView(model);

            GameController controller = new GameController(
                model,
                view,
                new SoundManager()
            );

            // Add View to game window
            frame.add(view);

            // Release resources when game closes
            frame.addWindowListener(new WindowAdapter() {

                @Override
                public void windowClosing(WindowEvent e) {
                    controller.closeGameResources();
                }
            });

            // Display game
            frame.setVisible(true);
            view.requestFocusInWindow();
        });
    }
}

//compile file
//javac App.java GameModel.java GameView.java GameController.java LevelSettings.java SoundManager.java
// run file
// java App
