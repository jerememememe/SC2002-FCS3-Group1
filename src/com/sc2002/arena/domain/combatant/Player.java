package com.sc2002.arena.domain.combatant;

import com.sc2002.arena.control.BattleContext;
import com.sc2002.arena.domain.item.Item;
import com.sc2002.arena.domain.target.TargetType;

import java.util.ArrayList;
import java.util.List;

public abstract class Player extends Combatant {
    private final List<Item> inventory = new ArrayList<>();

    protected Player(String name, int maxHp, int baseAttack, int baseDefense, int speed) {
        super(name, maxHp, baseAttack, baseDefense, speed);
    }
    public void removeItem(Item item) {
        this.inventory.remove(item); 
    }
    public void setInventory(List<Item> items) {
        inventory.clear();
        inventory.addAll(items);
    }

    public List<Item> getInventory() {
        return List.copyOf(inventory);
    }

    public List<Item> getAvailableItems() {
        return inventory.stream().filter(Item::isAvailable).toList();
    }

    public void resetForBattle() {
        resetState();
        for (Item item : inventory) {
            item.reset();
        }
    }

    public abstract String getSpecialSkillName();

    public abstract TargetType getSpecialSkillTargetType();

    protected abstract void performSpecialSkill(List<Combatant> targets, BattleContext context);

    public void useSpecialSkill(List<Combatant> targets, BattleContext context, boolean fromPowerStone) {
        context.log(getName() + " uses " + getSpecialSkillName() + ".");
        performSpecialSkill(targets, context);
        if (!fromPowerStone) {
            activateSpecialSkillCooldown();
        }
    }
}
