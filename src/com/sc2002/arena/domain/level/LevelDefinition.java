package com.sc2002.arena.domain.level;

import com.sc2002.arena.domain.combatant.Combatant;
import com.sc2002.arena.domain.combatant.Goblin;
import com.sc2002.arena.domain.combatant.Wolf;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class LevelDefinition {
    private final Difficulty difficulty;
    private final List<Supplier<Combatant>> initialFactories;
    private final List<Supplier<Combatant>> backupFactories;
    private boolean backupSpawned;

    private LevelDefinition(
        Difficulty difficulty,
        List<Supplier<Combatant>> initialFactories,
        List<Supplier<Combatant>> backupFactories
    ) {
        this.difficulty = difficulty;
        this.initialFactories = initialFactories;
        this.backupFactories = backupFactories;
    }

    public static LevelDefinition forDifficulty(Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> new LevelDefinition(
                difficulty,
                List.of(
                    () -> new Goblin("Goblin A"),
                    () -> new Goblin("Goblin B"),
                    () -> new Goblin("Goblin C")
                ),
                List.of()
            );
            case MEDIUM -> new LevelDefinition(
                difficulty,
                List.of(
                    () -> new Goblin("Goblin"),
                    () -> new Wolf("Wolf")
                ),
                List.of(
                    () -> new Wolf("Wolf A"),
                    () -> new Wolf("Wolf B")
                )
            );
            case HARD -> new LevelDefinition(
                difficulty,
                List.of(
                    () -> new Goblin("Goblin A"),
                    () -> new Goblin("Goblin B")
                ),
                List.of(
                    () -> new Goblin("Goblin C"),
                    () -> new Wolf("Wolf A"),
                    () -> new Wolf("Wolf B")
                )
            );
        };
    }

    public List<Combatant> createInitialEnemies() {
        backupSpawned = false;
        return instantiate(initialFactories);
    }

    public List<Combatant> createBackupEnemies() {
        return instantiate(backupFactories);
    }

    public boolean shouldSpawnBackup(List<Combatant> livingEnemies) {
        return !backupSpawned && difficulty != Difficulty.EASY && livingEnemies.isEmpty();
    }

    public void markBackupSpawned() {
        backupSpawned = true;
    }

    private List<Combatant> instantiate(List<Supplier<Combatant>> factories) {
        List<Combatant> created = new ArrayList<>();
        for (Supplier<Combatant> factory : factories) {
            created.add(factory.get());
        }
        return created;
    }
}
