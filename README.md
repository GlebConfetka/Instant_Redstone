# Instant Redstone 1.0.1

A Fabric mod for **Minecraft Java Edition 26.2** that removes scheduled-tick delays from supported redstone components and removes sculk vibration travel time.

## Features

- Repeaters and comparators: scheduled updates are executed immediately.
- Observers: activation is immediate; the vanilla release tick is retained so the pulse remains visible.
- Redstone torches (including wall torches): scheduled state changes are executed immediately.
- Normal and sticky pistons: scheduled extension/retraction work is executed immediately.
- Redstone lamps: scheduled turn-off work is executed immediately; turn-on already follows vanilla neighbor updates.
- Copper bulbs and all oxidation states: their state changes use vanilla neighbor updates and are not held by a scheduled block tick.
- Redstone blocks: power output is already immediate in vanilla and is preserved.
- Sculk sensors: vibration travel delay is set to zero. The game still processes the vibration through its normal server-tick listener, and the sensor's pulse/cooldown timing is preserved.
- A FIFO trampoline processes chained scheduled updates iteratively rather than recursively.
- Duplicate pending updates are coalesced.
- A per-drain safety limit stops pathological infinite update chains.

## Important limitations

- Zero scheduled delay does not mean zero CPU time. Sculk vibration delivery still occurs through the normal server-tick listener; only its distance-based travel delay is removed.
- Large feedback circuits can consume substantial server-thread time. The update-chain guard may stop an excessive update chain to protect the game.

## Requirements

- Minecraft Java Edition 26.2
- Java 25
- Fabric Loader 0.20.1
- Fabric API 0.161.2+26.2
- Gradle 9.9.4

## Source code

[Instant Redstone — GitHub source repository](https://github.com/GlebConfetka/Instant_Redstone)

## Build

With JDK 25 installed:

```bash
gradle --no-daemon build
```

The JAR is generated in `build/libs/`.

## License

MIT. Unofficial project; not affiliated with Mojang or Microsoft.
