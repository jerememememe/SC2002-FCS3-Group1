package com.sc2002.arena.domain.effect;

public final class StunEffect extends AbstractTurnBasedEffect {
    public StunEffect() {
        super(2);
    }

    @Override
    public String getName() {
        return "Stunned";
    }

    @Override
    public boolean preventsAction() {
        return true;
    }
    @Override
    public boolean isBuff() {
        return false;
    }
}
