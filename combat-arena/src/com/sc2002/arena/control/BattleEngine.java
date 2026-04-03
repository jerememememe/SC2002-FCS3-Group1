package com.sc2002.arena.control;

import com.sc2002.arena.boundary.GameCLI;
import com.sc2002.arena.domain.action.Action;
import com.sc2002.arena.domain.action.BasicAttackAction;
import com.sc2002.arena.domain.action.DefendAction;
import com.sc2002.arena.domain.action.SpecialSkillAction;
import com.sc2002.arena.domain.action.UseItemAction;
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

    public List<Combatant> getLivingEnemies() {
        return enemies.stream().filter(Combatant::isAlive).toList();
    }

    public Player getPlayer() {
        return player;
    }

    private void setupGame() {
        while (true) {
            player = cli.choosePlayer();
            while (true) {
                List<Item> items = cli.chooseItems(player);
                if (items == null) break; // user pressed Back in item selection → go back to player

                player.setInventory(items);

                Difficulty difficulty = cli.chooseDifficulty();
                if (difficulty == null) continue; // user pressed Back → go back to item selection

                levelDefinition = LevelDefinition.forDifficulty(difficulty);

                cli.showSetupSummary(player, difficulty, player.getInventory());
                return; // setup complete
            }
        }
    }

    private void startBattle() {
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

        if (!combatant.isAlive()) {
            combatant.finishTurn();
            return;
        }

        if (!combatant.canAct()) {
            context.log(combatant.getName() + " is unable to act this turn.");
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
    
        while (true) { // loop until a valid action is selected
            Action action = cli.choosePlayerAction(actingPlayer, availableActions);
    
            Item selectedItem = null;
            if (action instanceof UseItemAction) {
                selectedItem = cli.chooseItem(actingPlayer.getAvailableItems());
                if (selectedItem == null) {
                    // user canceled, go back to action menu
                    continue;
                }
            }

        TargetType targetType = action.getTargetType(actingPlayer, selectedItem);
        List<Combatant> targets = cli.chooseTargets(targetType, actingPlayer, getLivingEnemies());

        action.execute(actingPlayer, targets, context, selectedItem);
        break; // action successfully executed, exit the loop
    }
}

        TargetType targetType = action.getTargetType(actingPlayer, selectedItem);
        List<Combatant> targets = cli.chooseTargets(targetType, actingPlayer, getLivingEnemies());

        action.execute(actingPlayer, targets, context, selectedItem);
    }

    private void executeEnemyTurn(Enemy enemy, BattleContext context) {
        Action action = enemy.decideAction();
        action.execute(enemy, List.of(player), context, null);
    }

    private List<Action> getAvailableActions(Player player) {
        List<Action> actions = new ArrayList<>();
        actions.add(basicAttack);
        actions.add(defend);
        if (!player.getAvailableItems().isEmpty()) { // only add if player has items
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
    }

    private void spawnBackupIfNeeded(BattleContext context) {
        if (levelDefinition.shouldSpawnBackup(getLivingEnemies())) {
            List<Combatant> backup = levelDefinition.createBackupEnemies();
            enemies.addAll(backup);

            context.log("Backup Spawn triggered!");
            for (Combatant combatant : backup) {
                context.log("- " + combatant.getName() + " enters the arena.");
            }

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
}

