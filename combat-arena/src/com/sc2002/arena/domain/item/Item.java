package com.sc2002.arena.domain.item;

import com.sc2002.arena.control.BattleContext;
import com.sc2002.arena.domain.combatant.Combatant;

import java.util.List;

public interface Item {
    String getName();

    String describe();

    void use(Combatant actor, List<Combatant> targets, BattleContext context);

    boolean isAvailable();

    void reset();
}
