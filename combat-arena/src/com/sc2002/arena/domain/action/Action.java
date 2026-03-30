package com.sc2002.arena.domain.action;

import com.sc2002.arena.control.BattleContext;
import com.sc2002.arena.domain.combatant.Combatant;
import com.sc2002.arena.domain.item.Item;

import java.util.List;

public interface Action {
    String getName();

    void execute(Combatant actor, List<Combatant> targets, BattleContext context, Item item);
}
