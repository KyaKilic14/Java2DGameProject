package game;

import city.cs.engine.*;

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

            onLevelComplete.run();  // tell Game "level complete"
            world.stop();           // optional pause
        }
    }
}