package com.sc2002.arena.domain.item;

public abstract class AbstractSingleUseItem implements Item {
    private boolean used;

    protected final void markUsed() {
        used = true;
    }

    @Override
    public boolean isAvailable() {
        return !used;
    }

    @Override
    public void reset() {
        used = false;
    }
}
