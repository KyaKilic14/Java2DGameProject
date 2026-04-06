package game;

import city.cs.engine.BoxShape;
import city.cs.engine.StepEvent;
import city.cs.engine.StepListener;
import city.cs.engine.Shape;
import city.cs.engine.World;
import city.cs.engine.StaticBody;
import city.cs.engine.GhostlyFixture;
import org.jbox2d.common.Vec2;
import java.awt.Color;

public class Checkpoint extends StaticBody implements StepListener {

    // Invisible vertical trigger used to detect when the player passes this point.
    private static final Shape SHAPE = new BoxShape(0.15f, 12f);
    // Duration (in ms) that the "checkpoint saved" message is shown.
    private static final long MESSAGE_DURATION_MS = 2500;

    // Internal state for activation, UI timing, and references.
    private boolean activated = false;
    private long messageUntilMs = 0;
    private Game game;
    private String label;
    private summonWizard player;

    public Checkpoint(World world, Vec2 position) {
        super(world);
        new GhostlyFixture(this, SHAPE);
        setPosition(position);

        // Make the checkpoint invisible (no visible body or outline).
        setFillColor(new Color(0, 0, 0, 0));
        setLineColor(new Color(0, 0, 0, 0));

        world.addStepListener(this);
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public void setPlayer(summonWizard player) {
        this.player = player;
    }

    // Checks each step if the player has crossed the checkpoint.
    @Override
    public void preStep(StepEvent e) {
        // Activate when the player passes the checkpoint on the x-axis.
        if (!activated && player != null && player.getPosition().x >= getPosition().x) {
            activated = true;
            // Update the player's respawn position.
            player.activateCheckpoint(getPosition());
            // Start timer for on-screen confirmation message.
            messageUntilMs = System.currentTimeMillis() + MESSAGE_DURATION_MS;

            // Save the checkpoint state for later loading.
            if (game != null) {
                String checkpointLabel = (label != null)
                        ? label
                        : "Level " + getWorld().getClass().getSimpleName() + " checkpoint @ x=" + Math.round(getPosition().x);
                game.saveCheckpointState(checkpointLabel);
            }
        }
    }

    @Override
    public void postStep(StepEvent e) {
        // Not used.
    }

    // Returns whether this checkpoint has already been triggered.
    public boolean isActivated() {
        return activated;
    }

    // Returns true while the "checkpoint saved" message should be displayed.
    public boolean shouldShowMessage() {
        return System.currentTimeMillis() < messageUntilMs;
    }
}
