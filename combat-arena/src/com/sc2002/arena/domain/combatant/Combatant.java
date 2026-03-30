package com.sc2002.arena.domain.combatant;

import com.sc2002.arena.control.BattleContext;
import com.sc2002.arena.domain.effect.StatusEffect;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public abstract class Combatant {
    private final String name;
    private final int maxHp;
    private final int baseAttack;
    private final int baseDefense;
    private final int speed;
    private final List<StatusEffect> statusEffects = new ArrayList<>();

    private int hp;
    private boolean specialCooldownJustActivated;
    private boolean skipSpecialCooldownTickOnce;
    private int specialSkillCooldown;

    protected Combatant(String name, int maxHp, int baseAttack, int baseDefense, int speed) {
        this.name = name;
        this.maxHp = maxHp;
        this.baseAttack = baseAttack;
        this.baseDefense = baseDefense;
        this.speed = speed;
        this.hp = maxHp;
    }

    public String getName() {
        return name;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getBaseAttack() {
        return baseAttack;
    }

    public int getBaseDefense() {
        return baseDefense;
    }

    public int getSpeed() {
        return speed;
    }

    public int getAttack() {
        int bonus = 0;
        for (StatusEffect effect : statusEffects) {
            bonus += effect.getAttackBonus();
        }
        return baseAttack + bonus;
    }

    public int getDefense() {
        int bonus = 0;
        for (StatusEffect effect : statusEffects) {
            bonus += effect.getDefenseBonus();
        }
        return baseDefense + bonus;
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public boolean canAct() {
        for (StatusEffect effect : statusEffects) {
            if (effect.preventsAction()) {
                return false;
            }
        }
        return true;
    }

    public int getSpecialSkillCooldown() {
        return specialSkillCooldown;
    }

    public boolean canUseSpecialSkill() {
        return specialSkillCooldown == 0;
    }

    public void addStatusEffect(StatusEffect effect, BattleContext context) {
        statusEffects.add(effect);
        effect.onApply(this, context);
    }

    public void receiveDamage(Combatant attacker, int rawDamage, BattleContext context) {
        int adjustedDamage = rawDamage;
        for (StatusEffect effect : statusEffects) {
            adjustedDamage = effect.modifyIncomingDamage(this, attacker, adjustedDamage);
        }
        adjustedDamage = Math.max(0, adjustedDamage);
        hp = Math.max(0, hp - adjustedDamage);
        context.log(attacker.getName() + " deals " + adjustedDamage + " damage to " + name
            + ". " + name + " HP: " + hp + "/" + maxHp);
        if (!isAlive()) {
            context.log(name + " is defeated.");
        }
    }

    public void heal(int amount, BattleContext context) {
        int previousHp = hp;
        hp = Math.min(maxHp, hp + amount);
        context.log(name + " heals for " + (hp - previousHp) + " HP. HP: " + hp + "/" + maxHp);
    }

    public void processStartOfTurn(BattleContext context) {
        removeExpiredEffects(context);
        if (!statusEffects.isEmpty()) {
            context.log("Active effects on " + name + ": " + activeEffectSummary());
        }
    }

    public void finishTurn() {
        for (StatusEffect effect : statusEffects) {
            effect.onTurnProcessed(this);
        }
        if (specialCooldownJustActivated) {
            specialCooldownJustActivated = false;
        } else if (skipSpecialCooldownTickOnce) {
            skipSpecialCooldownTickOnce = false;
        } else if (specialSkillCooldown > 0) {
            specialSkillCooldown--;
        }
    }

    public void processEndOfRound(BattleContext context) {
        for (StatusEffect effect : statusEffects) {
            effect.onRoundEnded(this);
        }
        removeExpiredEffects(context);
    }

    public void activateSpecialSkillCooldown() {
        specialSkillCooldown = 3;
        specialCooldownJustActivated = true;
    }

    public void freezeSpecialSkillCooldownForCurrentTurn() {
        skipSpecialCooldownTickOnce = true;
    }

    public String summary() {
        return name + " | HP " + hp + "/" + maxHp + " | ATK " + getAttack() + " | DEF " + getDefense()
            + " | SPD " + speed + " | Effects: " + activeEffectSummary();
    }

    public void resetState() {
        hp = maxHp;
        statusEffects.clear();
        specialSkillCooldown = 0;
        specialCooldownJustActivated = false;
        skipSpecialCooldownTickOnce = false;
    }

    private void removeExpiredEffects(BattleContext context) {
        Iterator<StatusEffect> iterator = statusEffects.iterator();
        while (iterator.hasNext()) {
            StatusEffect effect = iterator.next();
            if (effect.isExpired()) {
                effect.onExpire(this, context);
                iterator.remove();
            }
        }
    }

    private String activeEffectSummary() {
        if (statusEffects.isEmpty()) {
            return "None";
        }
        List<String> names = new ArrayList<>();
        for (StatusEffect effect : statusEffects) {
            names.add(effect.getName());
        }
        return String.join(", ", names);
    }
}
