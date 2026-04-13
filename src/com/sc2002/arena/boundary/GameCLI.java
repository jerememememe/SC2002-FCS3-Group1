package com.sc2002.arena.boundary;

import com.sc2002.arena.domain.action.*;
import com.sc2002.arena.domain.combatant.Combatant;
import com.sc2002.arena.domain.combatant.Player;
import com.sc2002.arena.domain.combatant.Warrior;
import com.sc2002.arena.domain.combatant.Wizard;
import com.sc2002.arena.domain.item.Item;
import com.sc2002.arena.domain.item.Potion;
import com.sc2002.arena.domain.item.PowerStone;
import com.sc2002.arena.domain.item.SmokeBomb;
import com.sc2002.arena.domain.level.Difficulty;
import com.sc2002.arena.domain.target.TargetType;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public final class GameCLI {
    private final Scanner scanner = new Scanner(System.in);

    public Player choosePlayer() {
        println("=== Turn-Based Combat Arena ===");
        println("Choose your player:");
        println("1. Warrior - HP 260 | ATK 40 | DEF 20 | SPD 30 | Skill: Shield Bash");
        println("2. Wizard  - HP 200 | ATK 50 | DEF 10 | SPD 20 | Skill: Arcane Blast");

        int choice = readIntInRange("Enter choice: ", 1, 2);
        return switch (choice) {
            case 1 -> new Warrior();
            default -> new Wizard();
        };
    }

    public List<Item> chooseItems(Player player) {
        println("");
        println("Choose 2 single-use items. Duplicates are allowed.");
        List<Item> items = new ArrayList<>();

        int i = 0;
        while (i < 2) {
            println("Item " + (i + 1) + ":");
            println("1. Potion - Heal 100 HP");
            println("2. Power Stone - Trigger special skill without changing cooldown");
            println("3. Smoke Bomb - Enemy attacks deal 0 damage this round and next round");
            println("0. Back");

            int choice = readIntInRange("Enter choice: ", 0, 3);

            if (choice == 0) { // Back pressed
                if (i == 0) {
                    // Going back from first item 
                    return null;
                } else {
                    // Going back from second item 
                    items.remove(i - 1);
                    i--;
                    continue;
                }
            }
            items.add(createItem(choice));
            i++; // move to next item
        }
        return items;
    }

    public Difficulty chooseDifficulty() {
        println("");
        println("Choose difficulty:");
        println("1. Easy   - Initial Spawn: 3 Goblins");
        println("2. Medium - Initial Spawn: 1 Goblin, 1 Wolf | Backup Spawn: 2 Wolves");
        println("3. Hard   - Initial Spawn: 2 Goblins | Backup Spawn: 1 Goblin, 2 Wolves");
        println("0. Back to item selection");

        int choice = readIntInRange("Enter choice: ", 0, 3);
        return switch (choice) {
            case 1 -> Difficulty.EASY;
            case 2 -> Difficulty.MEDIUM;
            case 3 -> Difficulty.HARD;
            default -> null; // Back pressed → return null
        };
    }

    public void showSetupSummary(Player player, Difficulty difficulty, List<Item> items) {
        println("");
        println("=== Game Setup ===");
        println(player.getName() + " | HP " + player.getMaxHp()
                + " | ATK " + player.getBaseAttack()
                + " | DEF " + player.getBaseDefense()
                + " | SPD " + player.getSpeed());
        println("Difficulty: " + difficulty.getDisplayName());
        println("Items: " + items.get(0).getName() + ", " + items.get(1).getName());
        println("");
    }

    public Action choosePlayerAction(Player player, List<Action> availableActions) {
    println("");
    println("Choose action for " + player.getName() + ":");

    for (int i = 0; i < availableActions.size(); i++) {
        Action action = availableActions.get(i);

        if (action instanceof SpecialSkillAction
                && !player.canUseSpecialSkill()) {
            println((i + 1) + ". Special Skill (" + player.getSpecialSkillName()
                    + ") [Cooldown: " + player.getSpecialSkillCooldown() + "]");
        } else {
            println((i + 1) + ". " + action.getDisplayName(player));
        }
    }

    while (true) {
        int choice = readIntInRange("Enter choice: ", 1, availableActions.size());
        Action selected = availableActions.get(choice - 1);

        if (selected instanceof SpecialSkillAction
                && !player.canUseSpecialSkill()) {
            println("Special skill is still on cooldown.");
            continue;
        }

        return selected;
    }
}


    public Item chooseItem(List<Item> availableItems) {
        if (availableItems.isEmpty()) {
            return null;
        }
    
        println("Choose an item:");
        for (int i = 0; i < availableItems.size(); i++) {
            println((i + 1) + ". " + availableItems.get(i).describe());
        }
        println((availableItems.size() + 1) + ". Cancel"); // 
    
        int choice = readIntInRange("Enter choice: ", 1, availableItems.size() + 1);
        if (choice == availableItems.size() + 1) {
            return null;
        }
    
        return availableItems.get(choice - 1);
    }

    public List<Combatant> chooseTargets(TargetType targetType, Player player, List<Combatant> enemies) {
        return switch (targetType) {
            case SELF -> List.of(player);
            case ALL_ENEMIES -> new ArrayList<>(enemies);
            case SINGLE_ENEMY -> List.of(chooseSingleEnemy(enemies));
        };
    }

    private Combatant chooseSingleEnemy(List<Combatant> enemies) {
        println("Choose target:");
        for (int i = 0; i < enemies.size(); i++) {
            Combatant enemy = enemies.get(i);
            println((i + 1) + ". " + enemy.getName()
                    + " | HP " + enemy.getHp() + "/" + enemy.getMaxHp()
                    + " | DEF " + enemy.getDefense()
                    + " | SPD " + enemy.getSpeed());
        }

        int choice = readIntInRange("Enter choice: ", 1, enemies.size());
        return enemies.get(choice - 1);
    }

    public int askPostBattleOption() {
        println("");
        println("1. Replay with same settings");
        println("2. Start a new game");
        println("3. Exit");
        return readIntInRange("Enter choice: ", 1, 3);
    }
    public int askSystemMenuChoice() {
        println("\n--- Game Options ---");
        println("1. Restart Battle");
        println("2. Exit to Main Menu");
        println("3. Back to Battle");
        return readIntInRange("Select option: ", 1, 3);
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
        println("Statistics: Enemies remaining: " + enemiesRemaining
                + " | Total Rounds Survived: " + totalRounds);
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
