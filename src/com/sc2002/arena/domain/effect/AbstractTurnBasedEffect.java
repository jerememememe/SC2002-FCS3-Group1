package com.sc2002.arena.domain.effect;

import com.sc2002.arena.domain.combatant.Combatant;

public abstract class AbstractTurnBasedEffect implements StatusEffect {
    private int remainingTurns;

    protected AbstractTurnBasedEffect(int remainingTurns) {
        this.remainingTurns = remainingTurns;
    }

    @Override
    public void onTurnProcessed(Combatant target) {
        remainingTurns--;
    }

    @Override
    public boolean isExpired() {
        return remainingTurns <= 0;
    }
}
