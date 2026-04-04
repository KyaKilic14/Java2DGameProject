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

        // Ignore collision with the hero who fired the projectile.
        // Other wise the orb can disappear immediately when it spawns
        if (e.getOtherBody() == hero) {
            return;
        }

        if (e.getOtherBody() instanceof Monster monster) {
            monster.takeProjectileHit(hero);
        }

        // Destroy projectile on any non-hero collision.
        e.getReportingBody().destroy();
    }
}
