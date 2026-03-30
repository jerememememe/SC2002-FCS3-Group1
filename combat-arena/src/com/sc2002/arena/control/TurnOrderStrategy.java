package com.sc2002.arena.control;

import com.sc2002.arena.domain.combatant.Combatant;

import java.util.List;

public interface TurnOrderStrategy {
    List<Combatant> determineOrder(List<Combatant> combatants);
}
