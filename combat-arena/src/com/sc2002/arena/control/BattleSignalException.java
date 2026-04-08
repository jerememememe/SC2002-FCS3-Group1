package com.sc2002.arena.control;

public class BattleSignalException extends RuntimeException {
    private final boolean shouldRestart;

    public BattleSignalException(boolean shouldRestart) {
        this.shouldRestart = shouldRestart;
    }

    public boolean shouldRestart() {
        return shouldRestart;
    }
}