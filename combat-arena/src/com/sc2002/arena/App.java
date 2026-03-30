package com.sc2002.arena;

import com.sc2002.arena.boundary.GameCLI;
import com.sc2002.arena.control.BattleEngine;
import com.sc2002.arena.control.SpeedBasedTurnOrderStrategy;

public final class App {
    private App() {
    }

    public static void main(String[] args) {
        GameCLI cli = new GameCLI();
        BattleEngine engine = new BattleEngine(cli, new SpeedBasedTurnOrderStrategy());
        engine.run();
    }
}
