package com.sc2002.arena.domain.action;

import com.sc2002.arena.control.BattleContext;
import com.sc2002.arena.domain.combatant.Combatant;
import com.sc2002.arena.domain.combatant.Player;
import com.sc2002.arena.domain.item.Item;
import com.sc2002.arena.domain.target.TargetType;

import java.util.List;

public final class UseItemAction implements Action {
    @Override
    public String getDisplayName(Player player) {
        return "Use Item";
    }

    @Override
    public TargetType getTargetType(Player player, Item item) {
        if (item == null) {
            return TargetType.SELF;
        }
        return item.getTargetType(player);
    }

    @Override
    public void execute(Combatant actor, List<Combatant> targets, BattleContext context, Item item) {
        if (item == null) {
            context.log("No item selected.");
            return;
        }
        item.use(actor, targets, context);
    }
}
