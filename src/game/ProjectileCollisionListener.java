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

        // If projectile hits a monster
        if (e.getOtherBody() instanceof Monster monster) {

            // Destroy monster
            monster.destroy();

            // Give shield reward
            hero.addShield(15);

            // Destroy projectile
            e.getReportingBody().destroy();
        }
    }
}
