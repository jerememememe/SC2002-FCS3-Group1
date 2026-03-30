# Turn-Based Combat Arena

This project is a Java command-line implementation of the SC2002 group assignment: Turn-Based Combat Arena. The system is designed with object-oriented principles and SOLID in mind, with clear separation between boundary, control, and domain responsibilities.

## Features

- Command-line interface for setup, gameplay, and replay flow
- Two player classes: `Warrior` and `Wizard`
- Two enemy classes: `Goblin` and `Wolf`
- Four player actions:
  - `BasicAttack`
  - `Defend`
  - `UseItem`
  - `SpecialSkill`
- Three item types:
  - `Potion`
  - `PowerStone`
  - `SmokeBomb`
- Persistent status effects:
  - `StunEffect`
  - `DefendEffect`
  - `SmokeBombEffect`
  - `ArcaneBlastBonusEffect`
- Speed-based turn order using `TurnOrderStrategy`
- Three difficulty levels:
  - `Easy`
  - `Medium`
  - `Hard`
- Backup spawning for higher difficulties

## Project Structure

The project follows a layered design:

- `boundary`
  - Handles user interaction through the command line
  - Main class: `GameCLI`
- `control`
  - Coordinates battle flow, turn execution, and spawning logic
  - Main classes: `BattleEngine`, `TurnOrderStrategy`, `SpeedBasedTurnOrderStrategy`
- `domain`
  - Contains combatants, actions, items, status effects, and level definitions

Source root:

```text
combat-arena/src/com/sc2002/arena
```

## Main Classes

### Boundary

- `GameCLI`

### Control

- `BattleEngine`
- `BattleContext`
- `TurnOrderStrategy`
- `SpeedBasedTurnOrderStrategy`

### Domain

- Combatants:
  - `Combatant`
  - `Player`
  - `Warrior`
  - `Wizard`
  - `Enemy`
  - `Goblin`
  - `Wolf`
- Actions:
  - `Action`
  - `BasicAttackAction`
  - `DefendAction`
  - `UseItemAction`
  - `SpecialSkillAction`
- Items:
  - `Item`
  - `AbstractSingleUseItem`
  - `Potion`
  - `PowerStone`
  - `SmokeBomb`
- Status Effects:
  - `StatusEffect`
  - `AbstractRoundBasedEffect`
  - `AbstractTurnBasedEffect`
  - `StunEffect`
  - `DefendEffect`
  - `SmokeBombEffect`
  - `ArcaneBlastBonusEffect`
- Level:
  - `Difficulty`
  - `LevelDefinition`

## How to Run

From:

```powershell
C:\Users\aweso\OneDrive\Documents\Playground\combat-arena
```

Compile:

```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java | ForEach-Object { $_.FullName })
```

Run:

```powershell
java -cp out com.sc2002.arena.App
```

## Gameplay Rules Implemented

- Turn order is determined by speed, highest first
- Each combatant takes one action per turn
- Enemies always use `BasicAttack`
- Damage formula:

```text
max(0, attacker attack - target defense)
```

- HP is clamped to a minimum of `0`
- `Defend` gives `+10 DEF` for the current round and next round
- `Shield Bash` deals attack damage and stuns the target for the current and next turn
- `Arcane Blast` attacks all current enemies and grants the Wizard `+10 ATK` per enemy defeated, lasting until the end of the level
- `Potion` heals `100 HP`, capped at max HP
- `PowerStone` triggers the player special skill without changing cooldown
- `SmokeBomb` causes enemy attacks to deal `0` damage for the current round and next round
- Backup enemies spawn simultaneously once the initial wave is fully defeated

## SOLID Considerations

- `SRP`
  - `GameCLI` handles user interaction
  - `BattleEngine` manages battle flow
  - `LevelDefinition` handles difficulty-specific enemy setup
- `OCP`
  - New `Action`, `Item`, or `StatusEffect` types can be added without changing the main battle engine flow
- `LSP`
  - `Player` and `Enemy` are both used through the shared `Combatant` abstraction
- `ISP`
  - `Action`, `Item`, `StatusEffect`, and `TurnOrderStrategy` are small focused interfaces
- `DIP`
  - `BattleEngine` depends on `TurnOrderStrategy` abstraction rather than a hardcoded turn-order implementation

## Notes for UML

For the class diagram, the main recommended groups are:

- Boundary:
  - `GameCLI`
- Control:
  - `BattleEngine`
  - `TurnOrderStrategy`
  - `SpeedBasedTurnOrderStrategy`
  - `LevelDefinition`
  - `Difficulty`
- Domain:
  - `Combatant`, `Player`, `Enemy`
  - `Warrior`, `Wizard`, `Goblin`, `Wolf`
  - `Action` and action implementations
  - `Item` and item implementations
  - `StatusEffect` and effect implementations

## Entry Point

The application starts from:

```text
com.sc2002.arena.App
```
