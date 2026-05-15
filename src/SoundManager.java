import javax.sound.sampled.*;
import java.io.File;

public class SoundManager {
    private Clip backgroundClip;
    private boolean isMuted = false;

    public void playBackgroundMusic(String filePath) {
        try {
            File musicPath = new File(filePath);
            if (musicPath.exists()) {
                AudioInputStream audioInput = AudioSystem.getAudioInputStream(musicPath);
                backgroundClip = AudioSystem.getClip();
                backgroundClip.open(audioInput);
                backgroundClip.loop(Clip.LOOP_CONTINUOUSLY); // Дууг тасралтгүй тоглуулах
                backgroundClip.start();
            } else {
                System.out.println("Дууны файл олдсонгүй: " + filePath);
            }
        } catch (Exception e) {
            System.out.println("Дуу тоглуулахад алдаа гарлаа.");
            e.printStackTrace();
        }
    }

    public void toggleMute() {
        if (backgroundClip != null) {
            if (isMuted) {
                backgroundClip.start();
                isMuted = false;
            } else {
                backgroundClip.stop();
                isMuted = true;
            }
        }
    }

    public boolean isMuted() { return isMuted; }
}