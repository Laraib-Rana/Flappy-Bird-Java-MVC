import java.awt.*;
import javax.swing.*;

public class GameView extends JPanel {

    // Model reference
    private GameModel model;

    // Menu buttons
    Rectangle easyButton;
    Rectangle mediumButton;
    Rectangle hardButton;
    Rectangle menuReturnButton;

    // Constructor
    public GameView(GameModel model) {

        this.model = model;

        setPreferredSize(new Dimension(
            model.getBoardWidth(),
            model.getBoardHeight()
        ));

        setFocusable(true);
        setFocusTraversalKeysEnabled(false);

        // Create menu buttons
        int buttonWidth = (int)(300 * model.getScale());
        int buttonHeight = (int)(65 * model.getScale());

        int buttonX = (model.getBoardWidth() - buttonWidth) / 2;
        int firstY = model.getBoardHeight() / 2 -
                     (int)(50 * model.getScale());

        easyButton = new Rectangle(
            buttonX, firstY, buttonWidth, buttonHeight
        );

        mediumButton = new Rectangle(
            buttonX,
            firstY + (int)(85 * model.getScale()),
            buttonWidth,
            buttonHeight
        );

        hardButton = new Rectangle(
            buttonX,
            firstY + (int)(170 * model.getScale()),
            buttonWidth,
            buttonHeight
        );

        // Game over menu button
        int returnButtonWidth = (int)(280 * model.getScale());
        int returnButtonHeight = (int)(50 * model.getScale());

        menuReturnButton = new Rectangle(
            (model.getBoardWidth() - returnButtonWidth) / 2,
            model.getBoardHeight() / 2 +
                (int)(145 * model.getScale()),
            returnButtonWidth,
            returnButtonHeight
        );
    }

    // Draw screen
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        if (model.getScreen() == GameModel.WELCOME) {
            drawWelcome(g2);
        }
        else if (model.getScreen() == GameModel.MENU) {
            drawMenu(g2);
        }
        else if (model.getScreen() == GameModel.PLAYING) {
            drawGameplay(g2);
        }
        else if (model.getScreen() == GameModel.GAME_OVER) {
            drawGameOver(g2);
        }

