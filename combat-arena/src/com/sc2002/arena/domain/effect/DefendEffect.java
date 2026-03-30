package com.sc2002.arena.domain.effect;

public final class DefendEffect extends AbstractRoundBasedEffect {
    public DefendEffect() {
        super(2);
    }

    @Override
    public String getName() {
        return "Defend";
    }

    @Override
    public int getDefenseBonus() {
        return 10;
    }
}
