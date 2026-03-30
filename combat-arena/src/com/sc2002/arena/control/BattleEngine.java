package com.sc2002.arena.control;

import com.sc2002.arena.boundary.GameCLI;
import com.sc2002.arena.domain.action.Action;
import com.sc2002.arena.domain.action.DefendAction;
import com.sc2002.arena.domain.action.UseItemAction;
import com.sc2002.arena.domain.combatant.Combatant;
import com.sc2002.arena.domain.combatant.Enemy;
import com.sc2002.arena.domain.combatant.Player;
import com.sc2002.arena.domain.item.Item;
import com.sc2002.arena.domain.level.Difficulty;
import com.sc2002.arena.domain.level.LevelDefinition;

import java.util.ArrayList;
import java.util.List;

public final class BattleEngine {
    private final GameCLI cli;
    private final TurnOrderStrategy turnOrderStrategy;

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
            player = cli.choosePlayer();
            player.setInventory(cli.chooseItems());
            Difficulty difficulty = cli.chooseDifficulty();
            levelDefinition = LevelDefinition.forDifficulty(difficulty);
            cli.showSetupSummary(player, difficulty, player.getInventory());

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

    private void startBattle() {
        player.resetForBattle();
        enemies = new ArrayList<>(levelDefinition.createInitialEnemies());
        roundNumber = 1;
        BattleContext context = new BattleContext(this, cli);

        while (!isBattleOver()) {
            cli.showBattleState(player, enemies, roundNumber);
            List<Combatant> turnOrder = buildTurnOrder();

            for (Combatant combatant : turnOrder) {
                if (isBattleOver()) {
                    break;
                }
                if (!combatant.isAlive()) {
                    continue;
                }
                executeTurn(combatant, context);
                spawnBackupIfNeeded(context);
            }

            endRound(context);
            roundNumber++;
        }

        if (player.isAlive()) {
            cli.showVictory(player, roundNumber - 1);
        } else {
            cli.showDefeat((int) getLivingEnemies().size(), roundNumber - 1);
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
        Action action = cli.choosePlayerAction(actingPlayer);
        Item selectedItem = null;
        if (action instanceof UseItemAction) {
            selectedItem = cli.chooseItem(actingPlayer);
            if (selectedItem == null) {
                action = new DefendAction();
            }
        }

        List<Combatant> targets = cli.chooseTargets(actingPlayer, action, this, selectedItem);
        action.execute(actingPlayer, targets, context, selectedItem);
    }

    private void executeEnemyTurn(Enemy enemy, BattleContext context) {
        Action action = enemy.decideAction();
        action.execute(enemy, List.of(player), context, null);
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
}
