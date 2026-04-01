package com.sc2002.arena.domain.combatant;

import com.sc2002.arena.control.BattleContext;
import com.sc2002.arena.domain.effect.ArcaneBlastBonusEffect;
import com.sc2002.arena.domain.target.TargetType;

import java.util.List;

public final class Wizard extends Player {
    public Wizard() {
        super("Wizard", 200, 50, 10, 20);
    }

    @Override
    public String getSpecialSkillName() {
        return "Arcane Blast";
    }

    @Override
    public TargetType getSpecialSkillTargetType() {
        return TargetType.ALL_ENEMIES;
    }

    @Override
    protected void performSpecialSkill(List<Combatant> targets, BattleContext context) {
        for (Combatant target : targets) {
            if (!target.isAlive()) {
                continue;
            }

            int rawDamage = Math.max(0, getAttack() - target.getDefense());
            target.receiveDamage(this, rawDamage, context);

            if (!target.isAlive()) {
                addStatusEffect(new ArcaneBlastBonusEffect(10), context);
                context.log(getName() + " gains +10 ATK until the end of the level.");
            }
        }
    }
}
