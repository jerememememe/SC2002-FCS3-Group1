# Turn-Based Combat Arena

SC2002 Group Assignment (NTU AY2025/26 Semester 2)

A Java command-line turn-based combat game designed with Object-Oriented Design Principles (OODP) and SOLID principles in mind. The system follows the Boundary-Control-Domain (BCE) architectural pattern with clear separation of concerns across all layers.

## Links

- [GitHub Repository](https://github.com/jerememememe/SC2002-FCS3-Group1)
- [Javadoc Documentation](https://jerememememe.github.io/SC2002-FCS3-Group1/index.html)
- [Project Report](docs/Report/SC2002%20Project%20Report.pdf)

## Team Members

We are Group 1 from lab group FCS3.

| Name | Matriculation | GitHub Account |
|------|---------------|--------|
| Albin Sunil | U2521216A | im-amsk |
| Chong Ren Quan Jeremy | U2521357C | jerememememe |
| Edwin Tan Qi Lun | U2522702E | Z1ZzzZ1Z |
| Goh Jun Wei | U2521848C | junwei242 |

## Game Overview

A player selects a character class and fights waves of enemies across three difficulty levels. The game proceeds in rounds, with turn order determined by speed. The player wins by defeating all enemies, the player loses if HP reaches zero.

### Player Classes

| Class | HP | ATK | DEF | SPD | Special Skill |
|-------|----|-----|-----|-----|---------------|
| Warrior | 260 | 40 | 20 | 30 | Shield Bash — single-target damage + stun (2 turns) |
| Wizard | 200 | 50 | 10 | 20 | Arcane Blast — AoE damage, +10 ATK per kill (permanent) |

### Enemy Types

| Type | HP | ATK | DEF | SPD |
|------|----|-----|-----|-----|
| Goblin | 55 | 35 | 15 | 25 |
| Wolf | 40 | 45 | 5 | 35 |

### Difficulty Levels

| Difficulty | Initial Spawn | Backup Spawn |
|------------|---------------|--------------|
| Easy | 3 Goblins | — |
| Medium | 1 Goblin, 1 Wolf | 2 Wolves |
| Hard | 2 Goblins | 1 Goblin, 2 Wolves |

### Items (2 chosen at game start, single-use)

| Item | Effect |
|------|--------|
| Potion | Heal 100 HP (capped at max) |
| Power Stone | Trigger special skill without affecting cooldown |
| Smoke Bomb | Enemy attacks deal 0 damage this round and next |

### Combat Mechanics

- **Damage**: `max(0, attacker ATK − target DEF)`
- **Turn Order**: Descending speed, alphabetical tie-breaking
- **Special Skill Cooldown**: 3 turns (including the turn used)
- **Backup Spawn**: Triggered after all initial enemies are defeated

## Architecture

The project follows the **Boundary-Control-Domain (BCE)** pattern:

```
com.sc2002.arena
├── boundary/        GameCLI — all user I/O
├── control/         BattleEngine, TurnOrderStrategy, LevelDefinition
└── domain/
    ├── action/      Action interface + BasicAttack, Defend, UseItem, SpecialSkill
    ├── combatant/   Combatant → Player (Warrior, Wizard), Enemy (Goblin, Wolf)
    ├── effect/      StatusEffect → DefendEffect, StunEffect, SmokeBombEffect, ArcaneBlastBonusEffect
    ├── item/        Item → Potion, PowerStone, SmokeBomb
    ├── level/       Difficulty, LevelDefinition
    └── target/      TargetType enum
```

## Design Highlights

### SOLID Principles

| Principle | Application |
|-----------|-------------|
| **SRP** | `GameCLI` handles only I/O; `BattleEngine` manages only battle flow; domain classes hold only game data |
| **OCP** | New `Action`, `Item`, or `StatusEffect` types can be added without modifying `BattleEngine` |
| **LSP** | `Warrior`/`Wizard` and `Goblin`/`Wolf` are used interchangeably through `Combatant` abstraction |
| **ISP** | `Action`, `Item`, `StatusEffect`, `TurnOrderStrategy` are focused interfaces with no unused methods |
| **DIP** | `BattleEngine` depends on `TurnOrderStrategy` abstraction; concrete strategy injected via constructor |

### Design Patterns

| Pattern | Usage |
|---------|-------|
| **Strategy** | `TurnOrderStrategy` interface with `SpeedBasedTurnOrderStrategy` implementation |
| **Factory** | `LevelDefinition.forDifficulty()` uses `Supplier<Combatant>` factories for enemy creation |
| **Template Method** | `AbstractRoundBasedEffect` and `AbstractTurnBasedEffect` define distinct duration tick behaviour |

### Additional Features

- **Buff/Debuff Categorisation** — Status effects separated into buff and debuff lists for targeted management
- **Action Cancellation** — Players can back out of item/target selection menus without committing
- **Game Options Gateway** — Mid-combat restart or exit via `SystemOptionAction` and `BattleSignalException`
- **Dynamic Menu Filtering** — "Use Item" action hidden when inventory is empty
- **Centralised Input Validation** — All input handled through `readIntInRange()` with error recovery

## How to Run

### Prerequisites

- Java 17 or higher

### Compile and Run

```bash
# From the project root directory
cd combat-arena

# Compile
javac -d out -sourcepath src src/com/sc2002/arena/App.java

# Run
java -cp out com.sc2002.arena.App
```

### Windows PowerShell

```powershell
cd combat-arena
javac -d out (Get-ChildItem -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp out com.sc2002.arena.App
```

## Entry Point

```
com.sc2002.arena.App
```

## UML Diagrams

UML Class Diagrams and Sequence Diagrams are available in the [`UML Diagrams/`](UML%20Diagrams/) directory:

- **Main Diagram** — High-level overview of all layers
- **Boundary Layer** — `GameCLI` and its dependencies
- **Control Layer** — `BattleEngine`, `TurnOrderStrategy`, `LevelDefinition`
- **Domain Layer** — All game entities, actions, effects, and items
- **Sequence Diagram 1** — Enemy turn: Goblin executes Basic Attack on Warrior
- **Sequence Diagram 2** — Player turn: Warrior defends against Goblin's next attack