package game;

import city.cs.engine.*;
import javax.sound.sampled.*;
import java.io.File;

public class PortalListener implements CollisionListener {

    private final World world;
    private final Runnable onLevelComplete;

    public PortalListener(World world, Runnable onLevelComplete) {
        this.world = world;
        this.onLevelComplete = onLevelComplete;
    }

    @Override
    public void collide(CollisionEvent e) {
        if (e.getOtherBody() instanceof Portal) {
            playTeleportSound();
            onLevelComplete.run();  // tell Game "level complete"
            world.stop();           // optional pause
        }
    }

    private void playTeleportSound() {
        new Thread(() -> {
            try {
                if (Game.soundMuted) return;

                File soundFile = new File("data/teleport.wav");
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
                Clip clip = AudioSystem.getClip();
                clip.open(audioStream);
                clip.start();
            } catch (Exception e) {
                System.out.println("Could not play teleport sound: " + e.getMessage());
            }
        }).start();
    }
}