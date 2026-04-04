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

    // Thin invisible vertical trigger line.
    private static final Shape SHAPE = new BoxShape(0.15f, 12f);
    private static final long MESSAGE_DURATION_MS = 2500;

    private boolean activated = false;
    private long messageUntilMs = 0;
    private Game game;
    private String label;
    private summonWizard player;

    public Checkpoint(World world, Vec2 position) {
        super(world);
        new GhostlyFixture(this, SHAPE);
        setPosition(position);

        // Fully invisible trigger line.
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

    @Override
    public void preStep(StepEvent e) {
        if (!activated && player != null && player.getPosition().x >= getPosition().x) {
            activated = true;
            player.activateCheckpoint(getPosition());
            messageUntilMs = System.currentTimeMillis() + MESSAGE_DURATION_MS;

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
        // not used
    }

    public boolean isActivated() {
        return activated;
    }

    public boolean shouldShowMessage() {
        return System.currentTimeMillis() < messageUntilMs;
    }
}
