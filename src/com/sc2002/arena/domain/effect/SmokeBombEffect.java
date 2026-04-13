package com.sc2002.arena.domain.effect;

import com.sc2002.arena.domain.combatant.Combatant;
import com.sc2002.arena.domain.combatant.Enemy;

public final class SmokeBombEffect extends AbstractRoundBasedEffect {
    public SmokeBombEffect() {
        super(2);
    }

    @Override
    public String getName() {
        return "Smoke Bomb Invulnerability";
    }

    @Override
    public int modifyIncomingDamage(Combatant target, Combatant attacker, int damage) {
        return attacker instanceof Enemy ? 0 : damage;
    }
}
