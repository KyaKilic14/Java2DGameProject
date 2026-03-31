package game;

import city.cs.engine.CollisionEvent;
import city.cs.engine.CollisionListener;

public class MonsterDamageListener implements CollisionListener {

    private final summonWizard hero;

    public MonsterDamageListener(summonWizard hero) {
        this.hero = hero;
    }

    @Override
    public void collide(CollisionEvent e) {

        if (e.getOtherBody() instanceof Monster monster) {
            hero.takeDamage(monster.getDamage());
        }
    }
}