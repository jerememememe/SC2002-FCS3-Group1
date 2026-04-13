package com.sc2002.arena.domain.action;

import com.sc2002.arena.control.BattleContext;
import com.sc2002.arena.domain.combatant.Combatant;
import com.sc2002.arena.domain.combatant.Player;
import com.sc2002.arena.domain.item.Item;
import com.sc2002.arena.domain.target.TargetType;

import java.util.List;

public final class BasicAttackAction implements Action {
    @Override
    public String getDisplayName(Player player) {
        return "Basic Attack";
    }

    @Override
    public TargetType getTargetType(Player player, Item item) {
        return TargetType.SINGLE_ENEMY;
    }

    @Override
    public void execute(Combatant actor, List<Combatant> targets, BattleContext context, Item item) {
        if (targets.isEmpty()) {
            return;
        }

        Combatant target = targets.get(0);
        int rawDamage = Math.max(0, actor.getAttack() - target.getDefense());
        context.log(actor.getName() + " uses Basic Attack on " + target.getName() + ".");
        target.receiveDamage(actor, rawDamage, context);
    }
}

