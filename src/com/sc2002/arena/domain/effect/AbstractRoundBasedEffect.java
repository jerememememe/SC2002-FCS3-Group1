package com.sc2002.arena.domain.effect;

import com.sc2002.arena.domain.combatant.Combatant;

public abstract class AbstractRoundBasedEffect implements StatusEffect {
    private int remainingRounds;

    protected AbstractRoundBasedEffect(int remainingRounds) {
        this.remainingRounds = remainingRounds;
    }

    @Override
    public void onRoundEnded(Combatant target) {
        remainingRounds--;
    }

    @Override
    public boolean isExpired() {
        return remainingRounds <= 0;
    }
}
