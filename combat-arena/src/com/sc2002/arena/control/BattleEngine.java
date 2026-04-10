package com.sc2002.arena.control;

import com.sc2002.arena.boundary.GameCLI;
import com.sc2002.arena.domain.action.*;
import com.sc2002.arena.domain.combatant.Combatant;
import com.sc2002.arena.domain.combatant.Enemy;
import com.sc2002.arena.domain.combatant.Player;
import com.sc2002.arena.domain.item.Item;
import com.sc2002.arena.domain.level.Difficulty;
import com.sc2002.arena.domain.level.LevelDefinition;
import com.sc2002.arena.domain.target.TargetType;

import java.util.ArrayList;
import java.util.List;

public final class BattleEngine {
    private final GameCLI cli;
    private final TurnOrderStrategy turnOrderStrategy;
    

    private final Action basicAttack = new BasicAttackAction();
    private final Action defend = new DefendAction();
    private final Action useItem = new UseItemAction();
    private final Action specialSkill = new SpecialSkillAction();

    private Player player;
    private LevelDefinition levelDefinition;
    private List<Combatant> enemies = new ArrayList<>();
    private List<Item> masterInventory = new ArrayList<>();
    private int roundNumber;

    public BattleEngine(GameCLI cli, TurnOrderStrategy turnOrderStrategy) {
        this.cli = cli;
        this.turnOrderStrategy = turnOrderStrategy;
    }

    public void run() {
        boolean continueRunning = true;
        while (continueRunning) {
            setupGame();
            boolean nextBattle = true;
            while (nextBattle) {
                startBattle();
                int option = cli.askPostBattleOption();
                if (option == 1) {
                    nextBattle = true;
                } else if (option == 2) {
                    nextBattle = false;
                } else {
                    nextBattle = false;
                    continueRunning = false;
                }
            }
        }
    }

    private void setupGame() {
        while (true) {
            player = cli.choosePlayer();
            while (true) {
                List<Item> items = cli.chooseItems(player);
                if (items == null) break; 
                this.masterInventory = new ArrayList<>(items);
                player.setInventory(items);
                Difficulty difficulty = cli.chooseDifficulty();
                if (difficulty == null) continue; 

                levelDefinition = LevelDefinition.forDifficulty(difficulty);
                cli.showSetupSummary(player, difficulty, player.getInventory());
                return; 
            }
        }
    }

    private void startBattle() {
        try {
        	player.setInventory(new ArrayList<>(masterInventory));
            player.resetForBattle();
            enemies = new ArrayList<>(levelDefinition.createInitialEnemies());
            roundNumber = 1;
            BattleContext context = new BattleContext(this, cli);

            while (!isBattleOver()) {
                cli.showBattleState(player, enemies, roundNumber);
                List<Combatant> turnOrder = buildTurnOrder();
                
                for (Combatant combatant : turnOrder) {
                    if (isBattleOver()) break;
                    if (!combatant.isAlive()) continue;

                    executeTurn(combatant, context);
                    spawnBackupIfNeeded(context);
                }

                endRound(context);
                roundNumber++;
            }
            showBattleResult();
        } catch (BattleSignalException signal) {
            if (signal.shouldRestart()) {
                cli.println("\n--- Restarting Battle! ---\n");
                startBattle(); // Recursive call to reset everything
            } else {
                cli.println("\nReturning to main menu...\n");
                // Returns to the run() loop automatically
            }
        }
    }

    private List<Combatant> buildTurnOrder() {
        List<Combatant> combatants = new ArrayList<>();
        if (player.isAlive()) {
            combatants.add(player);
        }
        combatants.addAll(getLivingEnemies());
        return turnOrderStrategy.determineOrder(combatants);
    }

    private void executeTurn(Combatant combatant, BattleContext context) {
        context.separator();
        context.log(combatant.getName() + "'s turn");
        combatant.processStartOfTurn(context);

        if (!combatant.isAlive() || !combatant.canAct()) {
            if (!combatant.canAct()) context.log(combatant.getName() + " is stunned and skips turn.");
            combatant.finishTurn();
            return;
        }

        if (combatant instanceof Player actingPlayer) {
            executePlayerTurn(actingPlayer, context);
        } else if (combatant instanceof Enemy enemy) {
            executeEnemyTurn(enemy, context);
        }
        combatant.finishTurn();
    }

    private void executePlayerTurn(Player actingPlayer, BattleContext context) {
        List<Action> availableActions = getAvailableActions(actingPlayer);
        availableActions.add(new SystemOptionAction()); // Add the single option

        while (true) {
            Action action = cli.choosePlayerAction(actingPlayer, availableActions);

            if (action instanceof SystemOptionAction) {
                int choice = cli.askSystemMenuChoice(); 
                
                if (choice == 1) throw new BattleSignalException(true);  // Restart
                if (choice == 2) throw new BattleSignalException(false); // Exit
                if (choice == 3) continue; 
            }
            Item selectedItem = null;
            if (action instanceof UseItemAction) {
                selectedItem = cli.chooseItem(actingPlayer.getAvailableItems());
                if (selectedItem == null) continue; 
            }

            TargetType targetType = action.getTargetType(actingPlayer, selectedItem);
            List<Combatant> targets = cli.chooseTargets(targetType, actingPlayer, getLivingEnemies());
            
            action.execute(actingPlayer, targets, context, selectedItem);

            if (selectedItem != null) {
                actingPlayer.removeItem(selectedItem); 
                context.log(selectedItem.getName() + " has been consumed.");
            }
            break; 
        }
    }

    private void executeEnemyTurn(Enemy enemy, BattleContext context) {
        Action action = enemy.decideAction();
        action.execute(enemy, List.of(player), context, null);
    }

    private List<Action> getAvailableActions(Player player) {
        List<Action> actions = new ArrayList<>();
        actions.add(basicAttack);
        actions.add(defend);
        if (!player.getAvailableItems().isEmpty()) { 
            actions.add(useItem);
        }
        actions.add(specialSkill);
        return actions;
    }

    private void endRound(BattleContext context) {
        player.processEndOfRound(context);
        for (Combatant enemy : enemies) {
            enemy.processEndOfRound(context);
        }
        context.separator();
        context.log("--- End of Round " + roundNumber + " Summary ---");
        context.log(player.getName() + " HP: " + player.getHp()); 
        
        List<Item> itemsLeft = player.getInventory();
        if (itemsLeft.isEmpty()) {
            context.log("Items Left: [None]");
        } else {
            StringBuilder sb = new StringBuilder("Items Left: ");
            for (Item item : itemsLeft) {
                sb.append("[").append(item.getName()).append("] ");
            }
            context.log(sb.toString());
        }
        context.separator();
    }

    private void spawnBackupIfNeeded(BattleContext context) {
        if (levelDefinition.shouldSpawnBackup(getLivingEnemies())) {
            List<Combatant> backup = levelDefinition.createBackupEnemies();
            enemies.addAll(backup);
            context.log("Backup Spawn triggered!");
            levelDefinition.markBackupSpawned();
        }
    }

    private boolean isBattleOver() {
        return !player.isAlive() || getLivingEnemies().isEmpty();
    }

    private void showBattleResult() {
        if (player.isAlive()) {
            cli.showVictory(player, roundNumber - 1); 
        } else {
            cli.showDefeat((int) getLivingEnemies().size(), roundNumber - 1); 
        }
    }

    public List<Combatant> getLivingEnemies() {
        return enemies.stream().filter(Combatant::isAlive).toList();
    }
}

