package game;

import city.cs.engine.CollisionEvent;
import city.cs.engine.CollisionListener;

public class BushDamageListener implements CollisionListener {

    private final summonWizard hero;

    public BushDamageListener(summonWizard hero) {
        this.hero = hero;
    }

    @Override
    public void collide(CollisionEvent e) {

        // if hero touches a spikeBush, deal damage
        if (e.getOtherBody() instanceof spikeBush) {
            hero.takeDamage(10); // change number later (e.g. 5, 10, 20)
        }
    }
}