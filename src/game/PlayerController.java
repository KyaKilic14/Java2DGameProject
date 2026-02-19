package game;

import city.cs.engine.StepEvent;
import city.cs.engine.StepListener;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class PlayerController extends KeyAdapter implements StepListener {

    private final summonWizard player;

    // Track held movement keys
    private boolean leftHeld;
    private boolean rightHeld;

    public PlayerController(summonWizard player) {
        this.player = player;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) {
            leftHeld = true;
        } else if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) {
            rightHeld = true;
        } else if (code == KeyEvent.VK_SPACE || code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
            player.jump();
        }

        applyMovement();
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) {
            leftHeld = false;
        }
        if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) {
            rightHeld = false;
        }

        applyMovement();
    }

    private void applyMovement() {
        if (leftHeld && !rightHeld) {
            player.moveLeft();
        } else if (rightHeld && !leftHeld) {
            player.moveRight();
        } else {
            player.stopMoving();
        }
    }

    @Override
    public void preStep(StepEvent stepEvent) {
        // Keep applying movement every physics step
        applyMovement();
    }

    @Override
    public void postStep(StepEvent stepEvent) {
        // not used
    }
}