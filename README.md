# DropSwap

**“Every block you mine drops something completely random.”**

DropSwap is a chaotic Fabric mod for Minecraft Java 1.21.x.  
When a player breaks a block in survival, the normal loot is swapped with a random item from Minecraft's item registry.

![DropSwap Banner](assets/banner.png)

## Features

- Replaces normal block drops with fully random drops
- Works across all vanilla blocks by intercepting block drop logic
- Multiplayer-safe server-side behavior
- Drops only survival-attainable items (no command-only/creative-only loot)
- Uses block-tier matching (common blocks -> common loot, rare blocks -> rare loot)
- Prevents invalid AIR drops
- Optional config toggles:
  - **Chaos Mode** (randomized stack counts)
  - **Weighted rarity** bias
  - **Whitelist/Blacklist** item filtering
  - **Rare OP drops** chance
  - **Per-player randomization**
- Includes `/dropswap reload` command for live config reload

## Installation Guide

1. Install **Fabric Loader** for Minecraft **1.21.1**.
2. Install compatible **Fabric API**.
3. Build this mod:
   ```bash
   ./gradlew build
   ```
4. Copy the produced JAR from `build/libs/` into your `.minecraft/mods` folder.
5. Launch Minecraft with the Fabric profile.

## Example Gameplay

- Mine stone -> get cake
- Break dirt -> get TNT
- Break diamond ore -> get nether star
- Chop logs -> get shulker boxes

Perfect for challenge runs and randomizer-style YouTube content.

## Configuration

Config file path:

`config/dropswap.json`

Sample options:

- `enabled`
- `chaosMode`
- `weightedRarity`
- `perPlayerRandomization`
- `useWhitelist`
- `whitelist`
- `blacklist`
- `rareOpDropChance`
- `rareOpDrops`

Run `/dropswap reload` (OP level 2+) after editing config.

## Project Structure

```text
com.dropswap
├── DropSwapMod.java
├── event/
├── util/
├── config/
└── mixin/
```

## Credits

- Fabric ecosystem (Fabric Loader, Fabric API, Loom, Yarn mappings)
- Inspired by Minecraft randomizer challenge mods and creator challenge formats
