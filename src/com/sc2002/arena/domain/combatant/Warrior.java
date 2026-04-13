package com.sc2002.arena.domain.combatant;

import com.sc2002.arena.control.BattleContext;
import com.sc2002.arena.domain.effect.StunEffect;
import com.sc2002.arena.domain.target.TargetType;

import java.util.List;

public final class Warrior extends Player {
    public Warrior() {
        super("Warrior", 260, 40, 20, 30);
    }

    @Override
    public String getSpecialSkillName() {
        return "Shield Bash";
    }

    @Override
    public TargetType getSpecialSkillTargetType() {
        return TargetType.SINGLE_ENEMY;
    }

    @Override
    protected void performSpecialSkill(List<Combatant> targets, BattleContext context) {
        if (targets.isEmpty()) {
            return;
        }

        Combatant target = targets.get(0);
        int rawDamage = Math.max(0, getAttack() - target.getDefense());
        target.receiveDamage(this, rawDamage, context);

        if (target.isAlive()) {
            target.addStatusEffect(new StunEffect(), context);
            context.log(target.getName() + " is stunned for the current turn and the next turn.");
        }
    }
}
