import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.*;

public class SoundManager {

    private final Map<String, Clip> soundEffects = new HashMap<>();

    private Clip backgroundClip;

    // multithreading: create a separate audio loading thread
    private final ExecutorService audioLoader =
        Executors.newSingleThreadExecutor();

    private boolean backgroundRequested = false;
    private boolean closed = false;

    public SoundManager() {

        // load sounds without blocking the game
        audioLoader.submit(() -> {

            loadEffect("flap", "sounds/flap.wav");
            loadEffect("hit", "sounds/hit.wav");
            loadEffect("point", "sounds/point.wav");

            // optional background music
            backgroundClip = loadClip("sounds/background.wav");

            synchronized (this) {
                startBackgroundIfReady();
            }
        });
    }

    // load audio file
    private Clip loadClip(String filePath) {

        File file = new File(filePath);

        if (!file.exists()) {
            return null;
        }

        try {
            AudioInputStream audioInput =
                AudioSystem.getAudioInputStream(file);

            Clip clip = AudioSystem.getClip();
            clip.open(audioInput);

            audioInput.close();

            return clip;

        } catch (UnsupportedAudioFileException |
                 IOException |
                 LineUnavailableException e) {

            System.out.println("Sound could not be loaded: " + filePath);
            return null;
        }
    }

    // load and store sound effects
    private void loadEffect(String name, String filePath) {

        Clip clip = loadClip(filePath);

        if (clip != null) {

            synchronized (this) {
                soundEffects.put(name, clip);
            }
        }
    }

    // synchronization: safely access shared sound clips
    public synchronized void playEffect(String name) {

        if (closed) {
            return;
        }

        Clip clip = soundEffects.get(name);

        if (clip != null) {

            if (clip.isRunning()) {
                clip.stop();
            }

            clip.setFramePosition(0);
            clip.start();
        }
    }

    // play continuous background music
    public synchronized void playBackgroundMusic() {

        if (closed) {
            return;
        }

        backgroundRequested = true;
        startBackgroundIfReady();
    }

    private synchronized void startBackgroundIfReady() {

        if (backgroundRequested &&
            backgroundClip != null &&
            !backgroundClip.isRunning()) {

            backgroundClip.setFramePosition(0);
            backgroundClip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    // stop background music
    public synchronized void stopBackgroundMusic() {

        backgroundRequested = false;

        if (backgroundClip != null &&
            backgroundClip.isRunning()) {

            backgroundClip.stop();
        }
    }

    // thread management: close audio resources and stop worker
    public synchronized void close() {

        closed = true;
        backgroundRequested = false;

        for (Clip clip : soundEffects.values()) {
            clip.stop();
            clip.close();
        }

        soundEffects.clear();

        if (backgroundClip != null) {
            backgroundClip.stop();
            backgroundClip.close();
        }

        audioLoader.shutdownNow();
    }
}