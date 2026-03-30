package com.sc2002.arena.control;

import com.sc2002.arena.boundary.GameCLI;

public final class BattleContext {
    private final BattleEngine battleEngine;
    private final GameCLI cli;

    public BattleContext(BattleEngine battleEngine, GameCLI cli) {
        this.battleEngine = battleEngine;
        this.cli = cli;
    }

    public BattleEngine getBattleEngine() {
        return battleEngine;
    }

    public void log(String message) {
        cli.println(message);
    }

    public void separator() {
        cli.printSeparator();
    }
}
