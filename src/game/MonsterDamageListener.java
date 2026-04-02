package game;

import city.cs.engine.CollisionEvent;
import city.cs.engine.CollisionListener;

public class MonsterDamageListener implements CollisionListener {

    private final summonWizard hero;
    private final Game game;

    public MonsterDamageListener(summonWizard hero, Game game) {
        this.hero = hero;
        this.game = game;
    }

    @Override
    public void collide(CollisionEvent e) {

        if (e.getOtherBody() instanceof Monster monster) {
            hero.takeDamage(game.getMonsterDamage());
        }
    }
}