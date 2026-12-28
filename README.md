# AutoSmelt

A small [Paper](https://papermc.io/) plugin that makes ores drop their smelted result when mined — no furnace needed. For example, iron ore drops an iron ingot instead of raw iron.

## Features

- Mining iron, gold, copper or ancient debris drops the smelted item instead
- Configurable list of block → item conversions in `config.yml`
- Respects tool requirements (a bare hand will not give you ingots)
- Silk Touch still drops the normal block
- Bypass permission (`autosmelt.bypass`) for players who want normal drops
- Short action bar message when an item is smelted (`notify-player`, on by default)
- Disable specific worlds with the `disabled-worlds` list
- `/autosmelt reload` command to apply config changes without restarting
- No dependencies beyond Paper

## Requirements

- Paper 1.21+ (tested on Paper 1.21.11, build 133)
- Java 21 or newer

## Install

1. Download `AutoSmelt-1.0.0.jar` from the [Releases](../../releases) page.
2. Put it in your server's `plugins/` folder.
3. Start the server once, then edit `plugins/AutoSmelt/config.yml`.
4. Run `/autosmelt reload` in-game or from the console.

## Configuration

```yaml
enabled: true
disabled-worlds: []
bypass-permission: autosmelt.bypass
notify-player: true

smelt:
  IRON_ORE: IRON_INGOT
  DEEPSLATE_IRON_ORE: IRON_INGOT
  GOLD_ORE: GOLD_INGOT
  DEEPSLATE_GOLD_ORE: GOLD_INGOT
  NETHER_GOLD_ORE: GOLD_INGOT
  COPPER_ORE: COPPER_INGOT
  DEEPSLATE_COPPER_ORE: COPPER_INGOT
  ANCIENT_DEBRIS: NETHERITE_SCRAP
```

- Both names are standard Bukkit material names.
- Add or remove any `BLOCK: ITEM` pair you like.
- Unknown names are reported in the console when the plugin starts.

## Commands and permissions

| Command | Description | Permission |
|---------|-------------|------------|
| `/autosmelt reload` | Reloads `config.yml` | `autosmelt.admin` (default: op) |

| Permission | Description | Default |
|------------|-------------|---------|
| `autosmelt.bypass` | Keep normal drops when mining | `false` |

## Build from source

```bash
mvn package
```

The jar is written to `target/AutoSmelt-1.0.0.jar`.

## License

MIT
