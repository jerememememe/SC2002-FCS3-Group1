package com.sc2002.arena.domain.item;

import com.sc2002.arena.control.BattleContext;
import com.sc2002.arena.domain.combatant.Combatant;
import com.sc2002.arena.domain.combatant.Player;
import com.sc2002.arena.domain.target.TargetType;

import java.util.List;

public final class PowerStone extends AbstractSingleUseItem {
    @Override
    public String getName() {
        return "Power Stone";
    }

    @Override
    public String describe() {
        return "Power Stone - Trigger your special skill once without changing cooldown";
    }

    @Override
    public TargetType getTargetType(Player player) {
        return player.getSpecialSkillTargetType();
    }

    @Override
    public void use(Combatant actor, List<Combatant> targets, BattleContext context) {
        if (actor instanceof Player player) {
            context.log(player.getName() + " uses Power Stone.");
            player.freezeSpecialSkillCooldownForCurrentTurn();
            player.useSpecialSkill(targets, context, true);
            context.log("Special skill cooldown remains at " + player.getSpecialSkillCooldown() + ".");
            markUsed();
        }
    }
}
