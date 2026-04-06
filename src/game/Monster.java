package game;

import city.cs.engine.BodyImage;
import city.cs.engine.BoxShape;
import city.cs.engine.DynamicBody;
import city.cs.engine.StepEvent;
import city.cs.engine.StepListener;
import city.cs.engine.World;
import org.jbox2d.common.Vec2;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineListener;
import javax.sound.sampled.AudioFormat;
import java.io.File;
import java.io.ByteArrayInputStream;

public class Monster extends DynamicBody implements StepListener {

    // Hitbox sized to roughly match the sprite.
    private static final BoxShape MONSTER_SHAPE = new BoxShape(1.8f, 1.2f);

    private static final BodyImage MONSTER_IMAGE =
            new BodyImage("data/monster.png", 3.5f);

    private static final CachedSound DEATH_SOUND = loadSound("data/dieSound.wav");
    private static final CachedSound HIT_SOUND = loadSound("data/hitSound.wav");

    private static class CachedSound {
        final AudioFormat format;
        final byte[] data;
        final long frameLength;

        CachedSound(AudioFormat format, byte[] data, long frameLength) {
            this.format = format;
            this.data = data;
            this.frameLength = frameLength;
        }
    }

    private int damage;
    private float speed;
    private float chaseRange;
    private float jumpStrength;
    private float leftBound;
    private float rightBound;
    private boolean movingRight = true;
    private long lastJumpTime;
    private int hitsRemaining;
    private boolean dying;
    private long deathStartTimeMs;

    public Monster(World world, Vec2 position, float leftBound, float rightBound) {
        super(world, MONSTER_SHAPE);

        setPosition(position);
        addImage(MONSTER_IMAGE);
        world.addStepListener(this);

        this.damage = 25;
        this.speed = 0;
        this.chaseRange = 12f;
        this.jumpStrength = 10f;
        this.leftBound = leftBound;
        this.rightBound = rightBound;
        this.lastJumpTime = 0;
        this.hitsRemaining = 3 + (int) (Math.random() * 7); // Random durability between 3 and 9 hits
        this.dying = false;
        this.deathStartTimeMs = 0;
    }

    public int getDamage() {
        return damage;
    }

    public void setDamage(int damage) {
        this.damage = damage;
    }

    public boolean isDying() {
        return dying;
    }

    // Called when the monster is hit by a projectile.
    public void takeProjectileHit(summonWizard hero) {
        if (dying) {
            return;
        }

        hitsRemaining--;

        if (hitsRemaining <= 0) {
            startDeath(hero);
        } else {
            playHitSound();
        }
    }

    // Starts the death sequence (animation + reward).
    private void startDeath(summonWizard hero) {
        dying = true;
        deathStartTimeMs = System.currentTimeMillis();
        setGravityScale(0);
        setLinearVelocity(new Vec2(0, 0));
        hero.setShield(hero.getMaxShield());
        playDeathSound();
    }

    // Play death sound effect.
    private void playDeathSound() {
        playSoundAsync(DEATH_SOUND);
    }

    // Play hit sound effect.
    private void playHitSound() {
        playSoundAsync(HIT_SOUND);
    }

    // Plays a cached sound on a separate thread to avoid freezing the game.
    private void playSoundAsync(CachedSound sound) {
        if (sound == null || Game.soundMuted) {
            return; // Skip if muted or sound not loaded
        }

        Thread soundThread = new Thread(() -> {
            try {
                ByteArrayInputStream byteStream = new ByteArrayInputStream(sound.data);
                AudioInputStream audioStream = new AudioInputStream(byteStream, sound.format, sound.frameLength);
                Clip clip = AudioSystem.getClip();

                clip.addLineListener(new LineListener() {
                    @Override
                    public void update(LineEvent event) {
                        if (event.getType() == LineEvent.Type.STOP) {
                            clip.close();
                            try {
                                audioStream.close();
                            } catch (Exception ignored) {
                            }
                        }
                    }
                });

                clip.open(audioStream);
                clip.start();
            } catch (Exception ex) {
                System.out.println("Could not play sound: " + ex.getMessage());
            }
        });

        soundThread.setDaemon(true);
        soundThread.start();
    }

    // Loads a sound file into memory once to reduce playback delay.
    private static CachedSound loadSound(String path) {
        try {
            File soundFile = new File(path);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
            AudioFormat format = audioStream.getFormat();
            byte[] data = audioStream.readAllBytes();
            long frameLength = data.length / format.getFrameSize();
            audioStream.close();
            return new CachedSound(format, data, frameLength);
        } catch (Exception ex) {
            System.out.println("Could not preload sound: " + ex.getMessage());
            return null;
        }
    }

    public float getSpeed() {
        return speed;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    // Default movement behaviour when not chasing the player.
    public void patrol() {
        if (dying) {
            return;
        }
        Vec2 position = getPosition();

        if (movingRight) {
            setLinearVelocity(new Vec2(speed, getLinearVelocity().y));
            if (position.x >= rightBound) {
                movingRight = false;
            }
        } else {
            setLinearVelocity(new Vec2(-speed, getLinearVelocity().y));
            if (position.x <= leftBound) {
                movingRight = true;
            }
        }
    }

    public void chase(summonWizard hero) {
        if (dying) {
            return;
        }
        Vec2 monsterPos = getPosition();
        Vec2 heroPos = hero.getPosition();

        float dx = heroPos.x - monsterPos.x;
        float dy = heroPos.y - monsterPos.y;

        // If the player is out of range, continue patrolling
        if (Math.abs(dx) > chaseRange) {
            patrol();
            return;
        }

        // Move horizontally toward the player
        if (dx > 0) {
            setLinearVelocity(new Vec2(speed, getLinearVelocity().y));
        } else {
            setLinearVelocity(new Vec2(-speed, getLinearVelocity().y));
        }

        // Jump if the player is above, with a cooldown to prevent spam
        long now = System.currentTimeMillis();
        if (dy > 1.5f && now - lastJumpTime > 1200) {
            setLinearVelocity(new Vec2(getLinearVelocity().x, jumpStrength));
            lastJumpTime = now;
        }
    }
    // Handles death animation and keeps the monster upright during normal movement.
    @Override
    public void preStep(StepEvent e) {
        if (dying) {
            // Calculate how long the death animation has been running
            long elapsedMs = System.currentTimeMillis() - deathStartTimeMs;
            float progress = elapsedMs / 1000.0f;

            setLinearVelocity(new Vec2(0, 0));
            // Rotate once over the duration of the animation
            setAngle((float) (Math.PI * 2 * progress));

            // Shrink the sprite as it dies
            var img = getImages().isEmpty() ? null : getImages().get(0);
            if (img != null) {
                img.setScale(Math.max(0f, 1.0f - progress));
            }

            // Remove the monster after the animation finishes
            if (progress >= 1.0f) {
                destroy();
            }
            return;
        }

        setAngle(0);
        setAngularVelocity(0);
    }

    @Override
    public void postStep(StepEvent e) {
        // not used
    }
}