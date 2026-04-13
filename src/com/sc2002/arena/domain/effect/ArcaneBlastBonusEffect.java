package com.sc2002.arena.domain.effect;

public final class ArcaneBlastBonusEffect implements StatusEffect {
    private final int amount;

    public ArcaneBlastBonusEffect(int amount) {
        this.amount = amount;
    }

    @Override
    public String getName() {
        return "Arcane Blast Bonus";
    }

    @Override
    public int getAttackBonus() {
        return amount;
    }

    @Override
    public boolean isExpired() {
        return false;
    }
}
