package com.sc2002.arena.boundary;

import com.sc2002.arena.control.BattleEngine;
import com.sc2002.arena.domain.action.Action;
import com.sc2002.arena.domain.action.BasicAttackAction;
import com.sc2002.arena.domain.action.DefendAction;
import com.sc2002.arena.domain.action.SpecialSkillAction;
import com.sc2002.arena.domain.action.UseItemAction;
import com.sc2002.arena.domain.combatant.Combatant;
import com.sc2002.arena.domain.combatant.Player;
import com.sc2002.arena.domain.combatant.Warrior;
import com.sc2002.arena.domain.combatant.Wizard;
import com.sc2002.arena.domain.item.Item;
import com.sc2002.arena.domain.item.Potion;
import com.sc2002.arena.domain.item.PowerStone;
import com.sc2002.arena.domain.item.SmokeBomb;
import com.sc2002.arena.domain.level.Difficulty;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public final class GameCLI {
    private static final Action BASIC_ATTACK = new BasicAttackAction();
    private static final Action DEFEND = new DefendAction();
    private static final Action USE_ITEM = new UseItemAction();
    private static final Action SPECIAL_SKILL = new SpecialSkillAction();

    private final Scanner scanner = new Scanner(System.in);

    public Player choosePlayer() {
        println("=== Turn-Based Combat Arena ===");
        println("Choose your player:");
        println("1. Warrior - HP 260 | ATK 40 | DEF 20 | SPD 30 | Skill: Shield Bash");
        println("2. Wizard  - HP 200 | ATK 50 | DEF 10 | SPD 20 | Skill: Arcane Blast");
        int choice = readIntInRange("Enter choice: ", 1, 2);
        return choice == 1 ? new Warrior() : new Wizard();
    }

    public List<Item> chooseItems() {
        println("");
        println("Choose 2 single-use items. Duplicates are allowed.");
        List<Item> items = new ArrayList<>();
        for (int i = 1; i <= 2; i++) {
            println("Item " + i + ":");
            println("1. Potion - Heal 100 HP");
            println("2. Power Stone - Trigger special skill without changing cooldown");
            println("3. Smoke Bomb - Enemy attacks deal 0 damage this round and next round");
            int choice = readIntInRange("Enter choice: ", 1, 3);
            items.add(createItem(choice));
        }
        return items;
    }

    public Difficulty chooseDifficulty() {
        println("");
        println("Choose difficulty:");
        println("1. Easy   - Initial Spawn: 3 Goblins");
        println("2. Medium - Initial Spawn: 1 Goblin, 1 Wolf | Backup Spawn: 2 Wolves");
        println("3. Hard   - Initial Spawn: 2 Goblins | Backup Spawn: 1 Goblin, 2 Wolves");
        int choice = readIntInRange("Enter choice: ", 1, 3);
        return switch (choice) {
            case 1 -> Difficulty.EASY;
            case 2 -> Difficulty.MEDIUM;
            default -> Difficulty.HARD;
        };
    }

    public void showSetupSummary(Player player, Difficulty difficulty, List<Item> items) {
        println("");
        println("=== Game Setup ===");
        println(player.getName() + " | HP " + player.getMaxHp() + " | ATK " + player.getBaseAttack()
            + " | DEF " + player.getBaseDefense() + " | SPD " + player.getSpeed());
        println("Difficulty: " + difficulty.getDisplayName());
        println("Items: " + items.get(0).getName() + ", " + items.get(1).getName());
        println("");
    }

    public Action choosePlayerAction(Player player) {
        println("");
        println("Choose action for " + player.getName() + ":");
        println("1. Basic Attack");
        println("2. Defend");
        println("3. Use Item");
        if (player.canUseSpecialSkill()) {
            println("4. Special Skill (" + player.getSpecialSkillName() + ")");
        } else {
            println("4. Special Skill (" + player.getSpecialSkillName() + ") [Cooldown: "
                + player.getSpecialSkillCooldown() + "]");
        }

        while (true) {
            int choice = readIntInRange("Enter choice: ", 1, 4);
            if (choice == 4 && !player.canUseSpecialSkill()) {
                println("Special skill is still on cooldown.");
                continue;
            }
            return switch (choice) {
                case 1 -> BASIC_ATTACK;
                case 2 -> DEFEND;
                case 3 -> USE_ITEM;
                default -> SPECIAL_SKILL;
            };
        }
    }

    public Item chooseItem(Player player) {
        List<Item> available = player.getAvailableItems();
        if (available.isEmpty()) {
            println("No usable items remain. Defaulting to Defend.");
            return null;
        }

        println("Choose an item:");
        for (int i = 0; i < available.size(); i++) {
            println((i + 1) + ". " + available.get(i).describe());
        }
        int choice = readIntInRange("Enter choice: ", 1, available.size());
        return available.get(choice - 1);
    }

    public List<Combatant> chooseTargets(Player player, Action action, BattleEngine engine, Item item) {
        if (action instanceof DefendAction) {
            return List.of(player);
        }

        if (action instanceof UseItemAction && item instanceof Potion) {
            return List.of(player);
        }

        if (player.getSpecialSkillName().equals("Arcane Blast")
            && (action instanceof SpecialSkillAction
            || (action instanceof UseItemAction && item instanceof PowerStone))) {
            return new ArrayList<>(engine.getLivingEnemies());
        }

        if (action instanceof UseItemAction && item instanceof SmokeBomb) {
            return List.of(player);
        }

        List<Combatant> enemies = engine.getLivingEnemies();
        println("Choose target:");
        for (int i = 0; i < enemies.size(); i++) {
            Combatant enemy = enemies.get(i);
            println((i + 1) + ". " + enemy.getName() + " | HP " + enemy.getHp() + "/" + enemy.getMaxHp()
                + " | DEF " + enemy.getDefense() + " | SPD " + enemy.getSpeed());
        }
        int choice = readIntInRange("Enter choice: ", 1, enemies.size());
        return List.of(enemies.get(choice - 1));
    }

    public int askPostBattleOption() {
        println("");
        println("1. Replay with same settings");
        println("2. Start a new game");
        println("3. Exit");
        return readIntInRange("Enter choice: ", 1, 3);
    }

    public void showBattleState(Player player, List<Combatant> enemies, int roundNumber) {
        println("");
        println("=== Round " + roundNumber + " ===");
        println(player.summary());
        for (Combatant enemy : enemies) {
            println(enemy.summary());
        }
    }

    public void showVictory(Player player, int totalRounds) {
        println("");
        println("Congratulations, you have defeated all your enemies.");
        println("Statistics: Remaining HP: " + player.getHp() + " | Total Rounds: " + totalRounds);
    }

    public void showDefeat(int enemiesRemaining, int totalRounds) {
        println("");
        println("Defeated. Don't give up, try again!");
        println("Statistics: Enemies remaining: " + enemiesRemaining + " | Total Rounds Survived: " + totalRounds);
    }

    public void println(String message) {
        System.out.println(message);
    }

    public void printSeparator() {
        println("----------------------------------------");
    }

    private int readIntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine();
            try {
                int value = Integer.parseInt(raw.trim());
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            println("Invalid input. Please try again.");
        }
    }

    private Item createItem(int choice) {
        return switch (choice) {
            case 1 -> new Potion();
            case 2 -> new PowerStone();
            default -> new SmokeBomb();
        };
    }
}
