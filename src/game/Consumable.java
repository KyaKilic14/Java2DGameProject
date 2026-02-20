package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;

public class Consumable extends StaticBody {

    // ----------------------------
    //  CONFIGURATION
    // ----------------------------

    // to be used when classes
    private int scoreValue;          // how many points it gives
    private boolean grantsAbility;   // does it give a power?
    private String abilityType;      // optional ability name

    public Consumable(World world, Shape shape, Vec2 position,
                      int scoreValue,
                      boolean grantsAbility,
                      String abilityType) {

        super(world, shape);
        setPosition(position);

        // this. means its specific to the constructor so forr this instance consumable
        this.scoreValue = scoreValue;
        this.grantsAbility = grantsAbility;
        this.abilityType = abilityType;
    }

    // ----------------------------
    //  GETTERS - When called returns value
    // ----------------------------

    public int getScoreValue() {
        return scoreValue;
    }

    public boolean grantsAbility() {
        return grantsAbility;
    }

    public String getAbilityType() {
        return abilityType;
    }
}