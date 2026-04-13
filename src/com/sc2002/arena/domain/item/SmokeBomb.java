package com.sc2002.arena.domain.item;

import com.sc2002.arena.control.BattleContext;
import com.sc2002.arena.domain.combatant.Combatant;
import com.sc2002.arena.domain.combatant.Player;
import com.sc2002.arena.domain.effect.SmokeBombEffect;
import com.sc2002.arena.domain.target.TargetType;

import java.util.List;

public final class SmokeBomb extends AbstractSingleUseItem {
    @Override
    public String getName() {
        return "Smoke Bomb";
    }

    @Override
    public String describe() {
        return "Smoke Bomb - Enemy attacks deal 0 damage this round and next round";
    }

    @Override
    public TargetType getTargetType(Player player) {
        return TargetType.SELF;
    }

    @Override
    public void use(Combatant actor, List<Combatant> targets, BattleContext context) {
        actor.addStatusEffect(new SmokeBombEffect(), context);
        context.log(actor.getName() + " uses Smoke Bomb. Enemy attacks deal 0 damage this round and the next round.");
        markUsed();
    }
}
