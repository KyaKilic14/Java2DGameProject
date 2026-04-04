package game;

import city.cs.engine.CollisionEvent;
import city.cs.engine.CollisionListener;

public class ProjectileCollisionListener implements CollisionListener {

    private final Game game;
    private final summonWizard hero;

    public ProjectileCollisionListener(Game game, summonWizard hero) {
        this.game = game;
        this.hero = hero;
    }

    @Override
    public void collide(CollisionEvent e) {

        if (e.getOtherBody() instanceof Monster monster) {
            monster.takeProjectileHit(hero);
            e.getReportingBody().destroy();
        }
    }
}
