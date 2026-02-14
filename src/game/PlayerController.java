package game;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class PlayerController extends KeyAdapter {

    private final summonWizard player;
    private boolean leftHeld;
    private boolean rightHeld;

    public PlayerController(summonWizard player) {
        this.player = player;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        System.out.println("Key pressed: " + e.getKeyCode());
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) {
            leftHeld = true;
            player.moveLeft();
        } else if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) {
            rightHeld = true;
            player.moveRight();
        } else if (code == KeyEvent.VK_SPACE || code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
            player.jump();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) leftHeld = false;
        if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) rightHeld = false;

        if (leftHeld && !rightHeld) player.moveLeft();
        else if (rightHeld && !leftHeld) player.moveRight();
        else player.stopMoving();
    }
}