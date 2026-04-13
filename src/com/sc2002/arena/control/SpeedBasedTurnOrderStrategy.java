package com.sc2002.arena.control;

import com.sc2002.arena.domain.combatant.Combatant;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class SpeedBasedTurnOrderStrategy implements TurnOrderStrategy {
    @Override
    public List<Combatant> determineOrder(List<Combatant> combatants) {
        List<Combatant> ordered = new ArrayList<>(combatants);
        ordered.sort(Comparator.comparingInt(Combatant::getSpeed)
                .reversed()
                .thenComparing(Combatant::getName));
        return ordered;
    }
}
