package com.sc2002.arena.domain.combatant;

import com.sc2002.arena.domain.action.Action;
import com.sc2002.arena.domain.action.BasicAttackAction;

public abstract class Enemy extends Combatant {
    private final Action actionStrategy;

    protected Enemy(String name, int maxHp, int baseAttack, int baseDefense, int speed) {
        this(name, maxHp, baseAttack, baseDefense, speed, new BasicAttackAction());
    }

    protected Enemy(String name, int maxHp, int baseAttack, int baseDefense, int speed, Action actionStrategy) {
        super(name, maxHp, baseAttack, baseDefense, speed);
        this.actionStrategy = actionStrategy;
    }

    public Action decideAction() {
        return actionStrategy;
    }
}
