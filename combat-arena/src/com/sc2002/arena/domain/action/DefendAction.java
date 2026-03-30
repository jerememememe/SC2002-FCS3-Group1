package com.sc2002.arena.domain.action;

import com.sc2002.arena.control.BattleContext;
import com.sc2002.arena.domain.combatant.Combatant;
import com.sc2002.arena.domain.effect.DefendEffect;
import com.sc2002.arena.domain.item.Item;

import java.util.List;

public final class DefendAction implements Action {
    @Override
    public String getName() {
        return "Defend";
    }

    @Override
    public void execute(Combatant actor, List<Combatant> targets, BattleContext context, Item item) {
        actor.addStatusEffect(new DefendEffect(), context);
        context.log(actor.getName() + " defends and gains +10 DEF for this round and the next round.");
    }
}
