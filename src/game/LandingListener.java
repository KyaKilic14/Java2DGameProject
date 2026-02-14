package game;

import city.cs.engine.CollisionEvent;
import city.cs.engine.CollisionListener;
import city.cs.engine.StaticBody;

public class LandingListener implements CollisionListener {

    private final summonWizard player;

    public LandingListener(summonWizard player) {
        this.player = player;
    }

    @Override
    public void collide(CollisionEvent e) {

        // If the wizard collides with something static (ground/platform),
        // allow jumping again.
        if (e.getOtherBody() instanceof StaticBody) {
            player.landed();
        }
    }
}