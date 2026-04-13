
package com.sc2002.arena.domain.action;

import com.sc2002.arena.control.BattleContext;
import com.sc2002.arena.domain.combatant.Combatant;
import com.sc2002.arena.domain.combatant.Player;
import com.sc2002.arena.domain.item.Item;
import com.sc2002.arena.domain.target.TargetType;

import java.util.List;

public final class SpecialSkillAction implements Action {
    @Override
    public String getDisplayName(Player player) {
        return "Special Skill (" + player.getSpecialSkillName() + ")";
    }

    @Override
    public TargetType getTargetType(Player player, Item item) {
        return player.getSpecialSkillTargetType();
    }

    @Override
    public void execute(Combatant actor, List<Combatant> targets, BattleContext context, Item item) {
        if (actor instanceof Player player) {
            player.useSpecialSkill(targets, context, false);
        }
    }
}
