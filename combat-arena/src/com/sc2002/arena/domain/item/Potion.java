package com.sc2002.arena.domain.item;

import com.sc2002.arena.control.BattleContext;
import com.sc2002.arena.domain.combatant.Combatant;
import com.sc2002.arena.domain.combatant.Player;
import com.sc2002.arena.domain.target.TargetType;

import java.util.List;

public final class Potion extends AbstractSingleUseItem {
    @Override
    public String getName() {
        return "Potion";
    }

    @Override
    public String describe() {
        return "Potion - Heal 100 HP";
    }

    @Override
    public TargetType getTargetType(Player player) {
        return TargetType.SELF;
    }

    @Override
    public void use(Combatant actor, List<Combatant> targets, BattleContext context) {
        actor.heal(100, context);
        markUsed();
    }
}
