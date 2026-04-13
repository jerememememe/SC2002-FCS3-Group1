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

    private final List<StatusEffect> buffs = new ArrayList<>();
    private final List<StatusEffect> debuffs = new ArrayList<>();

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

    // ================= BASIC =================
    public String getName() { return name; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getBaseAttack() { return baseAttack; }
    public int getBaseDefense() { return baseDefense; }
    public int getSpeed() { return speed; }

    public boolean isAlive() { return hp > 0; }

    public int getSpecialSkillCooldown() { return specialSkillCooldown; }
    public boolean canUseSpecialSkill() { return specialSkillCooldown == 0; }

    // ================= EFFECT HELPERS =================
    private List<StatusEffect> allEffects() {
        List<StatusEffect> all = new ArrayList<>();
        all.addAll(buffs);
        all.addAll(debuffs);
        return all;
    }

    private String effectListToString(List<StatusEffect> list) {
        if (list.isEmpty()) return "None";

        List<String> result = new ArrayList<>();
        List<String> processed = new ArrayList<>();

        for (StatusEffect effect : list) {
            String name = effect.getName();
            if (processed.contains(name)) continue;

            long count = list.stream()
                    .filter(e -> e.getName().equals(name))
                    .count();

            if (count > 1) {
                result.add(name + " x" + count);
            } else {
                result.add(name);
            }

            processed.add(name);
        }

        return String.join(", ", result);
    }

    // ================= STATS =================
    public int getAttack() {
        int bonus = 0;
        for (StatusEffect e : allEffects()) bonus += e.getAttackBonus();
        return baseAttack + bonus;
    }

    public int getDefense() {
        int bonus = 0;
        for (StatusEffect e : allEffects()) bonus += e.getDefenseBonus();
        return baseDefense + bonus;
    }

    public boolean canAct() {
        for (StatusEffect e : allEffects()) {
            if (e.preventsAction()) return false;
        }
        return true;
    }

    // ================= EFFECT LOGIC =================
    public void addStatusEffect(StatusEffect effect, BattleContext context) {
        List<StatusEffect> targetList = effect.isBuff() ? buffs : debuffs;
        targetList.add(effect);
        // Apply effect logic 
        effect.onApply(this, context);
    }

    private void removeExpiredEffects(BattleContext context) {
        removeExpiredList(buffs, context);
        removeExpiredList(debuffs, context);
    }

    private void removeExpiredList(List<StatusEffect> list, BattleContext context) {
        Iterator<StatusEffect> it = list.iterator();
        while (it.hasNext()) {
            StatusEffect effect = it.next();
            if (effect.isExpired()) {
                effect.onExpire(this, context);
                it.remove();
            }
        }
    }

    // ================= DAMAGE =================
    public void receiveDamage(Combatant attacker, int rawDamage, BattleContext context) {
        int dmg = rawDamage;
        for (StatusEffect e : allEffects()) {
            dmg = e.modifyIncomingDamage(this, attacker, dmg);
        }

        dmg = Math.max(0, dmg);
        hp = Math.max(0, hp - dmg);

        context.log(attacker.getName() + " deals " + dmg + " damage to " + name
                + ". " + name + " HP: " + hp + "/" + maxHp);

        if (!isAlive()) {
            context.log(name + " is defeated.");
        }
    }

    public void heal(int amount, BattleContext context) {
        int prev = hp;
        hp = Math.min(maxHp, hp + amount);
        context.log(name + " heals for " + (hp - prev) + " HP. HP: " + hp + "/" + maxHp);
    }

    // ================= TURN FLOW =================
    public void processStartOfTurn(BattleContext context) {
        removeExpiredEffects(context);

        if (!allEffects().isEmpty()) {
            context.log("Effects on " + name + " → Buffs: "
                    + effectListToString(buffs)
                    + " | Debuffs: "
                    + effectListToString(debuffs));
        }
    }

    public void finishTurn() {
        for (StatusEffect e : allEffects()) {
            e.onTurnProcessed(this);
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
        for (StatusEffect e : allEffects()) {
            e.onRoundEnded(this);
        }
        removeExpiredEffects(context);
    }

    // ================= SPECIAL =================
    public void activateSpecialSkillCooldown() {
        specialSkillCooldown = 3;
        specialCooldownJustActivated = true;
    }

    public void freezeSpecialSkillCooldownForCurrentTurn() {
        skipSpecialCooldownTickOnce = true;
    }

    // ================= SUMMARY =================
    public String summary() {
        return name + " | HP " + hp + "/" + maxHp
                + " | ATK " + getAttack()
                + " | DEF " + getDefense()
                + " | SPD " + speed
                + " | Buffs: " + effectListToString(buffs)
                + " | Debuffs: " + effectListToString(debuffs);
    }

    public void resetState() {
        hp = maxHp;
        buffs.clear();
        debuffs.clear();
        specialSkillCooldown = 0;
        specialCooldownJustActivated = false;
        skipSpecialCooldownTickOnce = false;
    }
}