        // Developer credit on welcome screen
        if (model.getScreen() == GameModel.WELCOME) {
            drawDeveloperCredit(g2);
        }
    }

    // Draw background image
    private void drawBackground(Graphics g, Image image) {

        g.drawImage(
            image,
            0, 0,
            getWidth(), getHeight(),
            this
        );
    }

    // Draw centered text
    private void drawCentered(
        Graphics g,
        String message,
        int y,
        Font font,
        Color color
    ) {

        g.setFont(font);
        g.setColor(color);

        FontMetrics fm = g.getFontMetrics();

        int x = (model.getBoardWidth() -
                 fm.stringWidth(message)) / 2;

        g.drawString(message, x, y);
    }

    // Developer credit
    private void drawDeveloperCredit(Graphics g) {

        String credit = "( Made by Laraib Zahid )";

        g.setFont(new Font("Arial", Font.BOLD, 18));

        FontMetrics fm = g.getFontMetrics();

        int x = getWidth() - fm.stringWidth(credit) - 25;
        int y = getHeight() - 20;

        x = Math.max(10, x);
        y = Math.max(fm.getAscent() + 5, y);

        g.setColor(Color.WHITE);
        g.drawString(credit, x, y);
    }

    // WELCOME SCREEN
    private void drawWelcome(Graphics2D g) {

        // Draw the downloaded main-screen image here
        // Change its location/name in GameModel.java
        drawBackground(g, model.getWelcomeBackground());

        // Dark transparent overlay
        g.setColor(new Color(10, 20, 45, 130));
        g.fillRect(0, 0, getWidth(), getHeight());

        drawCentered(
            g,
            "FLAPPY BIRD",
            model.getBoardHeight() / 2 -
                (int)(60 * model.getScale()),
            new Font(
                "Arial",
                Font.BOLD,
                (int)(65 * model.getScale())
            ),
            Color.WHITE
        );

        drawCentered(
            g,
            "Press Enter To Continue",
            model.getBoardHeight() / 2 +
                (int)(30 * model.getScale()),
            new Font(
                "Arial",
                Font.BOLD,
                (int)(30 * model.getScale())
            ),
            new Color(255, 210, 70)
        );
    }

    // LEVEL SELECTION MENU
    private void drawMenu(Graphics2D g) {

        drawBackground(g, model.getEasyBackground());

        g.setColor(new Color(10, 20, 45, 175));
        g.fillRect(0, 0, getWidth(), getHeight());

        drawCentered(
            g,
            "Select Your Mode",
            model.getBoardHeight() / 2 -
                (int)(90 * model.getScale()),
            new Font(
                "Arial",
                Font.BOLD,
                (int)(45 * model.getScale())
            ),
            Color.WHITE
        );

        drawButton(
            g, easyButton, "EASY", new Color(45, 150, 75)
        );

        drawButton(
            g, mediumButton, "MEDIUM", new Color(220, 130, 35)
        );

        drawButton(
            g, hardButton, "HARD", new Color(110, 65, 160)
        );

        drawCentered(
            g,
            "Click to start a Level",
            hardButton.y + hardButton.height +
                (int)(45 * model.getScale()),
            new Font(
                "Arial",
                Font.PLAIN,
                (int)(18 * model.getScale())
            ),
            Color.WHITE
        );
    }

    // Draw buttons
    private void drawButton(
        Graphics2D g,
        Rectangle button,
        String text,
        Color color
    ) {

        g.setColor(color);

        g.fillRoundRect(
            button.x,
            button.y,
            button.width,
            button.height,
            25,
            25
        );

        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));

        g.drawRoundRect(
            button.x,
            button.y,
            button.width,
            button.height,
            25,
            25
        );

        g.setFont(new Font(
            "Arial",
            Font.BOLD,
            (int)(28 * model.getScale())
        ));

        FontMetrics fm = g.getFontMetrics();

        int textX = button.x +
            (button.width - fm.stringWidth(text)) / 2;

        int textY = button.y +
            (button.height + fm.getAscent()) / 2 - 4;

        g.drawString(text, textX, textY);
    }

    // GAMEPLAY SCREEN
    private void drawGameplay(Graphics2D g) {

        drawBackground(g, model.getCurrentBackground());

        // Draw bird
        g.drawImage(
            model.getBirdImage(),
            model.getBirdX(),
            model.getBirdY(),
            model.getBirdWidth(),
            model.getBirdHeight(),
            this
        );

        // Draw pipes
        for (GameModel.Pipe pipe : model.getPipes()) {

            g.drawImage(
                pipe.getImage(),
                pipe.getX(),
                pipe.getY(),
                pipe.getWidth(),
                pipe.getHeight(),
                this
            );
        }

        // Draw score
        g.setColor(Color.WHITE);

        g.setFont(new Font(
            "Arial",
            Font.BOLD,
            (int)(35 * model.getScale())
        ));

        g.drawString(
            String.valueOf((int)model.getScore()),
            20, 45
        );

        // Draw current mode
        g.setFont(new Font(
            "Arial",
            Font.BOLD,
            (int)(18 * model.getScale())
        ));

        g.drawString(
            model.getCurrentLevelName(),
            20, 75
        );

        // Display start instruction before gameplay
        if (model.isWaitingForStart()) {

            String message = "PRESS SPACE OR CLICK TO START";

            g.setFont(new Font(
                "Arial",
                Font.BOLD,
                (int)(25 * model.getScale())
            ));

            FontMetrics fm = g.getFontMetrics();

            int textWidth = fm.stringWidth(message);

            int panelWidth = textWidth +
                (int)(50 * model.getScale());

            int panelHeight = fm.getHeight() +
                (int)(25 * model.getScale());

            int panelX = (model.getBoardWidth() -
                          panelWidth) / 2;

            int panelY = model.getBoardHeight() / 2 +
                         (int)(75 * model.getScale());

            g.setColor(new Color(10, 20, 45, 190));

            g.fillRoundRect(
                panelX,
                panelY,
                panelWidth,
                panelHeight,
                30,
                30
            );

            g.setColor(new Color(255, 210, 70));

            g.drawRoundRect(
                panelX,
                panelY,
                panelWidth,
                panelHeight,
                30,
                30
            );

            g.setColor(Color.WHITE);

            int textX = (model.getBoardWidth() -
                         textWidth) / 2;

            int textY = panelY +
                (panelHeight - fm.getHeight()) / 2 +
                fm.getAscent();

            g.drawString(message, textX, textY);
        }
    }

    // GAME OVER SCREEN
    private void drawGameOver(Graphics2D g) {

        g.setColor(new Color(10, 20, 45));
        g.fillRect(0, 0, getWidth(), getHeight());

        drawCentered(
            g,
            "Game Over!",
            model.getBoardHeight() / 2 -
                (int)(75 * model.getScale()),
            new Font(
                "Arial",
                Font.BOLD,
                (int)(60 * model.getScale())
            ),
            Color.WHITE
        );

        drawCentered(
            g,
            "YOUR SCORE: " + (int)model.getScore(),
            model.getBoardHeight() / 2,
            new Font(
                "Arial",
                Font.BOLD,
                (int)(35 * model.getScale())
            ),
            new Color(255, 210, 70)
        );

        drawCentered(
            g,
            "LEVEL: " + model.getCurrentLevelName(),
            model.getBoardHeight() / 2 +
                (int)(45 * model.getScale()),
            new Font(
                "Arial",
                Font.BOLD,
                (int)(22 * model.getScale())
            ),
            Color.WHITE
        );

        drawCentered(
            g,
            "Press Enter to Restart",
            model.getBoardHeight() / 2 +
                (int)(100 * model.getScale()),
            new Font(
                "Arial",
                Font.BOLD,
                (int)(25 * model.getScale())
            ),
            Color.WHITE
        );

        drawButton(
            g,
            menuReturnButton,
            "MAIN MENU",
            new Color(45, 100, 160)
        );
    }
}
