package com.sc2002.arena.domain.action;

import com.sc2002.arena.control.BattleContext;
import com.sc2002.arena.domain.combatant.Combatant;
import com.sc2002.arena.domain.combatant.Player;
import com.sc2002.arena.domain.item.Item;

import java.util.List;

public final class SpecialSkillAction implements Action {
    @Override
    public String getName() {
        return "Special Skill";
    }

    @Override
    public void execute(Combatant actor, List<Combatant> targets, BattleContext context, Item item) {
        if (actor instanceof Player player) {
            player.useSpecialSkill(targets, context, false);
        }
    }
}
