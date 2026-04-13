package com.sc2002.arena.domain.effect;

import com.sc2002.arena.control.BattleContext;
import com.sc2002.arena.domain.combatant.Combatant;

public interface StatusEffect {
    String getName();

    default int getAttackBonus() {
        return 0;
    }

    default int getDefenseBonus() {
        return 0;
    }

    default boolean preventsAction() {
        return false;
    }

    default int modifyIncomingDamage(Combatant target, Combatant attacker, int damage) {
        return damage;
    }

    default void onApply(Combatant target, BattleContext context) {
    }

    default void onExpire(Combatant target, BattleContext context) {
    }

    default void onTurnProcessed(Combatant target) {
    }

    default void onRoundEnded(Combatant target) {
    }

    boolean isExpired();
    
    default boolean isBuff() {
        return true;
    }
}
