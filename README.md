# AutoBlockHit

A Minecraft 1.8.9 Forge mod that adds 1.7-style blockhit animation for swords.

## Features

- Hold both left and right mouse buttons with a sword to trigger the blocking swing animation
- Right-clicking a sword also triggers the animation briefly
- Smooth continuous sine-based swing cycle
- Configurable animation speed and persist duration

## Installation

1. Install [Minecraft Forge](https://files.minecraftforge.net/) for 1.8.9
2. Drop the `.jar` file into your `.minecraft/mods/` folder
3. Launch Minecraft with the Forge profile

## Configuration

Settings are stored in `.minecraft/config/autoblockhit/autoblockhit.json`:

| Setting | Default | Description |
|---------|---------|-------------|
| `enabled` | `true` | Master toggle |
| `autoBlockAnimation` | `true` | Enable the blockhit animation |
| `swingCycleMs` | `450` | Duration of one swing cycle in milliseconds |
| `animationPersistTime` | `400` | How long the animation persists after a right click (ms) |

## Building

```
gradlew build
```

The compiled jar will be in `build/libs/`.

## License

MIT
