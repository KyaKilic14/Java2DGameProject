package game;

import city.cs.engine.CollisionEvent;
import city.cs.engine.CollisionListener;

// Handles projectile collisions with enemies and other objects.
public class ProjectileCollisionListener implements CollisionListener {

    private final Game game;
    private final summonWizard hero;

    // Stores references to the game and the player who fired the projectile.
    public ProjectileCollisionListener(Game game, summonWizard hero) {
        this.game = game;
        this.hero = hero;
    }

    // Called when the projectile collides with another body.
    @Override
    public void collide(CollisionEvent e) {

        // Ignore collision with the player who fired the projectile.
        // Prevents the orb from disappearing immediately after spawning.
        if (e.getOtherBody() == hero) {
            return;
        }

        // Apply damage if the projectile hits a monster.
        if (e.getOtherBody() instanceof Monster monster) {
            monster.takeProjectileHit(hero);
        }

        // Destroy the projectile after any valid collision.
        e.getReportingBody().destroy();
    }
}
